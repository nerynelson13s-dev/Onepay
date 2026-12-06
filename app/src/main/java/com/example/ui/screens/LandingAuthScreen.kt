package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.model.DemoCatalogSeed
import com.example.data.model.PendingRegistrationData
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.EasyPayWordmark
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayBlueContainer
import com.example.ui.theme.EasyPayDeepNavy
import com.example.ui.theme.EasyPayWhite

private enum class LandingMode {
    WELCOME,
    ONBOARDING,
    REGISTER,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingAuthScreen(
    onPrepareRegistration: (PendingRegistrationData) -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var mode by remember { mutableStateOf(LandingMode.WELCOME) }
    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    // Registration fields
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+244 ") }
    var province by remember { mutableStateOf("Luanda") }
    var address by remember { mutableStateOf("") }
    var accessPin by remember { mutableStateOf("") }
    var provinceMenuExpanded by remember { mutableStateOf(false) }

    fun triggerGoogleAuth(pending: PendingRegistrationData?) {
        authError = null
        isLoading = true
        if (pending != null) {
            onPrepareRegistration(pending)
        }
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                authError = msg
            },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
                authError = "Início de sessão cancelado. Selecione uma conta Google para continuar."
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EasyPayDeepNavy, EasyPayBlue, Color(0xFFF6F8FC))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EasyPayWordmark(inverted = true)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EasyPayWhite.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "PROTÓTIPO v1",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EasyPayWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (mode == LandingMode.WELCOME || mode == LandingMode.ONBOARDING) {
                // Hero Artwork Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = EasyPayDeepNavy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_global_1796547915371),
                                contentDescription = "Ligação global EasyPay One para Angola",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                EasyPayDeepNavy.copy(alpha = 0.92f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(18.dp)
                            ) {
                                Text(
                                    text = "Angola ligada ao mundo",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = EasyPayWhite
                                )
                                Text(
                                    text = "Compre em lojas internacionais com transparência em Kwanzas (Kz) e entrega acompanhada.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EasyPayWhite.copy(alpha = 0.88f)
                                )
                            }
                        }

                        AnimatedVisibility(visible = mode == LandingMode.ONBOARDING) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(EasyPayWhite)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Como funciona a EasyPay One",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EasyPayDeepNavy
                                )
                                OnboardingStepRow(
                                    icon = Icons.Filled.Public,
                                    title = "1. One Shopping",
                                    desc = "Escolha produtos dos EUA e Europa com conversão estimada para Kz."
                                )
                                OnboardingStepRow(
                                    icon = Icons.Filled.Lock,
                                    title = "2. One Pay (Simulado na v1)",
                                    desc = "Consulte taxas e comissão antes de registar o pedido sem movimentar dinheiro real."
                                )
                                OnboardingStepRow(
                                    icon = Icons.Filled.Shield,
                                    title = "3. One Delivery & Protection",
                                    desc = "Acompanhe cada etapa até Angola com apoio ao consumidor dedicado."
                                )
                            }
                        }
                    }
                }

                // Action Panel
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = EasyPayWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Bem-vindo à plataforma",
                            style = MaterialTheme.typography.titleLarge,
                            color = EasyPayDeepNavy
                        )
                        Text(
                            text = "Aceda com a sua conta para explorar compras internacionais, pagamentos simulados, rastreio e proteção.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (authError != null) {
                            DemoNoticeBanner(text = authError!!, isWarningTone = true)
                        }

                        Button(
                            onClick = {
                                if (mode == LandingMode.WELCOME) {
                                    mode = LandingMode.ONBOARDING
                                } else {
                                    triggerGoogleAuth(null)
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("btn_comecar"),
                            colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = EasyPayWhite,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.RocketLaunch, contentDescription = null)
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    text = if (mode == LandingMode.WELCOME) "Começar" else "Começar agora (Google)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { triggerGoogleAuth(null) },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("btn_iniciar_sessao")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Iniciar sessão")
                            }

                            OutlinedButton(
                                onClick = {
                                    authError = null
                                    mode = LandingMode.REGISTER
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("btn_criar_conta")
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Criar conta")
                            }
                        }

                        DemoNoticeBanner(
                            text = "Autenticação segura via Conta Google (Credential Manager). Dados de demonstração para apresentação."
                        )
                    }
                }
            } else {
                // Registration Mode
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = EasyPayWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { mode = LandingMode.WELCOME },
                                modifier = Modifier.testTag("btn_voltar_inicio")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar"
                                )
                            }
                            Column {
                                Text(
                                    text = "Criar conta EasyPay One",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EasyPayDeepNavy
                                )
                                Text(
                                    text = "Preencha os seus dados para entrega em Angola",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Nome completo *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_reg_name")
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_reg_email")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Número de telefone (+244) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_reg_phone")
                        )

                        ExposedDropdownMenuBox(
                            expanded = provinceMenuExpanded,
                            onExpandedChange = { provinceMenuExpanded = !provinceMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = province,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Província") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = provinceMenuExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = provinceMenuExpanded,
                                onDismissRequest = { provinceMenuExpanded = false }
                            ) {
                                DemoCatalogSeed.angolaProvinces.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text(item) },
                                        onClick = {
                                            province = item
                                            provinceMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Morada de entrega") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_reg_address")
                        )

                        OutlinedTextField(
                            value = accessPin,
                            onValueChange = { accessPin = it },
                            label = { Text("Palavra-passe / Código pessoal (mín. 6 caracteres)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_reg_password")
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EasyPayBlueContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = EasyPayBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Por segurança, a sessão é validada via Conta Google sem armazenar palavras-passe em texto simples.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EasyPayDeepNavy
                                )
                            }
                        }

                        if (authError != null) {
                            DemoNoticeBanner(text = authError!!, isWarningTone = true)
                        }

                        Button(
                            onClick = {
                                when {
                                    fullName.trim().length < 2 ->
                                        authError = "Introduza o seu nome completo."
                                    !email.contains("@") ->
                                        authError = "Introduza um email válido."
                                    phone.trim().length < 7 ->
                                        authError = "Introduza um número de telefone válido."
                                    accessPin.length < 6 ->
                                        authError = "Crie uma palavra-passe com pelo menos 6 caracteres."
                                    else -> {
                                        triggerGoogleAuth(
                                            PendingRegistrationData(
                                                fullName = fullName.trim(),
                                                email = email.trim(),
                                                phone = phone.trim(),
                                                province = province,
                                                address = address.trim().ifBlank { "$province, Angola" }
                                            )
                                        )
                                    }
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("btn_submit_register"),
                            colors = ButtonDefaults.buttonColors(containerColor = EasyPayBlue)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = EasyPayWhite,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Concluir registo com Google", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        TextButton(
                            onClick = { mode = LandingMode.WELCOME },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Já tem conta? Iniciar sessão")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = EasyPayBlueContainer
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EasyPayBlue,
                modifier = Modifier.padding(8.dp).size(20.dp)
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = EasyPayDeepNavy
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
