package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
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
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class EasyPayRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "nerynelson13s@gmail.com"
        private const val CONFIG_DOC_ID = "operations"
    }

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Sessão Google obrigatória para aceder à base de dados.")
        }
        return uid
    }

    private fun <T> Flow<T>.handleStreamErrors(
        uid: String,
        operationType: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (uid.isBlank()) return false
        if (emailVerified && email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    // --- USER PROFILE ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID inconsistente." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun ensureOrCreateProfile(
        userId: String,
        defaultName: String,
        defaultEmail: String,
        pending: PendingRegistrationData?,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID inconsistente." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = (pending?.fullName?.takeIf { it.isNotBlank() }
                    ?: defaultName.takeIf { it.isNotBlank() }
                    ?: "Cliente EasyPay One").take(100)
                val safeEmail = (pending?.email?.takeIf { it.isNotBlank() }
                    ?: defaultEmail.takeIf { it.isNotBlank() }
                    ?: "cliente@easypayone.ao").take(120)
                val safePhone = (pending?.phone?.takeIf { it.isNotBlank() } ?: "+244 923 000 000").take(30)
                val safeProvince = (pending?.province?.takeIf { it.isNotBlank() } ?: "Luanda").take(60)
                val safeAddress = (pending?.address?.takeIf { it.isNotBlank() } ?: "Luanda, Angola").take(250)

                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to safeName,
                    "email" to safeEmail,
                    "phone" to safePhone,
                    "province" to safeProvince,
                    "defaultAddress" to safeAddress,
                    "demoBalanceKz" to 450000.0,
                    "accountStatus" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else if (pending != null && pending.fullName.isNotBlank()) {
                val safeName = pending.fullName.trim().take(100)
                val safeEmail = pending.email.trim().ifBlank { defaultEmail }.take(120)
                val safePhone = pending.phone.trim().take(30)
                val safeProvince = pending.province.trim().ifBlank { "Luanda" }.take(60)
                val safeAddress = pending.address.trim().take(250)
                docRef.update(
                    mapOf(
                        "fullName" to safeName,
                        "email" to safeEmail,
                        "phone" to safePhone,
                        "province" to safeProvince,
                        "defaultAddress" to safeAddress,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        fullName: String,
        phone: String,
        province: String,
        defaultAddress: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanName = fullName.trim()
            require(cleanName.length in 2..100) { "O nome deve ter entre 2 e 100 caracteres." }
            require(phone.trim().length <= 30) { "Telefone inválido." }
            require(province.trim().length <= 60) { "Província inválida." }
            require(defaultAddress.trim().length <= 250) { "Morada demasiado longa." }

            db.collection("users").document(uid).update(
                mapOf(
                    "fullName" to cleanName,
                    "phone" to phone.trim(),
                    "province" to province.trim(),
                    "defaultAddress" to defaultAddress.trim(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addDemoBalance(userId: String, newBalanceKz: Double): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val clamped = newBalanceKz.coerceIn(0.0, 50_000_000.0)
            db.collection("users").document(uid).update(
                mapOf(
                    "demoBalanceKz" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- DELIVERY ADDRESSES ---

    fun observeAddresses(userId: String): Flow<List<DeliveryAddress>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/addresses"
        emitAll(
            db.collection("users").document(uid).collection("addresses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DeliveryAddress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.primaryAddress }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addAddress(
        userId: String,
        label: String,
        recipientName: String,
        phone: String,
        province: String,
        municipality: String,
        streetDetails: String,
        primaryAddress: Boolean,
    ): Result<Unit> {
        val path = "users/$userId/addresses"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanLabel = label.trim()
            val cleanRecipient = recipientName.trim()
            val cleanPhone = phone.trim()
            val cleanProv = province.trim()
            val cleanMuni = municipality.trim()
            val cleanStreet = streetDetails.trim()
            require(cleanLabel.length in 1..50) { "Indique uma etiqueta (ex.: Casa)." }
            require(cleanRecipient.length in 2..100) { "Indique o nome do destinatário." }
            require(cleanPhone.length in 5..30) { "Indique um telefone válido." }
            require(cleanProv.length in 2..60) { "Selecione uma província." }
            require(cleanMuni.length in 2..80) { "Indique o município." }
            require(cleanStreet.length in 3..200) { "Indique os detalhes da rua." }

            val docRef = db.collection("users").document(uid).collection("addresses").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "label" to cleanLabel,
                    "recipientName" to cleanRecipient,
                    "phone" to cleanPhone,
                    "province" to cleanProv,
                    "municipality" to cleanMuni,
                    "streetDetails" to cleanStreet,
                    "primaryAddress" to primaryAddress,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(userId: String, addressId: String): Result<Unit> {
        val path = "users/$userId/addresses/$addressId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(addressId.isNotBlank())
            db.collection("users").document(uid).collection("addresses").document(addressId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- PRODUCTS ---

    fun observeActiveProducts(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        val path = "products"
        emitAll(
            db.collection("products")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAllProductsForAdmin(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        val path = "products"
        emitAll(
            db.collection("products")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveProductAdmin(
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
    ): Result<Unit> {
        val path = if (productId.isNullOrBlank()) "products" else "products/$productId"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanStore = storeName.trim()
            val cleanCountry = originCountry.trim()
            require(cleanTitle.length in 2..120) { "Título deve ter entre 2 e 120 caracteres." }
            require(cleanDesc.length in 5..600) { "Descrição deve ter entre 5 e 600 caracteres." }
            require(cleanStore.length in 2..60) { "Loja deve ter entre 2 e 60 caracteres." }
            require(cleanCountry.length in 2..60) { "País de origem inválido." }
            require(priceUsd > 0.0 && priceUsd <= 50000.0) { "Preço USD inválido." }
            require(estimatedShippingUsd in 0.0..5000.0) { "Custo de envio inválido." }

            val col = db.collection("products")
            if (productId.isNullOrBlank()) {
                col.document().set(
                    mapOf(
                        "title" to cleanTitle,
                        "description" to cleanDesc,
                        "category" to category,
                        "storeName" to cleanStore,
                        "originCountry" to cleanCountry,
                        "priceUsd" to priceUsd,
                        "estimatedShippingUsd" to estimatedShippingUsd,
                        "imageKey" to imageKey,
                        "featured" to featured,
                        "active" to active,
                        "stockStatus" to stockStatus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                col.document(productId).update(
                    mapOf(
                        "title" to cleanTitle,
                        "description" to cleanDesc,
                        "category" to category,
                        "storeName" to cleanStore,
                        "originCountry" to cleanCountry,
                        "priceUsd" to priceUsd,
                        "estimatedShippingUsd" to estimatedShippingUsd,
                        "imageKey" to imageKey,
                        "featured" to featured,
                        "active" to active,
                        "stockStatus" to stockStatus,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDemoCatalogForAdmin(): Result<Unit> {
        val path = "products"
        return try {
            requireUserId()
            val batch = db.batch()
            DemoCatalogSeed.initialProducts.forEach { product ->
                val ref = db.collection("products").document(product.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to product.title,
                        "description" to product.description,
                        "category" to product.category,
                        "storeName" to product.storeName,
                        "originCountry" to product.originCountry,
                        "priceUsd" to product.priceUsd,
                        "estimatedShippingUsd" to product.estimatedShippingUsd,
                        "imageKey" to product.imageKey,
                        "featured" to product.featured,
                        "active" to product.active,
                        "stockStatus" to product.stockStatus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProductAdmin(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            require(productId.isNotBlank())
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ORDERS ---

    fun observeUserOrders(userId: String): Flow<List<Order>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAllOrdersForAdmin(): Flow<List<Order>> = flow {
        val uid = requireUserId()
        val path = "orders"
        emitAll(
            db.collection("orders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createSimulatedOrder(
        userId: String,
        customerName: String,
        customerPhone: String,
        productSummary: String,
        itemCount: Int,
        subtotalUsd: Double,
        serviceFeeUsd: Double,
        deliveryCostUsd: Double,
        totalUsd: Double,
        exchangeRateKz: Double,
        totalKz: Double,
        paymentMethod: PaymentMethodType,
        deliveryAddress: String,
    ): Result<String> {
        val path = "orders"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeSummary = productSummary.trim().take(200)
            val safeAddress = deliveryAddress.trim().take(250)
            require(safeSummary.length >= 2) { "Resumo da encomenda inválido." }
            require(safeAddress.length >= 5) { "Indique uma morada de entrega válida (mín. 5 caracteres)." }
            require(itemCount in 1..50) { "Quantidade inválida." }
            require(subtotalUsd > 0.0 && totalUsd > 0.0 && totalKz > 0.0) { "Totais inválidos." }

            val shortCode = UUID.randomUUID().toString().substring(0, 4).uppercase()
            val orderNumber = "EP1-2026-$shortCode"
            val trackingCode = "EP1-TRK-$shortCode"
            val docRef = db.collection("orders").document()

            docRef.set(
                mapOf(
                    "userId" to uid,
                    "customerName" to customerName.trim().ifBlank { "Cliente EasyPay One" }.take(100),
                    "customerPhone" to customerPhone.trim().take(30),
                    "orderNumber" to orderNumber,
                    "productSummary" to safeSummary,
                    "itemCount" to itemCount,
                    "subtotalUsd" to subtotalUsd,
                    "serviceFeeUsd" to serviceFeeUsd,
                    "deliveryCostUsd" to deliveryCostUsd,
                    "totalUsd" to totalUsd,
                    "exchangeRateKz" to exchangeRateKz,
                    "totalKz" to totalKz,
                    "paymentMethod" to paymentMethod.code,
                    "paymentModeLabel" to "Simulação de Protótipo (Sem valor real)",
                    "deliveryAddress" to safeAddress,
                    "status" to OrderStatus.COMPRA_SOLICITADA.code,
                    "simulatedPaymentStatus" to "SIMULADO_REGISTADO",
                    "trackingCode" to trackingCode,
                    "demoRecord" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(orderNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatusAdmin(
        orderId: String,
        newStatus: OrderStatus,
        trackingCode: String,
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank())
            val paymentStatus = if (newStatus == OrderStatus.COMPRA_SOLICITADA) {
                "SIMULADO_REGISTADO"
            } else {
                "SIMULADO_CONFIRMADO_DEMO"
            }
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to newStatus.code,
                    "simulatedPaymentStatus" to paymentStatus,
                    "trackingCode" to trackingCode.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- SUPPORT TICKETS (ONE PROTECTION) ---

    fun observeUserTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "support_tickets"
        emitAll(
            db.collection("support_tickets")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAllTicketsForAdmin(): Flow<List<SupportTicket>> = flow {
        val uid = requireUserId()
        val path = "support_tickets"
        emitAll(
            db.collection("support_tickets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createSupportTicket(
        userId: String,
        customerName: String,
        customerEmail: String,
        orderNumber: String,
        category: String,
        subject: String,
        description: String,
    ): Result<Unit> {
        val path = "support_tickets"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanSubject = subject.trim()
            val cleanDesc = description.trim()
            require(cleanSubject.length in 3..120) { "O assunto deve ter entre 3 e 120 caracteres." }
            require(cleanDesc.length in 10..1000) { "A descrição deve ter entre 10 e 1000 caracteres." }

            db.collection("support_tickets").document().set(
                mapOf(
                    "userId" to uid,
                    "customerName" to customerName.trim().ifBlank { "Cliente EasyPay One" }.take(100),
                    "customerEmail" to customerEmail.trim().ifBlank { "cliente@easypayone.ao" }.take(120),
                    "orderNumber" to orderNumber.trim().take(30),
                    "category" to category,
                    "subject" to cleanSubject,
                    "description" to cleanDesc,
                    "status" to TicketStatus.ABERTO.code,
                    "adminResponse" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTicketAdmin(
        ticketId: String,
        status: TicketStatus,
        adminResponse: String,
    ): Result<Unit> {
        val path = "support_tickets/$ticketId"
        return try {
            requireUserId()
            require(ticketId.isNotBlank())
            db.collection("support_tickets").document(ticketId).update(
                mapOf(
                    "status" to status.code,
                    "adminResponse" to adminResponse.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN CLIENTS & PLATFORM CONFIG ---

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun updateUserAccountStatusAdmin(targetUid: String, newStatus: String): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            require(newStatus == "ACTIVE" || newStatus == "SUSPENDED")
            db.collection("users").document(targetUid).update(
                mapOf(
                    "accountStatus" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observePlatformConfig(): Flow<PlatformConfig> = flow {
        val uid = requireUserId()
        val path = "platform_config/$CONFIG_DOC_ID"
        emitAll(
            db.collection("platform_config").document(CONFIG_DOC_ID)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) PlatformConfig()
                    else snap.toObject(PlatformConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: PlatformConfig()
                }
                .handleStreamErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun updatePlatformConfigAdmin(
        exchangeRateKzPerUsd: Double,
        serviceFeePercent: Double,
        baseShippingUsd: Double,
        internationalShoppingEnabled: Boolean,
        paymentsSimulationOnly: Boolean,
        expansionCountries: String,
    ): Result<Unit> {
        val path = "platform_config/$CONFIG_DOC_ID"
        return try {
            requireUserId()
            require(exchangeRateKzPerUsd in 100.0..5000.0) { "Taxa de câmbio fora dos limites." }
            require(serviceFeePercent in 0.0..50.0) { "Comissão deve estar entre 0% e 50%." }
            require(baseShippingUsd in 0.0..500.0) { "Custo base de envio inválido." }
            val cleanCountries = expansionCountries.trim()
            require(cleanCountries.length in 2..200) { "Lista de países inválida." }

            db.collection("platform_config").document(CONFIG_DOC_ID).set(
                mapOf(
                    "exchangeRateKzPerUsd" to exchangeRateKzPerUsd,
                    "serviceFeePercent" to serviceFeePercent,
                    "baseShippingUsd" to baseShippingUsd,
                    "internationalShoppingEnabled" to internationalShoppingEnabled,
                    "paymentsSimulationOnly" to paymentsSimulationOnly,
                    "expansionCountries" to cleanCountries,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
