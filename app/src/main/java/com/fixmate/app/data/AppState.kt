package com.fixmate.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Single in-memory source of truth shared by the Customer, Professional and Admin portals,
 * so one booking flows end to end: customer books -> pro accepts/completes -> admin revenue grows.
 */
object AppState {
    const val BRAND = "MistriGo"
    const val TAGLINE = "घर का हर काम, एक टैप में"

    var role by mutableStateOf<Role?>(null)
    var userName by mutableStateOf("Aarav Sharma")
    var city by mutableStateOf("Lucknow")
    var providerId by mutableIntStateOf(1)

    var isPlus by mutableStateOf(false)
    var wallet by mutableIntStateOf(250)

    var commissionRate by mutableFloatStateOf(0.15f)
    var plusMembers by mutableIntStateOf(86)
    var proSubscribers by mutableIntStateOf(24)
    var payoutFees by mutableIntStateOf(860)
    const val customersBase = 1248

    val pros: SnapshotStateList<Pro> = mutableStateListOf<Pro>().apply { addAll(Catalog.pros) }
    val bookings: SnapshotStateList<Booking> = mutableStateListOf<Booking>().apply { addAll(seedBookings()) }
    val withdrawn = mutableStateMapOf<Int, Int>()

    private var nextId = 1000

    // ---------- helpers ----------
    fun dateLabel(offset: Int): String = when (offset) {
        0 -> "Today"
        1 -> "Tomorrow"
        else -> {
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            SimpleDateFormat("EEE, d MMM", Locale.ENGLISH).format(c.time)
        }
    }

    fun pro(id: Int): Pro = pros.first { it.id == id }

    fun commissionFor(p: Pro): Float =
        if (p.proPlan) (commissionRate - Pricing.PRO_COMMISSION_DISCOUNT).coerceAtLeast(0.05f) else commissionRate

    fun bestProFor(categoryId: String): Pro? =
        pros.filter { it.categoryId == categoryId && it.verified && !it.suspended && it.online }
            .sortedWith(compareByDescending<Pro> { it.proPlan }.thenByDescending { it.rating })
            .firstOrNull()

    // ---------- customer actions ----------
    fun createBooking(
        service: Service, dayOffset: Int, time: String, address: String,
        couponPct: Int, emergency: Boolean, payMethod: String
    ): Booking {
        val p = bestProFor(service.categoryId) ?: pros.first { it.categoryId == service.categoryId }
        val q = Pricing.quote(service.basePrice, couponPct, isPlus, emergency, commissionFor(p))
        if (payMethod == "Wallet") wallet = (wallet - q.total).coerceAtLeast(0)
        val b = Booking(
            id = nextId++, serviceId = service.id, proId = p.id, customer = userName, address = address,
            dayOffset = dayOffset, dateLabel = if (emergency) "Today" else dateLabel(dayOffset),
            timeLabel = if (emergency) "ASAP - about 30 min" else time,
            status = BookingStatus.Requested, base = q.base, discount = q.discount,
            customerFee = q.customerFee, emergencyFee = q.emergencyFee, gst = q.gst, total = q.total,
            commission = q.commission, payout = q.payout, emergency = emergency, payMethod = payMethod
        )
        bookings.add(0, b)
        return b
    }

    fun setStatus(id: Int, status: BookingStatus) {
        val i = bookings.indexOfFirst { it.id == id }
        if (i >= 0) bookings[i] = bookings[i].copy(status = status)
    }

    /** Marks a job done today, which credits the professional and books platform revenue. */
    fun complete(id: Int) {
        val i = bookings.indexOfFirst { it.id == id }
        if (i >= 0) bookings[i] = bookings[i].copy(status = BookingStatus.Completed, dayOffset = 0)
    }

    fun rate(id: Int, stars: Int) {
        val i = bookings.indexOfFirst { it.id == id }
        if (i >= 0) bookings[i] = bookings[i].copy(rating = stars)
    }

    fun subscribePlus() {
        if (!isPlus) { isPlus = true; plusMembers++ }
    }

    fun addMoney(amount: Int) { wallet += amount }

    // ---------- provider actions ----------
    fun balanceOf(pid: Int): Int =
        bookings.filter { it.proId == pid && it.status == BookingStatus.Completed }.sumOf { it.payout } - (withdrawn[pid] ?: 0)

    fun withdraw(pid: Int, amount: Int, instant: Boolean) {
        val fee = if (instant) (amount * Pricing.INSTANT_PAYOUT_FEE).roundToInt() else 0
        withdrawn[pid] = (withdrawn[pid] ?: 0) + amount
        payoutFees += fee
    }

    fun setProPlan(pid: Int, on: Boolean) {
        val i = pros.indexOfFirst { it.id == pid }
        if (i >= 0 && pros[i].proPlan != on) {
            pros[i] = pros[i].copy(proPlan = on)
            proSubscribers += if (on) 1 else -1
        }
    }

    fun setOnline(pid: Int, on: Boolean) {
        val i = pros.indexOfFirst { it.id == pid }
        if (i >= 0) pros[i] = pros[i].copy(online = on)
    }

    // ---------- admin actions ----------
    fun setVerified(pid: Int, v: Boolean) {
        val i = pros.indexOfFirst { it.id == pid }
        if (i >= 0) pros[i] = pros[i].copy(verified = v, suspended = if (v) false else pros[i].suspended)
    }

    fun setSuspended(pid: Int, s: Boolean) {
        val i = pros.indexOfFirst { it.id == pid }
        if (i >= 0) pros[i] = pros[i].copy(suspended = s)
    }

    // ---------- revenue analytics ----------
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

    // ---------- seed data ----------
    private fun seedBookings(): List<Booking> {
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
                q.emergencyFee, q.gst, q.total, q.commission, q.payout, false, "UPI", 0)
        }
        out.add(0, live(1, 1, "Neha Kapoor", 0, "4:00 PM", BookingStatus.Requested, "Gomti Nagar, Lucknow"))
        out.add(0, live(2, 1, "Rahul Mehta", 1, "11:00 AM", BookingStatus.Requested, "Aliganj, Lucknow"))
        out.add(0, live(3, 1, "Priya Singh", 1, "2:00 PM", BookingStatus.Accepted, "Indira Nagar, Lucknow"))
        out.add(0, live(4, 3, "Aarav Sharma", 2, "10:00 AM", BookingStatus.Accepted, "Gomti Nagar, Lucknow"))
        out.add(0, live(14, 8, "Aarav Sharma", 1, "5:00 PM", BookingStatus.Requested, "Gomti Nagar, Lucknow"))
        out.add(live(7, 5, "Aarav Sharma", -3, "9:00 AM", BookingStatus.Completed, "Gomti Nagar, Lucknow"))
        return out
    }
}
