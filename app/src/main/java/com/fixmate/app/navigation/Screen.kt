package com.fixmate.app.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val PORTALS = "portals"
    const val AUTH = "auth/{role}"
    fun auth(role: String) = "auth/$role"

    const val CUSTOMER = "customer"
    const val PROVIDER = "provider"
    const val ADMIN = "admin"

    const val CATEGORY = "category/{id}"
    fun category(id: String) = "category/$id"
    const val SERVICE = "service/{id}"
    fun service(id: Int) = "service/$id"
    const val CHECKOUT = "checkout/{id}/{emergency}"
    fun checkout(id: Int, emergency: Boolean) = "checkout/$id/$emergency"
    const val SUCCESS = "success/{id}"
    fun success(id: Int) = "success/$id"
    const val PLUS = "plus"
    const val SOS = "sos"
    const val BUSINESS = "business"
}
