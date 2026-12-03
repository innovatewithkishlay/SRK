package com.fixmate.app.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class Role(val label: String) { Customer("Customer"), Provider("Professional"), Admin("Admin") }

enum class BookingStatus(val label: String) {
    Requested("Awaiting pro"),
    Accepted("Confirmed"),
    InProgress("In progress"),
    Completed("Completed"),
    Cancelled("Cancelled"),
    Rejected("Declined")
}

// ---------------------------------------------------------------- static catalog (not stored in DB)

data class Category(
    val id: String,
    val name: String,
    val hindi: String,
    val icon: ImageVector,
    val tint: Color,
    val soft: Color
)

data class Service(
    val id: Int,
    val categoryId: String,
    val name: String,
    val description: String,
    val basePrice: Int,
    val duration: String,
    val rating: Float,
    val reviews: Int,
    val inclusions: List<String>
)

data class Quote(
    val base: Int,
    val discount: Int,
    val customerFee: Int,
    val emergencyFee: Int,
    val gst: Int,
    val total: Int,
    val commission: Int,
    val payout: Int
)

// ---------------------------------------------------------------- database tables

/** An account. Passwords are never stored: only a salted hash. */
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val role: String,
    val city: String,
    val proId: Int = 0,          // for Professional accounts: the matching row in `pros`
    val isPlus: Boolean = false,
    val wallet: Int = 0,
    val createdAt: Long = 0L
)

@Entity(tableName = "pros")
data class Pro(
    @PrimaryKey val id: Int,
    val name: String,
    val categoryId: String,
    val city: String,
    val rating: Float,
    val jobs: Int,
    val years: Int,
    val verified: Boolean,
    val proPlan: Boolean,
    val suspended: Boolean = false,
    val online: Boolean = true,
    val withdrawn: Int = 0
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey val id: Int,
    val serviceId: Int,
    val proId: Int,
    val customer: String,
    val address: String,
    val dayOffset: Int,
    val dateLabel: String,
    val timeLabel: String,
    val status: BookingStatus,
    val base: Int,
    val discount: Int,
    val customerFee: Int,
    val emergencyFee: Int,
    val gst: Int,
    val total: Int,
    val commission: Int,
    val payout: Int,
    val emergency: Boolean,
    val payMethod: String,
    val rating: Int = 0,
    val customerId: Int = -1
) {
    val platformRevenue: Int get() = commission + customerFee + emergencyFee
}

/** Simple key/value table for platform settings (commission rate, subscriber counts...). */
@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val name: String,
    val value: String
)
