package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

enum class ProductCategory(val label: String) {
    ELETRONICOS("Eletrónicos"),
    MODA("Moda"),
    CALCADO("Calçado"),
    DESPORTO("Desporto"),
    CASA("Casa"),
    ACESSORIOS("Acessórios");

    companion object {
        fun fromLabel(raw: String): ProductCategory =
            entries.firstOrNull { it.label == raw || it.name == raw } ?: ELETRONICOS
    }
}

enum class OrderStatus(val code: String, val label: String, val stepIndex: Int) {
    COMPRA_SOLICITADA("COMPRA_SOLICITADA", "Compra solicitada", 0),
    PAGAMENTO_CONFIRMADO("PAGAMENTO_CONFIRMADO", "Pagamento confirmado", 1),
    ENCOMENDA_ENVIADA("ENCOMENDA_ENVIADA", "Encomenda enviada", 2),
    EM_TRANSITO("EM_TRANSITO", "Em trânsito", 3),
    CHEGADA_ANGOLA("CHEGADA_ANGOLA", "Chegada a Angola", 4),
    ENTREGUE("ENTREGUE", "Entregue", 5);

    companion object {
        fun fromCode(raw: String): OrderStatus =
            entries.firstOrNull { it.code == raw || it.name == raw } ?: COMPRA_SOLICITADA
    }
}

enum class PaymentMethodType(val code: String, val label: String, val subtitle: String) {
    SIMULATED_MULTICAIXA(
        "SIMULATED_MULTICAIXA",
        "Multicaixa Express (Simulado)",
        "Referência demonstrativa — futura integração EMIS"
    ),
    SIMULATED_TRANSFER(
        "SIMULATED_TRANSFER",
        "Transferência Bancária Nacional (Simulada)",
        "Comprovativo simulado — sem movimentação real"
    ),
    SIMULATED_DEMO_WALLET(
        "SIMULATED_DEMO_WALLET",
        "Saldo Demonstrativo EasyPay One",
        "Débito fictício apenas para apresentação"
    ),
    PENDING_PARTNER_GATEWAY(
        "PENDING_PARTNER_GATEWAY",
        "Gateway Financeiro Parceiro (Em preparação)",
        "Arquitetura pronta para parceiro licenciado em Angola"
    );

    companion object {
        fun fromCode(raw: String): PaymentMethodType =
            entries.firstOrNull { it.code == raw } ?: SIMULATED_MULTICAIXA
    }
}

enum class TicketStatus(val code: String, val label: String) {
    ABERTO("ABERTO", "Aberto"),
    EM_ANALISE("EM_ANALISE", "Em análise"),
    RESOLVIDO("RESOLVIDO", "Resolvido");

    companion object {
        fun fromCode(raw: String): TicketStatus =
            entries.firstOrNull { it.code == raw } ?: ABERTO
    }
}

enum class TicketCategory(val label: String) {
    ATRASO("Atraso na Entrega"),
    DANIFICADO("Produto Danificado"),
    PAGAMENTO("Dúvida de Pagamento"),
    REEMBOLSO("Reembolso / Garantia"),
    OUTRO("Outro");

    companion object {
        fun fromLabel(raw: String): TicketCategory =
            entries.firstOrNull { it.label == raw } ?: OUTRO
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val province: String = "Luanda",
    val defaultAddress: String = "",
    val demoBalanceKz: Double = 450000.0,
    val accountStatus: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DeliveryAddress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Casa",
    val recipientName: String = "",
    val phone: String = "",
    val province: String = "Luanda",
    val municipality: String = "",
    val streetDetails: String = "",
    val primaryAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = ProductCategory.ELETRONICOS.label,
    val storeName: String = "",
    val originCountry: String = "",
    val priceUsd: Double = 0.0,
    val estimatedShippingUsd: Double = 18.0,
    val imageKey: String = "electronics",
    val featured: Boolean = false,
    val active: Boolean = true,
    val stockStatus: String = "Disponível",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val orderNumber: String = "",
    val productSummary: String = "",
    val itemCount: Long = 1L,
    val subtotalUsd: Double = 0.0,
    val serviceFeeUsd: Double = 0.0,
    val deliveryCostUsd: Double = 0.0,
    val totalUsd: Double = 0.0,
    val exchangeRateKz: Double = 925.0,
    val totalKz: Double = 0.0,
    val paymentMethod: String = PaymentMethodType.SIMULATED_MULTICAIXA.code,
    val paymentModeLabel: String = "Simulação de Protótipo (Sem valor real)",
    val deliveryAddress: String = "",
    val status: String = OrderStatus.COMPRA_SOLICITADA.code,
    val simulatedPaymentStatus: String = "SIMULADO_REGISTADO",
    val trackingCode: String = "",
    val demoRecord: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val orderNumber: String = "",
    val category: String = TicketCategory.ATRASO.label,
    val subject: String = "",
    val description: String = "",
    val status: String = TicketStatus.ABERTO.code,
    val adminResponse: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlatformConfig(
    @DocumentId val id: String = "",
    val exchangeRateKzPerUsd: Double = 925.0,
    val serviceFeePercent: Double = 8.0,
    val baseShippingUsd: Double = 18.0,
    val internationalShoppingEnabled: Boolean = true,
    val paymentsSimulationOnly: Boolean = true,
    val expansionCountries: String = "Angola (Ativo) • Namíbia, Moçambique, Cabo Verde (Expansão)",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class CartItem(
    val product: Product,
    val quantity: Int = 1,
)

data class PendingRegistrationData(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val province: String = "Luanda",
    val address: String = "",
)

object CurrencyFormatter {
    private val ptLocale = Locale.Builder().setLanguage("pt").setRegion("AO").build()

    fun formatKz(amountKz: Double): String {
        val formatter = NumberFormat.getNumberInstance(ptLocale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return "${formatter.format(amountKz)} Kz"
    }

    fun formatUsd(amountUsd: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 2
        }
        return "$${formatter.format(amountUsd)} USD"
    }
}

object DemoCatalogSeed {
    val angolaProvinces = listOf(
        "Luanda",
        "Benguela",
        "Huíla",
        "Huambo",
        "Cabinda",
        "Cuanza Sul",
        "Malanje",
        "Namibe",
        "Uíge",
        "Zaire"
    )

    val initialProducts: List<Product> = listOf(
        Product(
            id = "demo_elec_1",
            title = "Auscultadores Sony WH-1000XM5",
            description = "Cancelamento de ruído líder de mercado, 30 horas de bateria e áudio de alta resolução. Envio direto de loja oficial nos EUA com proteção EasyPay One.",
            category = ProductCategory.ELETRONICOS.label,
            storeName = "Amazon US",
            originCountry = "Estados Unidos",
            priceUsd = 329.0,
            estimatedShippingUsd = 24.0,
            imageKey = "electronics",
            featured = true,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_elec_2",
            title = "Apple Watch Series 10 GPS 42mm",
            description = "Ecrã Retina sempre ligado, monitorização avançada de saúde, resistência à água e carregamento rápido.",
            category = ProductCategory.ELETRONICOS.label,
            storeName = "Apple Store",
            originCountry = "Estados Unidos",
            priceUsd = 399.0,
            estimatedShippingUsd = 22.0,
            imageKey = "electronics",
            featured = true,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_calc_1",
            title = "Ténis Nike Pegasus 41 Running",
            description = "Amortecimento ReactX duplo com unidades Air Zoom para corrida urbana e conforto diário. Numeração internacional 38 a 45.",
            category = ProductCategory.CALCADO.label,
            storeName = "Nike Global",
            originCountry = "Portugal",
            priceUsd = 140.0,
            estimatedShippingUsd = 19.0,
            imageKey = "fashion",
            featured = true,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_moda_1",
            title = "Mala Tiracolo Minimalista em Pele",
            description = "Design europeu contemporâneo com acabamento em pele genuína, fecho metálico dourado e alça ajustável.",
            category = ProductCategory.MODA.label,
            storeName = "Zara Europe",
            originCountry = "Espanha",
            priceUsd = 89.0,
            estimatedShippingUsd = 16.0,
            imageKey = "fashion",
            featured = true,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_moda_2",
            title = "Casaco Técnico Impermeável Urbano",
            description = "Tecido respirável resistente ao vento e chuva, corte moderno e bolsos selados.",
            category = ProductCategory.MODA.label,
            storeName = "Massimo Dutti",
            originCountry = "Portugal",
            priceUsd = 165.0,
            estimatedShippingUsd = 18.0,
            imageKey = "fashion",
            featured = false,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_calc_2",
            title = "Botins Casuais Clássicos em Couro",
            description = "Conforto anatómico com sola antiderrapante e acabamento artesanal europeu.",
            category = ProductCategory.CALCADO.label,
            storeName = "Zalando EU",
            originCountry = "Alemanha",
            priceUsd = 128.0,
            estimatedShippingUsd = 20.0,
            imageKey = "fashion",
            featured = false,
            active = true,
            stockStatus = "Sob Encomenda"
        ),
        Product(
            id = "demo_desp_1",
            title = "Kit Fitness Garmin + Garrafa Térmica",
            description = "Monitor de atividade desportiva com GPS integrado e garrafa térmica em aço inoxidável de 750ml.",
            category = ProductCategory.DESPORTO.label,
            storeName = "Decathlon EU",
            originCountry = "França",
            priceUsd = 185.0,
            estimatedShippingUsd = 18.0,
            imageKey = "fashion",
            featured = true,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_desp_2",
            title = "Mochila Desportiva 35L Impermeável",
            description = "Compartimento ventilado para calçado, proteção para portátil e tecido de alta durabilidade.",
            category = ProductCategory.DESPORTO.label,
            storeName = "Under Armour",
            originCountry = "Reino Unido",
            priceUsd = 74.0,
            estimatedShippingUsd = 15.0,
            imageKey = "fashion",
            featured = false,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_casa_1",
            title = "Máquina de Café Espresso Inox Barista",
            description = "Pressão profissional de 15 bares, vaporizador de leite em aço inoxidável e aquecimento rápido (220V compatível com Angola).",
            category = ProductCategory.CASA.label,
            storeName = "Fnac Europa",
            originCountry = "Portugal",
            priceUsd = 249.0,
            estimatedShippingUsd = 32.0,
            imageKey = "home",
            featured = true,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_casa_2",
            title = "Candeeiro LED de Secretária Arquitetural",
            description = "Braço articulado em alumínio escovado com controlo tátil de temperatura de cor e porta USB-C.",
            category = ProductCategory.CASA.label,
            storeName = "IKEA Europe",
            originCountry = "Portugal",
            priceUsd = 68.0,
            estimatedShippingUsd = 18.0,
            imageKey = "home",
            featured = false,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_aces_1",
            title = "Óculos de Sol Polarizados UV400",
            description = "Armação leve em acetato italiano com lentes polarizadas antirreflexo e estojo rígido incluído.",
            category = ProductCategory.ACESSORIOS.label,
            storeName = "Sunglass Hut",
            originCountry = "Itália",
            priceUsd = 115.0,
            estimatedShippingUsd = 12.0,
            imageKey = "fashion",
            featured = false,
            active = true,
            stockStatus = "Disponível"
        ),
        Product(
            id = "demo_aces_2",
            title = "Carregador Portátil Anker 20.000mAh PD",
            description = "Carregamento rápido USB-C de 65W para telemóveis e computadores portáteis com visor digital inteligente.",
            category = ProductCategory.ACESSORIOS.label,
            storeName = "Anker Official",
            originCountry = "Estados Unidos",
            priceUsd = 69.0,
            estimatedShippingUsd = 14.0,
            imageKey = "electronics",
            featured = false,
            active = true,
            stockStatus = "Disponível"
        )
    )
}
