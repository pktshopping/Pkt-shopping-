package com.example.data

import android.net.Uri
import com.example.model.CartItem
import com.example.model.CheckoutFormState
import com.example.model.GeneratedOrder
import kotlin.random.Random

object WhatsAppOrderFormatter {

    fun generateOrder(
        cartItems: List<CartItem>,
        form: CheckoutFormState
    ): GeneratedOrder {
        val randomCode = Random.nextInt(1000, 10000)
        val orderId = "PKT-$randomCode"
        val grandTotal = cartItems.sumOf { it.subtotalInr }
        val totalItems = cartItems.sumOf { it.quantity }

        val message = buildString {
            appendLine("*${StoreCatalog.STORE_NAME}*")
            appendLine("_Pattukkottai Local Delivery Order_")
            appendLine("────────────────────────")
            appendLine("*Order ID:* #$orderId")
            appendLine()
            appendLine("*Customer Details:*")
            appendLine("Name: ${form.customerName.trim()}")
            appendLine("Phone: ${form.mobileNumber.trim()}")
            appendLine("Delivery Area: ${form.selectedArea} (Pattukkottai)")
            appendLine("Address: ${form.fullAddress.trim()}")
            appendLine()
            appendLine("*Order Items ($totalItems):*")
            cartItems.forEachIndexed { index, item ->
                appendLine(
                    "${index + 1}. ${item.product.englishName} (${item.product.tamilName})"
                )
                appendLine(
                    "   Pack: ${item.variant.label} × ${item.quantity} = ₹${item.subtotalInr}"
                )
            }
            appendLine("────────────────────────")
            appendLine("Delivery Charge: *FREE* (Pattukkottai Local)")
            appendLine("*Grand Total: ₹$grandTotal*")
            appendLine("*Payment Mode:* ${form.paymentMethod.title}")
            appendLine("────────────────────────")
            append("Please confirm my Pattukkottai same-day delivery. Thank you!")
        }

        val url = "https://wa.me/${StoreCatalog.STORE_WHATSAPP_NUMBER}?text=${Uri.encode(message)}"

        return GeneratedOrder(
            orderId = orderId,
            formattedMessage = message,
            whatsAppUrl = url,
            grandTotalInr = grandTotal,
            totalItemCount = totalItems,
            deliveryArea = form.selectedArea,
            paymentMethod = form.paymentMethod
        )
    }

    fun supportChatUrl(): String {
        val greeting = "Vanakkam! I would like to enquire about PKT Natural Oils & Masala delivery in Pattukkottai."
        return "https://wa.me/${StoreCatalog.STORE_WHATSAPP_NUMBER}?text=${Uri.encode(greeting)}"
    }
}
