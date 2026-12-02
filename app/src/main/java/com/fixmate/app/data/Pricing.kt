package com.fixmate.app.data

import kotlin.math.roundToInt

/** All the revenue levers of the business live here. */
object Pricing {
    const val CUSTOMER_FEE = 29          // convenience fee per booking (free for Plus)
    const val EMERGENCY_FEE = 149        // priority dispatch fee for SOS jobs
    const val GST_RATE = 0.18f
    const val PLUS_PRICE = 149           // customer membership / month
    const val PRO_PRICE = 399            // professional subscription / month
    const val PLUS_DISCOUNT_PCT = 5
    const val INSTANT_PAYOUT_FEE = 0.02f // 2% for instant withdrawal
    const val PRO_COMMISSION_DISCOUNT = 0.05f

    val coupons = mapOf("FIRST20" to 20, "UP10" to 10, "MISTRI15" to 15)

    fun quote(base: Int, couponPct: Int, plus: Boolean, emergency: Boolean, commissionRate: Float): Quote {
        val pct = couponPct + if (plus) PLUS_DISCOUNT_PCT else 0
        val discount = base * pct / 100
        val fee = if (plus) 0 else CUSTOMER_FEE
        val em = if (emergency) EMERGENCY_FEE else 0
        val gst = ((fee + em) * GST_RATE).roundToInt()
        val net = base - discount
        val commission = (net * commissionRate).roundToInt()
        return Quote(base, discount, fee, em, gst, net + fee + em + gst, commission, net - commission)
    }
}
