package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PaymentMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.customerDataStore by preferencesDataStore(name = "pkt_customer_prefs")

data class SavedCustomerDetails(
    val name: String = "",
    val mobile: String = "",
    val area: String = "",
    val address: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.COD
)

class CustomerPreferencesRepository(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("customer_name")
        val MOBILE = stringPreferencesKey("customer_mobile")
        val AREA = stringPreferencesKey("delivery_area")
        val ADDRESS = stringPreferencesKey("full_address")
        val PAYMENT = stringPreferencesKey("payment_method")
    }

    val savedDetails: Flow<SavedCustomerDetails> = context.customerDataStore.data.map { prefs ->
        val paymentName = prefs[Keys.PAYMENT] ?: PaymentMethod.COD.name
        val method = PaymentMethod.entries.firstOrNull { it.name == paymentName } ?: PaymentMethod.COD
        SavedCustomerDetails(
            name = prefs[Keys.NAME].orEmpty(),
            mobile = prefs[Keys.MOBILE].orEmpty(),
            area = prefs[Keys.AREA].orEmpty(),
            address = prefs[Keys.ADDRESS].orEmpty(),
            paymentMethod = method
        )
    }

    suspend fun saveDetails(
        name: String,
        mobile: String,
        area: String,
        address: String,
        paymentMethod: PaymentMethod
    ) {
        context.customerDataStore.edit { prefs ->
            prefs[Keys.NAME] = name.trim()
            prefs[Keys.MOBILE] = mobile.trim()
            prefs[Keys.AREA] = area.trim()
            prefs[Keys.ADDRESS] = address.trim()
            prefs[Keys.PAYMENT] = paymentMethod.name
        }
    }
}
