package com.fixmate.app.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Role(val label: String) { Customer("Customer"), Provider("Professional"), Admin("Admin") }

enum class BookingStatus(val label: String) {
    Requested("Awaiting pro"),
    Accepted("Confirmed"),
    InProgress("In progress"),
    Completed("Completed"),
    Cancelled("Cancelled"),
    Rejected("Declined")
}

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

data class Pro(
    val id: Int,
    val name: String,
    val categoryId: String,
    val city: String,
    val rating: Float,
    val jobs: Int,
    val years: Int,
    val verified: Boolean,
    val proPlan: Boolean,
    val suspended: Boolean = false,
    val online: Boolean = true
)

data class Booking(
    val id: Int,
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
    val rating: Int = 0
) {
    val platformRevenue: Int get() = commission + customerFee + emergencyFee
}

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
