package com.fixmate.app.data

import android.content.Context
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.fixmate.app.data.db.AppDatabase
import com.fixmate.app.data.db.PasswordHasher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

sealed class AuthResult {
    data class Ok(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/**
 * App-wide state shared by the Customer, Professional and Admin portals.
 *
 * Everything is stored in a local Room (SQLite) database. The in-memory lists below are a live
 * cache that Compose observes; every change is written through to the database, so accounts,
 * bookings, wallets and revenue survive closing the app.
 */
object AppState {
    const val BRAND = "MistriGo"
    const val TAGLINE = "घर का हर काम, एक टैप में"
    const val customersBase = 1248
    const val DEMO_PASSWORD = "demo1234"

    private lateinit var db: AppDatabase
    private val io = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var ready = false
    private var nextBookingId = 1000

    // ---------- session ----------
    var currentUser by mutableStateOf<User?>(null)
        private set
    var role by mutableStateOf<Role?>(null)
        private set
    var providerId by mutableIntStateOf(1)
        private set

    val userName: String get() = currentUser?.name ?: "Guest"
    val isPlus: Boolean get() = currentUser?.isPlus == true
    val wallet: Int get() = currentUser?.wallet ?: 0
    val city: String get() = currentUser?.city ?: "Lucknow"

    // ---------- platform settings ----------
    var commissionRate by mutableFloatStateOf(0.15f)
        private set
    var plusMembers by mutableIntStateOf(86)
        private set
    var proSubscribers by mutableIntStateOf(24)
        private set
    var payoutFees by mutableIntStateOf(860)
        private set
    var registeredCustomers by mutableIntStateOf(0)
        private set

    // ---------- data ----------
    val pros: SnapshotStateList<Pro> = mutableStateListOf()
    val bookings: SnapshotStateList<Booking> = mutableStateListOf()

    // ================================================================= startup

    /** Opens the database (seeding it on first launch) and loads everything into memory. */
    suspend fun bootstrap(context: Context) {
        if (ready) return
        val database = AppDatabase.get(context)
        db = database
        val loaded = withContext(Dispatchers.IO) {
            if (database.userDao().count() == 0) seed(database)
            Loaded(
                database.proDao().all(),
                database.bookingDao().all(),
                database.settingDao().all().associate { it.name to it.value },
                database.userDao().countByRole(Role.Customer.name),
                (database.bookingDao().maxId() ?: 999) + 1
            )
        }
        pros.clear(); pros.addAll(loaded.pros)
        bookings.clear(); bookings.addAll(loaded.bookings)
        loaded.settings["commission"]?.toFloatOrNull()?.let { commissionRate = it }
        loaded.settings["plusMembers"]?.toIntOrNull()?.let { plusMembers = it }
        loaded.settings["proSubscribers"]?.toIntOrNull()?.let { proSubscribers = it }
        loaded.settings["payoutFees"]?.toIntOrNull()?.let { payoutFees = it }
        registeredCustomers = loaded.customers
        nextBookingId = maxOf(loaded.nextId, 1000)
        ready = true
    }

    private class Loaded(
        val pros: List<Pro>, val bookings: List<Booking>, val settings: Map<String, String>,
        val customers: Int, val nextId: Int
    )

    // ================================================================= auth

    suspend fun register(
        name: String, email: String, password: String, role: Role, city: String, trade: String
    ): AuthResult {
        val e = email.trim().lowercase()
        validate(name, e, password, signup = true)?.let { return AuthResult.Error(it) }
        if (role == Role.Admin) return AuthResult.Error("Admin accounts cannot be created from the app.")
        val user = withContext(Dispatchers.IO) {
            if (db.userDao().byEmail(e) != null) return@withContext null
            var proId = 0
            if (role == Role.Provider) {
                proId = (db.proDao().maxId() ?: 0) + 1
                // New professionals start unverified; an admin must approve them.
                db.proDao().upsert(Pro(proId, name.trim(), trade, city, 0f, 0, 0, verified = false, proPlan = false))
            }
            val salt = PasswordHasher.newSalt()
            val u = User(
                name = name.trim(), email = e, passwordHash = PasswordHasher.hash(password, salt), salt = salt,
                role = role.name, city = city, proId = proId,
                wallet = if (role == Role.Customer) 100 else 0, // welcome credit
                createdAt = System.currentTimeMillis()
            )
            u.copy(id = db.userDao().insert(u).toInt())
        } ?: return AuthResult.Error("This email is already registered. Please log in.")
        if (role == Role.Provider) {
            pros.clear(); pros.addAll(withContext(Dispatchers.IO) { db.proDao().all() })
        }
        if (role == Role.Customer) registeredCustomers++
        return AuthResult.Ok(user)
    }

    suspend fun login(email: String, password: String, role: Role): AuthResult {
        val e = email.trim().lowercase()
        validate("x", e, password, signup = false)?.let { return AuthResult.Error(it) }
        val user = withContext(Dispatchers.IO) { db.userDao().byEmail(e) }
            ?: return AuthResult.Error("No account found with this email. Please sign up first.")
        val ok = withContext(Dispatchers.IO) { PasswordHasher.verify(password, user.salt, user.passwordHash) }
        if (!ok) return AuthResult.Error("Incorrect password. Please try again.")
        if (user.role != role.name) {
            return AuthResult.Error("This email belongs to a ${Role.valueOf(user.role).label} account. Please use that portal.")
        }
        return AuthResult.Ok(user)
    }

    private fun validate(name: String, email: String, password: String, signup: Boolean): String? = when {
        signup && name.isBlank() -> "Please enter your name."
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Enter a valid email address."
        password.length < 6 -> "Password must be at least 6 characters."
        else -> null
    }

    fun startSession(user: User) {
        currentUser = user
        role = Role.valueOf(user.role)
        if (user.proId > 0) providerId = user.proId
    }

    /** Restores a saved session after the app restarts. Returns false if the account is gone. */
    suspend fun restore(userId: Int): Boolean {
        val user = withContext(Dispatchers.IO) { db.userDao().byId(userId) } ?: return false
        startSession(user)
        return true
    }

    fun logout() {
        currentUser = null
        role = null
    }

    // ================================================================= helpers

    fun dateLabel(offset: Int): String = when (offset) {
        0 -> "Today"
        1 -> "Tomorrow"
        else -> SimpleDateFormat("EEE, d MMM", Locale.ENGLISH)
            .format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }.time)
    }

    fun pro(id: Int): Pro = pros.first { it.id == id }

    fun commissionFor(p: Pro): Float =
        if (p.proPlan) (commissionRate - Pricing.PRO_COMMISSION_DISCOUNT).coerceAtLeast(0.05f) else commissionRate

    fun bestProFor(categoryId: String): Pro? =
        pros.filter { it.categoryId == categoryId && it.verified && !it.suspended && it.online }
            .sortedWith(compareByDescending<Pro> { it.proPlan }.thenByDescending { it.rating })
            .firstOrNull()

    private fun updateUser(f: (User) -> User) {
        val u = currentUser ?: return
        val n = f(u)
        currentUser = n
        io.launch { db.userDao().update(n) }
    }

    private fun updatePro(id: Int, f: (Pro) -> Pro) {
        val i = pros.indexOfFirst { it.id == id }
        if (i < 0) return
        val n = f(pros[i])
        pros[i] = n
        io.launch { db.proDao().upsert(n) }
    }

    private fun updateBooking(id: Int, f: (Booking) -> Booking) {
        val i = bookings.indexOfFirst { it.id == id }
        if (i < 0) return
        val n = f(bookings[i])
        bookings[i] = n
        io.launch { db.bookingDao().upsert(n) }
    }

    private fun saveSetting(name: String, value: String) {
        io.launch { db.settingDao().put(Setting(name, value)) }
    }

    // ================================================================= customer actions

    fun createBooking(
        service: Service, dayOffset: Int, time: String, address: String,
        couponPct: Int, emergency: Boolean, payMethod: String
    ): Booking {
        val p = bestProFor(service.categoryId) ?: pros.first { it.categoryId == service.categoryId }
        val q = Pricing.quote(service.basePrice, couponPct, isPlus, emergency, commissionFor(p))
        if (payMethod == "Wallet") updateUser { it.copy(wallet = (it.wallet - q.total).coerceAtLeast(0)) }
        val b = Booking(
            id = nextBookingId++, serviceId = service.id, proId = p.id, customer = userName, address = address,
            dayOffset = dayOffset, dateLabel = if (emergency) "Today" else dateLabel(dayOffset),
            timeLabel = if (emergency) "ASAP - about 30 min" else time,
            status = BookingStatus.Requested, base = q.base, discount = q.discount,
            customerFee = q.customerFee, emergencyFee = q.emergencyFee, gst = q.gst, total = q.total,
            commission = q.commission, payout = q.payout, emergency = emergency, payMethod = payMethod,
            customerId = currentUser?.id ?: -1
        )
        bookings.add(0, b)
        io.launch { db.bookingDao().upsert(b) }
        return b
    }

    fun setStatus(id: Int, status: BookingStatus) = updateBooking(id) { it.copy(status = status) }

    /** Customer cancels. A booking paid from the wallet is refunded in full. */
    fun cancelBooking(id: Int) {
        val b = bookings.firstOrNull { it.id == id } ?: return
        if (b.status != BookingStatus.Requested && b.status != BookingStatus.Accepted) return
        updateBooking(id) { it.copy(status = BookingStatus.Cancelled) }
        if (b.payMethod == "Wallet" && b.customerId == currentUser?.id) addMoney(b.total)
    }

    /** Marks a job done today, which credits the professional and books platform revenue. */
    fun complete(id: Int) {
        val b = bookings.firstOrNull { it.id == id } ?: return
        updateBooking(id) { it.copy(status = BookingStatus.Completed, dayOffset = 0) }
        updatePro(b.proId) { it.copy(jobs = it.jobs + 1) }
    }

    fun rate(id: Int, stars: Int) {
        val b = bookings.firstOrNull { it.id == id } ?: return
        updateBooking(id) { it.copy(rating = stars) }
        // Move the professional's average rating a little towards this review.
        updatePro(b.proId) {
            val n = it.jobs.coerceAtLeast(1)
            val avg = if (it.rating == 0f) stars.toFloat() else (it.rating * n + stars) / (n + 1)
            it.copy(rating = (avg * 10).roundToInt() / 10f)
        }
    }

    fun subscribePlus() {
        if (isPlus) return
        updateUser { it.copy(isPlus = true) }
        plusMembers++
        saveSetting("plusMembers", plusMembers.toString())
    }

    fun addMoney(amount: Int) = updateUser { it.copy(wallet = it.wallet + amount) }

    // ================================================================= professional actions

    fun balanceOf(pid: Int): Int =
        bookings.filter { it.proId == pid && it.status == BookingStatus.Completed }.sumOf { it.payout } -
            (pros.firstOrNull { it.id == pid }?.withdrawn ?: 0)

    fun withdraw(pid: Int, amount: Int, instant: Boolean) {
        val fee = if (instant) (amount * Pricing.INSTANT_PAYOUT_FEE).roundToInt() else 0
        updatePro(pid) { it.copy(withdrawn = it.withdrawn + amount) }
        payoutFees += fee
        saveSetting("payoutFees", payoutFees.toString())
    }

    fun setProPlan(pid: Int, on: Boolean) {
        val p = pros.firstOrNull { it.id == pid } ?: return
        if (p.proPlan == on) return
        updatePro(pid) { it.copy(proPlan = on) }
        proSubscribers += if (on) 1 else -1
        saveSetting("proSubscribers", proSubscribers.toString())
    }

    fun setOnline(pid: Int, on: Boolean) = updatePro(pid) { it.copy(online = on) }

    // ================================================================= admin actions

    fun setVerified(pid: Int, v: Boolean) = updatePro(pid) { it.copy(verified = v, suspended = if (v) false else it.suspended) }

    fun setSuspended(pid: Int, s: Boolean) = updatePro(pid) { it.copy(suspended = s) }

    fun updateCommission(rate: Float) {
        commissionRate = rate
        saveSetting("commission", rate.toString())
    }

    // ================================================================= revenue analytics

    private fun done() = bookings.filter { it.status == BookingStatus.Completed }

    val gmv: Int get() = done().sumOf { it.base - it.discount + it.customerFee + it.emergencyFee }
    val commissionRevenue: Int get() = done().sumOf { it.commission }
    val feeRevenue: Int get() = done().sumOf { it.customerFee }
    val emergencyRevenue: Int get() = done().sumOf { it.emergencyFee }
    val mrr: Int get() = plusMembers * Pricing.PLUS_PRICE + proSubscribers * Pricing.PRO_PRICE
    val subscriptionRevenue: Int get() = mrr / 4 // weekly share of monthly recurring revenue
    val totalRevenue: Int get() = commissionRevenue + feeRevenue + emergencyRevenue + subscriptionRevenue + payoutFees

    /** Booking driven revenue for the last 7 days, oldest first. */
    fun dailyRevenue(): List<Int> = (-6..0).map { d -> done().filter { it.dayOffset == d }.sumOf { it.platformRevenue } }

    fun dayLabels(): List<String> = (-6..0).map { d ->
        if (d == 0) "Today"
        else SimpleDateFormat("EEE", Locale.ENGLISH).format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, d) }.time)
    }

    fun dailyEarnings(pid: Int): List<Int> = (-6..0).map { d -> done().filter { it.proId == pid && it.dayOffset == d }.sumOf { it.payout } }

    // ================================================================= first-launch seed data

    private suspend fun seed(database: AppDatabase) {
        database.proDao().upsertAll(Catalog.pros)

        fun demoUser(name: String, email: String, role: Role, city: String, proId: Int = 0, wallet: Int = 0): User {
            val salt = PasswordHasher.newSalt()
            return User(
                name = name, email = email, passwordHash = PasswordHasher.hash(DEMO_PASSWORD, salt), salt = salt,
                role = role.name, city = city, proId = proId, wallet = wallet, createdAt = System.currentTimeMillis()
            )
        }

        val customerId = database.userDao().insert(demoUser("Aarav Sharma", "aarav@mistrigo.in", Role.Customer, "Lucknow", wallet = 250)).toInt()
        database.userDao().insert(demoUser("Admin", "admin@mistrigo.in", Role.Admin, "Lucknow"))
        // One demo login for every verified professional, e.g. suresh.pro@mistrigo.in
        Catalog.pros.filter { it.verified }.forEach { p ->
            database.userDao().insert(demoUser(p.name, p.name.substringBefore(' ').lowercase() + ".pro@mistrigo.in", Role.Provider, p.city, proId = p.id))
        }

        database.settingDao().put(Setting("commission", "0.15"))
        database.settingDao().put(Setting("plusMembers", "86"))
        database.settingDao().put(Setting("proSubscribers", "24"))
        database.settingDao().put(Setting("payoutFees", "860"))
        database.bookingDao().upsertAll(seedBookings(customerId))
    }

    private fun seedBookings(customerId: Int): List<Booking> {
        val rnd = Random(7)
        val names = listOf("Neha Kapoor", "Rahul Mehta", "Priya Singh", "Amit Tripathi", "Sana Fatima", "Vivek Mishra", "Kavita Rao", "Ankit Dubey", "Ritu Agrawal", "Harsh Pandey")
        val verified = Catalog.pros.filter { it.verified }
        val out = mutableListOf<Booking>()
        var id = 1
        for (d in -6..0) {
            repeat(if (d == 0) 9 else 12 + rnd.nextInt(8)) {
                val s = Catalog.services.random(rnd)
                val p = verified.filter { it.categoryId == s.categoryId }.random(rnd)
                val emergency = rnd.nextInt(12) == 0
                val rate = if (p.proPlan) 0.10f else 0.15f
                val q = Pricing.quote(s.basePrice, if (rnd.nextInt(4) == 0) 10 else 0, false, emergency, rate)
                out.add(
                    Booking(
                        id++, s.id, p.id, names.random(rnd), Catalog.localities.random(rnd) + ", " + p.city, d, dateLabel(d), "Done",
                        BookingStatus.Completed, q.base, q.discount, q.customerFee, q.emergencyFee, q.gst, q.total,
                        q.commission, q.payout, emergency, listOf("UPI", "Cash", "Card").random(rnd), 4 + rnd.nextInt(2)
                    )
                )
            }
        }
        fun live(sid: Int, pid: Int, cust: String, off: Int, time: String, status: BookingStatus, loc: String): Booking {
            val s = Catalog.service(sid)
            val p = Catalog.pros.first { it.id == pid }
            val q = Pricing.quote(s.basePrice, 0, false, false, if (p.proPlan) 0.10f else 0.15f)
            return Booking(id++, sid, pid, cust, loc, off, dateLabel(off), time, status, q.base, q.discount, q.customerFee,
                q.emergencyFee, q.gst, q.total, q.commission, q.payout, false, "UPI", 0,
                customerId = if (cust == "Aarav Sharma") customerId else -1)
        }
        out.add(live(1, 1, "Neha Kapoor", 0, "4:00 PM", BookingStatus.Requested, "Gomti Nagar, Lucknow"))
        out.add(live(2, 1, "Rahul Mehta", 1, "11:00 AM", BookingStatus.Requested, "Aliganj, Lucknow"))
        out.add(live(3, 1, "Priya Singh", 1, "2:00 PM", BookingStatus.Accepted, "Indira Nagar, Lucknow"))
        out.add(live(4, 3, "Aarav Sharma", 2, "10:00 AM", BookingStatus.Accepted, "Gomti Nagar, Lucknow"))
        out.add(live(14, 8, "Aarav Sharma", 1, "5:00 PM", BookingStatus.Requested, "Gomti Nagar, Lucknow"))
        out.add(live(7, 5, "Aarav Sharma", -3, "9:00 AM", BookingStatus.Completed, "Gomti Nagar, Lucknow").copy(rating = 0))
        return out
    }
}
