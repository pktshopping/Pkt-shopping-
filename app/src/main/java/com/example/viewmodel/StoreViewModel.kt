package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CustomerPreferencesRepository
import com.example.data.StoreCatalog
import com.example.data.WhatsAppOrderFormatter
import com.example.model.CartItem
import com.example.model.CheckoutFormState
import com.example.model.GeneratedOrder
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductVariant
import com.example.model.StoreTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreUiState(
    val activeTab: StoreTab = StoreTab.HOME,
    val products: List<Product> = StoreCatalog.products,
    val selectedCategoryFilter: ProductCategory? = null,
    val searchQuery: String = "",
    val selectedVariants: Map<String, String> = StoreCatalog.products.associate {
        it.id to it.variants.first().id
    },
    val cartItems: List<CartItem> = emptyList(),
    val checkoutForm: CheckoutFormState = CheckoutFormState(),
    val pendingOrderDialog: GeneratedOrder? = null
) {
    val totalCartItems: Int get() = cartItems.sumOf { it.quantity }
    val grandTotalInr: Int get() = cartItems.sumOf { it.subtotalInr }

    fun selectedVariantFor(product: Product): ProductVariant {
        val variantId = selectedVariants[product.id]
        return product.variants.firstOrNull { it.id == variantId } ?: product.variants.first()
    }

    fun quantityInCart(productId: String, variantId: String): Int {
        val key = "${productId}__${variantId}"
        return cartItems.firstOrNull { it.key == key }?.quantity ?: 0
    }

    val filteredProducts: List<Product>
        get() {
            val q = searchQuery.trim().lowercase()
            return products.filter { product ->
                val matchesCategory = selectedCategoryFilter == null || product.category == selectedCategoryFilter
                val matchesQuery = q.isEmpty() ||
                    product.englishName.lowercase().contains(q) ||
                    product.tamilName.contains(searchQuery.trim()) ||
                    product.description.lowercase().contains(q) ||
                    product.highlightTag.lowercase().contains(q)
                matchesCategory && matchesQuery
            }
        }
}

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = CustomerPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(StoreUiState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = prefsRepo.savedDetails.first()
            _uiState.update { state ->
                state.copy(
                    checkoutForm = state.checkoutForm.copy(
                        customerName = saved.name,
                        mobileNumber = saved.mobile,
                        selectedArea = saved.area,
                        fullAddress = saved.address,
                        paymentMethod = saved.paymentMethod
                    )
                )
            }
        }
    }

    fun selectTab(tab: StoreTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openCategory(category: ProductCategory?) {
        _uiState.update {
            it.copy(
                activeTab = StoreTab.CATEGORIES,
                selectedCategoryFilter = category
            )
        }
    }

    fun setCategoryFilter(category: ProductCategory?) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectVariant(productId: String, variantId: String) {
        _uiState.update { state ->
            state.copy(
                selectedVariants = state.selectedVariants + (productId to variantId)
            )
        }
    }

    fun addToCart(product: Product, variant: ProductVariant) {
        val key = "${product.id}__${variant.id}"
        _uiState.update { state ->
            val existing = state.cartItems.firstOrNull { it.key == key }
            val updatedList = if (existing != null) {
                state.cartItems.map {
                    if (it.key == key) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                state.cartItems + CartItem(product = product, variant = variant, quantity = 1)
            }
            state.copy(cartItems = updatedList)
        }
    }

    fun decrementCartItem(productId: String, variantId: String) {
        val key = "${productId}__${variantId}"
        _uiState.update { state ->
            val updatedList = state.cartItems.mapNotNull { item ->
                if (item.key != key) {
                    item
                } else if (item.quantity > 1) {
                    item.copy(quantity = item.quantity - 1)
                } else {
                    null
                }
            }
            state.copy(cartItems = updatedList)
        }
    }

    fun removeCartItem(productId: String, variantId: String) {
        val key = "${productId}__${variantId}"
        _uiState.update { state ->
            state.copy(cartItems = state.cartItems.filterNot { it.key == key })
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(cartItems = emptyList()) }
    }

    fun updateCustomerName(value: String) {
        _uiState.update { state ->
            state.copy(
                checkoutForm = state.checkoutForm.copy(
                    customerName = value,
                    nameError = null
                )
            )
        }
    }

    fun updateMobileNumber(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(10)
        _uiState.update { state ->
            state.copy(
                checkoutForm = state.checkoutForm.copy(
                    mobileNumber = digitsOnly,
                    mobileError = null
                )
            )
        }
    }

    fun updateDeliveryArea(area: String) {
        _uiState.update { state ->
            state.copy(
                checkoutForm = state.checkoutForm.copy(
                    selectedArea = area,
                    areaError = null
                )
            )
        }
    }

    fun updateFullAddress(value: String) {
        _uiState.update { state ->
            state.copy(
                checkoutForm = state.checkoutForm.copy(
                    fullAddress = value,
                    addressError = null
                )
            )
        }
    }

    fun updatePaymentMethod(method: PaymentMethod) {
        _uiState.update { state ->
            state.copy(
                checkoutForm = state.checkoutForm.copy(paymentMethod = method)
            )
        }
    }

    /**
     * Validates the Pattukkottai checkout form and builds a formatted WhatsApp order.
     * Returns the GeneratedOrder when valid, or null when validation fails.
     */
    fun validateAndPrepareOrder(): GeneratedOrder? {
        val currentState = _uiState.value
        if (currentState.cartItems.isEmpty()) return null

        val form = currentState.checkoutForm
        val nameError = if (form.customerName.trim().length < 2) {
            "Please enter your full name."
        } else null

        val mobileDigits = form.mobileNumber.filter { it.isDigit() }
        val mobileError = if (mobileDigits.length != 10 || mobileDigits.first() !in '6'..'9') {
            "Enter a valid 10-digit Indian mobile number."
        } else null

        val areaError = if (form.selectedArea.isBlank() || form.selectedArea !in StoreCatalog.PATTUKKOTTAI_AREAS) {
            "Select your Pattukkottai delivery area."
        } else null

        val addressError = if (form.fullAddress.trim().length < 8) {
            "Enter full door no., street address & landmark."
        } else null

        if (nameError != null || mobileError != null || areaError != null || addressError != null) {
            _uiState.update { state ->
                state.copy(
                    checkoutForm = state.checkoutForm.copy(
                        nameError = nameError,
                        mobileError = mobileError,
                        areaError = areaError,
                        addressError = addressError
                    )
                )
            }
            return null
        }

        // Save valid customer details locally for faster future ordering
        viewModelScope.launch {
            prefsRepo.saveDetails(
                name = form.customerName,
                mobile = form.mobileNumber,
                area = form.selectedArea,
                address = form.fullAddress,
                paymentMethod = form.paymentMethod
            )
        }

        val order = WhatsAppOrderFormatter.generateOrder(
            cartItems = currentState.cartItems,
            form = form
        )
        _uiState.update { it.copy(pendingOrderDialog = order) }
        return order
    }

    fun dismissOrderDialog(clearBasket: Boolean = false) {
        _uiState.update { state ->
            state.copy(
                pendingOrderDialog = null,
                cartItems = if (clearBasket) emptyList() else state.cartItems
            )
        }
    }
}
