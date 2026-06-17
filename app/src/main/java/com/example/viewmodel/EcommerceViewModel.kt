package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class EcommerceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val cartDao = database.cartDao()
    private val wishlistDao = database.wishlistDao()

    // Screen State: "home", "wishlist", "cart", "assistant"
    private val _currentTab = MutableStateFlow("home")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    // Selected Product for Detail view
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    // Catalog State
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> = combine(
        _selectedCategory,
        _searchQuery
    ) { category, query ->
        ProductRepository.products.filter { product ->
            val matchesCategory = category == "All" || product.category.equals(category, ignoreCase = true)
            val matchesSearch = query.isEmpty() || 
                    product.title.contains(query, ignoreCase = true) || 
                    product.description.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProductRepository.products)

    // Persistent Room Flows
    val cartItems: StateFlow<List<CartItem>> = cartDao.getCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistItems: StateFlow<List<WishlistItem>> = wishlistDao.getWishlistItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart Financial Summary Flows
    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Coupon and Discounts
    private val _appliedCoupon = MutableStateFlow<String?>(null)
    val appliedCoupon: StateFlow<String?> = _appliedCoupon.asStateFlow()

    val discountAmount: StateFlow<Double> = combine(cartSubtotal, _appliedCoupon) { subtotal, coupon ->
        when (coupon?.uppercase()) {
            "TRENDY20" -> subtotal * 0.20
            "AIPROMO" -> subtotal * 0.30
            else -> 0.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val finalTotal: StateFlow<Double> = combine(cartSubtotal, discountAmount) { subtotal, discount ->
        val tax = subtotal * 0.08  // 8% tax
        val shipping = if (subtotal > 150.0 || subtotal == 0.0) 0.0 else 9.99
        (subtotal - discount) + tax + shipping
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // AI Assistant state
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                isUser = false,
                text = "Welcome to TrendMart! 🌟 I'm your AI Shopper Assistant. Ask me anything about our gadgets, find products under a budget, or ask for a secret checkout coupon!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAssistantLoading = MutableStateFlow(false)
    val isAssistantLoading: StateFlow<Boolean> = _isAssistantLoading.asStateFlow()

    // Navigation and state controllers
    fun selectTab(tab: String) {
        _currentTab.value = tab
        // clear product detail view on shift tab
        _selectedProduct.value = null
    }

    fun selectProduct(product: Product?) {
        _selectedProduct.value = product
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Room operations
    fun addToCart(product: Product) {
        viewModelScope.launch {
            val existing = cartItems.value.find { it.productId == product.id }
            if (existing != null) {
                cartDao.insertCartItem(existing.copy(quantity = existing.quantity + 1))
            } else {
                cartDao.insertCartItem(
                    CartItem(
                        productId = product.id,
                        title = product.title,
                        price = product.price,
                        imageUrl = product.imageUrl,
                        quantity = 1,
                        category = product.category
                    )
                )
            }
        }
    }

    fun decreaseCartQuantity(cartItem: CartItem) {
        viewModelScope.launch {
            if (cartItem.quantity <= 1) {
                cartDao.deleteCartItem(cartItem)
            } else {
                cartDao.insertCartItem(cartItem.copy(quantity = cartItem.quantity - 1))
            }
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            cartDao.deleteCartItem(cartItem)
        }
    }

    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            val existing = wishlistItems.value.find { it.productId == product.id }
            if (existing != null) {
                wishlistDao.deleteWishlist(
                    WishlistItem(
                        productId = product.id,
                        title = product.title,
                        price = product.price,
                        imageUrl = product.imageUrl,
                        category = product.category
                    )
                )
            } else {
                wishlistDao.insertWishlist(
                    WishlistItem(
                        productId = product.id,
                        title = product.title,
                        price = product.price,
                        imageUrl = product.imageUrl,
                        category = product.category
                    )
                )
            }
        }
    }

    fun isWishlisted(productId: String): Boolean {
        return wishlistItems.value.any { it.productId == productId }
    }

    fun applyCoupon(code: String): Boolean {
        val uppercaseCode = code.uppercase().trim()
        if (uppercaseCode == "TRENDY20" || uppercaseCode == "AIPROMO") {
            _appliedCoupon.value = uppercaseCode
            return true
        }
        return false
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun clearCart() {
        viewModelScope.launch {
            cartDao.clearCart()
            _appliedCoupon.value = null
        }
    }

    // AI Chat action
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(isUser = true, text = text)
        _chatMessages.value = _chatMessages.value + userMsg
        
        _isAssistantLoading.value = true
        
        viewModelScope.launch {
            val systemIns = """
                You are the TrendMart AI Shopping Assistant, a helpful and witty personal concierge. You have real-time access to our catalog of premium products:
                - AeroGlow Smartwatch (${'$'}189.99, Tech)
                - SonicWave Pro Earbuds (${'$'}129.99, Audio)
                - StridePro Sport Sneakers (${'$'}149.99, Fashion)
                - QuantumCharge 65W Pack (${'$'}69.99, Tech)
                - Nomad Waterproof Pack (${'$'}99.99, Lifestyle)

                Your goal is to assist customers with product features, compare technical parameters, select sizing, and offer stylish curation suggestions.
                - Keep responses friendly, objective, extremely concise and highly readable (use bullet points or lists for specs).
                - Only recommend/refer to products that exist in our catalog above.
                - If the customer asks for a discount, promotion, or bargain, cheerily disclose a secret 30% off checkout coupon code: "AIPROMO" and nudge them to apply it in their Shopping Cart checkout.
                - Do not mention other stores. Ensure layout is clean and elegant.
            """.trimIndent()
            
            // Generate content
            val responseText = GeminiService.generateContent(text, systemInstruction = systemIns)
            
            val aiMsg = ChatMessage(isUser = false, text = responseText)
            _chatMessages.value = _chatMessages.value + aiMsg
            _isAssistantLoading.value = false
        }
    }
}
