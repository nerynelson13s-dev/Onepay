package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CartItem
import com.example.data.model.DeliveryAddress
import com.example.data.model.DemoCatalogSeed
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethodType
import com.example.data.model.PendingRegistrationData
import com.example.data.model.PlatformConfig
import com.example.data.model.Product
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.UserProfile
import com.example.data.repository.EasyPayRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class EasyPayViewModel(
    private val repository: EasyPayRepository,
    val currentUserId: String,
    val authEmail: String,
    val authDisplayName: String,
    val isEmailVerified: Boolean,
    pendingRegistration: PendingRegistrationData?,
) : ViewModel() {

    private companion object {
        const val TAG = "EasyPayVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private fun <T> Flow<T>.toUiState(defaultError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, defaultError, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: defaultError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiState("Erro ao carregar perfil")

    val addressesState: StateFlow<UiState<List<DeliveryAddress>>> =
        repository.observeAddresses(currentUserId)
            .toUiState("Erro ao carregar moradas")

    val productsState: StateFlow<UiState<List<Product>>> =
        repository.observeActiveProducts()
            .map { cloudProducts ->
                if (cloudProducts.isEmpty()) DemoCatalogSeed.initialProducts else cloudProducts
            }
            .toUiState("Erro ao carregar catálogo")

    val userOrdersState: StateFlow<UiState<List<Order>>> =
        repository.observeUserOrders(currentUserId)
            .toUiState("Erro ao carregar encomendas")

    val userTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeUserTickets(currentUserId)
            .toUiState("Erro ao carregar pedidos de apoio")

    val platformConfig: StateFlow<PlatformConfig> =
        repository.observePlatformConfig()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(PlatformConfig())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = PlatformConfig()
            )

    private val _isAdminAuthorized = MutableStateFlow(false)
    val isAdminAuthorized: StateFlow<Boolean> = _isAdminAuthorized.asStateFlow()

    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    val adminOrdersState: StateFlow<UiState<List<Order>>> =
        _isAdminAuthorized.flatMapLatest { allowed ->
            if (!allowed) flowOf(emptyList()) else repository.observeAllOrdersForAdmin()
        }.toUiState("Erro ao carregar encomendas administrativas")

    val adminProductsState: StateFlow<UiState<List<Product>>> =
        _isAdminAuthorized.flatMapLatest { allowed ->
            if (!allowed) flowOf(emptyList()) else repository.observeAllProductsForAdmin()
        }.toUiState("Erro ao carregar produtos administrativos")

    val adminTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        _isAdminAuthorized.flatMapLatest { allowed ->
            if (!allowed) flowOf(emptyList()) else repository.observeAllTicketsForAdmin()
        }.toUiState("Erro ao carregar pedidos administrativos")

    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        _isAdminAuthorized.flatMapLatest { allowed ->
            if (!allowed) flowOf(emptyList()) else repository.observeAllUsersForAdmin()
        }.toUiState("Erro ao carregar clientes")

    // --- UI & CART STATE ---

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _selectedPaymentMethod = MutableStateFlow(PaymentMethodType.SIMULATED_MULTICAIXA)
    val selectedPaymentMethod: StateFlow<PaymentMethodType> = _selectedPaymentMethod.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureOrCreateProfile(
                userId = currentUserId,
                defaultName = authDisplayName,
                defaultEmail = authEmail,
                pending = pendingRegistration
            )
            val admin = repository.checkIsAdmin(currentUserId, authEmail, isEmailVerified)
            _isAdminAuthorized.value = admin
        }
    }

    fun clearStatusBanner() {
        _statusBannerMessage.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun selectPaymentMethod(method: PaymentMethodType) {
        _selectedPaymentMethod.value = method
    }

    fun addToCart(product: Product) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            val existing = current[index]
            current[index] = existing.copy(quantity = (existing.quantity + 1).coerceAtMost(10))
        } else {
            current.add(CartItem(product = product, quantity = 1))
        }
        _cartItems.value = current
        _statusBannerMessage.value = "${product.title} adicionado ao carrinho."
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        val current = _cartItems.value.mapNotNull { item ->
            if (item.product.id == productId) {
                val nextQty = item.quantity + delta
                if (nextQty <= 0) null else item.copy(quantity = nextQty.coerceAtMost(10))
            } else {
                item
            }
        }
        _cartItems.value = current
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun simulateDemoTopUp(currentBalance: Double) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.addDemoBalance(currentUserId, currentBalance + 100000.0)
            _isActionBusy.value = false
            _statusBannerMessage.value = if (result.isSuccess) {
                "Reforço demonstrativo (+100.000 Kz) aplicado apenas para simulação."
            } else {
                "Não foi possível atualizar o saldo demonstrativo."
            }
        }
    }

    fun submitSimulatedOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        onSuccess: (String) -> Unit,
    ) {
        val items = _cartItems.value
        if (items.isEmpty()) {
            _statusBannerMessage.value = "Adicione pelo menos um artigo no One Shopping antes de continuar."
            return
        }
        val config = platformConfig.value
        val subtotalUsd = items.sumOf { it.product.priceUsd * it.quantity }
        val serviceFeeUsd = subtotalUsd * (config.serviceFeePercent / 100.0)
        val deliveryCostUsd = items.maxOfOrNull { it.product.estimatedShippingUsd } ?: config.baseShippingUsd
        val totalUsd = subtotalUsd + serviceFeeUsd + deliveryCostUsd
        val totalKz = totalUsd * config.exchangeRateKzPerUsd
        val itemCount = items.sumOf { it.quantity }
        val summary = items.joinToString(", ") { "${it.quantity}x ${it.product.title}" }

        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.createSimulatedOrder(
                userId = currentUserId,
                customerName = customerName,
                customerPhone = customerPhone,
                productSummary = summary,
                itemCount = itemCount,
                subtotalUsd = subtotalUsd,
                serviceFeeUsd = serviceFeeUsd,
                deliveryCostUsd = deliveryCostUsd,
                totalUsd = totalUsd,
                exchangeRateKz = config.exchangeRateKzPerUsd,
                totalKz = totalKz,
                paymentMethod = _selectedPaymentMethod.value,
                deliveryAddress = deliveryAddress,
            )
            _isActionBusy.value = false
            result.onSuccess { orderNumber ->
                _cartItems.value = emptyList()
                _statusBannerMessage.value =
                    "Solicitação $orderNumber registada em modo simulado. Acompanhe na One Delivery."
                onSuccess(orderNumber)
            }.onFailure { err ->
                _statusBannerMessage.value = err.localizedMessage ?: "Erro ao registar encomenda."
            }
        }
    }

    fun saveProfile(fullName: String, phone: String, province: String, defaultAddress: String) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.updateUserProfile(currentUserId, fullName, phone, province, defaultAddress)
            _isActionBusy.value = false
            _statusBannerMessage.value = if (result.isSuccess) {
                "Perfil atualizado com sucesso."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar perfil."
            }
        }
    }

    fun addDeliveryAddress(
        label: String,
        recipientName: String,
        phone: String,
        province: String,
        municipality: String,
        streetDetails: String,
        primaryAddress: Boolean,
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.addAddress(
                userId = currentUserId,
                label = label,
                recipientName = recipientName,
                phone = phone,
                province = province,
                municipality = municipality,
                streetDetails = streetDetails,
                primaryAddress = primaryAddress,
            )
            _isActionBusy.value = false
            _statusBannerMessage.value = if (result.isSuccess) {
                "Morada guardada na sua conta."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Verifique os dados da morada."
            }
        }
    }

    fun deleteDeliveryAddress(addressId: String) {
        viewModelScope.launch {
            repository.deleteAddress(currentUserId, addressId)
        }
    }

    fun submitSupportTicket(
        customerName: String,
        customerEmail: String,
        orderNumber: String,
        category: String,
        subject: String,
        description: String,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.createSupportTicket(
                userId = currentUserId,
                customerName = customerName,
                customerEmail = customerEmail,
                orderNumber = orderNumber,
                category = category,
                subject = subject,
                description = description,
            )
            _isActionBusy.value = false
            result.onSuccess {
                _statusBannerMessage.value = "Pedido de apoio registado na One Protection."
                onComplete()
            }.onFailure { err ->
                _statusBannerMessage.value = err.localizedMessage ?: "Preencha todos os campos corretamente."
            }
        }
    }

    // --- ADMIN ACTIONS ---

    fun unlockAdminPanel(pinCode: String): Boolean {
        val validPin = pinCode.trim() == "EP-2026"
        return if (_isAdminAuthorized.value && validPin) {
            _isAdminUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun lockAdminPanel() {
        _isAdminUnlocked.value = false
    }

    fun seedCatalogAdmin() {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.seedDemoCatalogForAdmin()
            _isActionBusy.value = false
            _statusBannerMessage.value = if (result.isSuccess) {
                "Catálogo internacional sincronizado na nuvem."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Sem permissão para publicar catálogo."
            }
        }
    }

    fun saveProductAdmin(
        productId: String?,
        title: String,
        description: String,
        category: String,
        storeName: String,
        originCountry: String,
        priceUsd: Double,
        estimatedShippingUsd: Double,
        imageKey: String,
        featured: Boolean,
        active: Boolean,
        stockStatus: String,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.saveProductAdmin(
                productId = productId,
                title = title,
                description = description,
                category = category,
                storeName = storeName,
                originCountry = originCountry,
                priceUsd = priceUsd,
                estimatedShippingUsd = estimatedShippingUsd,
                imageKey = imageKey,
                featured = featured,
                active = active,
                stockStatus = stockStatus,
            )
            _isActionBusy.value = false
            if (result.isSuccess) {
                _statusBannerMessage.value = "Produto guardado com sucesso."
                onDone()
            } else {
                _statusBannerMessage.value =
                    result.exceptionOrNull()?.localizedMessage ?: "Erro ao guardar produto."
            }
        }
    }

    fun deleteProductAdmin(productId: String) {
        viewModelScope.launch {
            val result = repository.deleteProductAdmin(productId)
            _statusBannerMessage.value = if (result.isSuccess) {
                "Produto removido."
            } else {
                "Erro ao remover produto."
            }
        }
    }

    fun updateOrderStatusAdmin(orderId: String, status: OrderStatus, trackingCode: String) {
        viewModelScope.launch {
            val result = repository.updateOrderStatusAdmin(orderId, status, trackingCode)
            _statusBannerMessage.value = if (result.isSuccess) {
                "Estado atualizado para ${status.label}."
            } else {
                "Erro ao atualizar encomenda."
            }
        }
    }

    fun updateTicketAdmin(ticketId: String, status: TicketStatus, response: String) {
        viewModelScope.launch {
            val result = repository.updateTicketAdmin(ticketId, status, response)
            _statusBannerMessage.value = if (result.isSuccess) {
                "Resposta enviada ao cliente."
            } else {
                "Erro ao responder ao pedido."
            }
        }
    }

    fun toggleUserStatusAdmin(targetUid: String, currentStatus: String) {
        val nextStatus = if (currentStatus == "ACTIVE") "SUSPENDED" else "ACTIVE"
        viewModelScope.launch {
            val result = repository.updateUserAccountStatusAdmin(targetUid, nextStatus)
            _statusBannerMessage.value = if (result.isSuccess) {
                "Estado da conta alterado para $nextStatus."
            } else {
                "Erro ao alterar estado do cliente."
            }
        }
    }

    fun savePlatformConfigAdmin(
        exchangeRateKzPerUsd: Double,
        serviceFeePercent: Double,
        baseShippingUsd: Double,
        internationalShoppingEnabled: Boolean,
        paymentsSimulationOnly: Boolean,
        expansionCountries: String,
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.updatePlatformConfigAdmin(
                exchangeRateKzPerUsd = exchangeRateKzPerUsd,
                serviceFeePercent = serviceFeePercent,
                baseShippingUsd = baseShippingUsd,
                internationalShoppingEnabled = internationalShoppingEnabled,
                paymentsSimulationOnly = paymentsSimulationOnly,
                expansionCountries = expansionCountries,
            )
            _isActionBusy.value = false
            _statusBannerMessage.value = if (result.isSuccess) {
                "Parâmetros operacionais guardados."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Erro ao atualizar parâmetros."
            }
        }
    }
}
