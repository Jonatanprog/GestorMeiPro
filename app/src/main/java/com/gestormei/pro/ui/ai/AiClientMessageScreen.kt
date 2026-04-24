package com.gestormei.pro.ui.ai

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AiClientMessageScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // =========================
    // [SEÇÃO 01] — Estados (Inputs)
    // =========================
    var clientName by remember { mutableStateOf("") }
    var phoneText by remember { mutableStateOf("") } // DDD + número (somente dígitos)
    var serviceName by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }

    // =========================
    // [SEÇÃO 02] — Estados (Resultado/Controle)
    // =========================
    var result by remember { mutableStateOf<ClientMessages?>(null) }
    var selectedMessageIndex by remember { mutableIntStateOf(0) } // 0 educada, 1 premium, 2 follow
    var error by remember { mutableStateOf<String?>(null) }

    // =========================
    // [SEÇÃO 03] — UI Feedback premium
    // =========================
    val snackbarHostState = remember { SnackbarHostState() }

    // =========================
    // [SEÇÃO 04] — Loading/anti-duplo clique do WhatsApp
    // =========================
    var openingWhatsApp by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // =========================
                // [SEÇÃO 05] — TopBar
                // =========================
                TopBarLite(title = "Mensagem para cliente", onBack = onBack)

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Gere mensagens prontas e abra o WhatsApp com o texto já preenchido.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))

                // =========================
                // [SEÇÃO 06] — Card: Dados de entrada
                // =========================
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Dados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = clientName,
                            onValueChange = { clientName = it; error = null },
                            label = { Text("Nome do cliente") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = !openingWhatsApp
                        )

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = phoneText,
                            onValueChange = { phoneText = it; error = null },
                            label = { Text("WhatsApp (DDD + número) — ex: 11999999999") },
                            supportingText = { Text("Sem +55. Digite só números.") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = !openingWhatsApp
                        )

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = serviceName,
                            onValueChange = { serviceName = it; error = null },
                            label = { Text("Serviço") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = !openingWhatsApp
                        )

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it; error = null },
                            label = { Text("Preço (opcional) (R$)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions.Default,
                            enabled = !openingWhatsApp
                        )

                        if (error != null) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = error!!,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val price = parseNumber(priceText)

                                    if (clientName.trim().isEmpty() || serviceName.trim().isEmpty()) {
                                        error = "Preencha Nome do cliente e Serviço."
                                        result = null
                                        return@Button
                                    }

                                    result = generateClientMessages(
                                        clientName = clientName.trim(),
                                        serviceName = serviceName.trim(),
                                        price = price
                                    )
                                    selectedMessageIndex = 0
                                    error = null
                                },
                                enabled = !openingWhatsApp && clientName.trim().isNotEmpty() && serviceName.trim().isNotEmpty()
                            ) {
                                Icon(imageVector = Icons.Filled.Chat, contentDescription = null)
                                Spacer(Modifier.width(10.dp))
                                Text("Gerar")
                            }

                            TextButton(
                                onClick = {
                                    clientName = ""
                                    phoneText = ""
                                    serviceName = ""
                                    priceText = ""
                                    result = null
                                    error = null
                                    selectedMessageIndex = 0
                                },
                                enabled = !openingWhatsApp
                            ) {
                                Text("Limpar")
                            }
                        }
                    }
                }

                // =========================
                // [SEÇÃO 07] — Card: Resultado (mensagens + ações)
                // =========================
                if (result != null) {
                    Spacer(Modifier.height(14.dp))

                    val messages = listOf(
                        "Cobrança educada" to result!!.politeCharge,
                        "Oferta premium" to result!!.premiumOffer,
                        "Follow-up" to result!!.followUp
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Mensagens", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(10.dp))

                            // =========================
                            // [SEÇÃO 08] — Seletor (Educada/Premium/Follow)
                            // =========================
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                messages.forEachIndexed { idx, _ ->
                                    val selected = idx == selectedMessageIndex
                                    Button(
                                        onClick = { selectedMessageIndex = idx },
                                        modifier = Modifier.weight(1f),
                                        enabled = !openingWhatsApp,
                                        colors = if (selected) {
                                            ButtonDefaults.buttonColors()
                                        } else {
                                            ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    ) {
                                        Text(
                                            text = when (idx) {
                                                0 -> "Educada"
                                                1 -> "Premium"
                                                else -> "Follow"
                                            },
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Divider()
                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = messages[selectedMessageIndex].first,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))

                            // =========================
                            // [SEÇÃO 09] — Texto final gerado
                            // =========================
                            BoxText(messages[selectedMessageIndex].second)

                            Spacer(Modifier.height(12.dp))

                            // =========================
                            // [SEÇÃO 10] — Ações (WhatsApp PRO + Copiar)
                            // =========================
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                // ✅ Botão WhatsApp com loading + texto "Abrindo WhatsApp..."
                                Button(
                                    onClick = {
                                        if (openingWhatsApp) return@Button

                                        val digits = phoneText.filter { it.isDigit() }
                                        if (!isValidBrazilPhone(digits)) {
                                            error = "WhatsApp inválido. Ex: 11999999999"
                                            return@Button
                                        }

                                        openingWhatsApp = true
                                        error = null

                                        scope.launch {
                                            // feedback premium imediato
                                            snackbarHostState.showSnackbar("Abrindo WhatsApp…")

                                            val phoneE164 = "55$digits"
                                            openWhatsAppMessage(
                                                context = context,
                                                phoneE164 = phoneE164,
                                                message = messages[selectedMessageIndex].second
                                            )

                                            // pequeno delay só para UX (evita clique duplo e dá sensação premium)
                                            delay(900)
                                            openingWhatsApp = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !openingWhatsApp,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                                ) {
                                    if (openingWhatsApp) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text("Abrindo WhatsApp...", fontWeight = FontWeight.Bold, maxLines = 1)
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .background(Color.White.copy(alpha = 0.20f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "W",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Text("Enviar no WhatsApp", fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }

                                Button(
                                    onClick = {
                                        copyToClipboard(
                                            context = context,
                                            label = "Mensagem",
                                            text = messages[selectedMessageIndex].second
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Mensagem copiada ✅")
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !openingWhatsApp,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = null)
                                    Spacer(Modifier.width(10.dp))
                                    Text("Copiar", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/* =========================
   [SEÇÃO 11] — Modelos
   ========================= */

private data class ClientMessages(
    val politeCharge: String,
    val premiumOffer: String,
    val followUp: String
)

/* =========================
   [SEÇÃO 12] — Gerador de mensagens
   ========================= */

private fun generateClientMessages(
    clientName: String,
    serviceName: String,
    price: Double?
): ClientMessages {
    val pricePart = price?.let { " no valor de ${formatBRL(it)}" } ?: ""

    val polite = buildString {
        append("Olá, $clientName! 😊\n\n")
        append("Passando para confirmar o $serviceName$pricePart. ")
        append("Se estiver tudo certo, posso te passar as opções de horário/prazo e já deixar agendado.")
    }

    val premium = buildString {
        append("Oi, $clientName! 👋\n\n")
        append("Sobre o $serviceName$pricePart: eu trabalho com um padrão premium (organização, capricho e entrega no prazo). ")
        append("Se você quiser, te envio agora as opções (básico e completo) para você escolher o melhor custo-benefício.")
    }

    val follow = buildString {
        append("Olá, $clientName! Tudo bem?\n\n")
        append("Só passando para saber se você conseguiu ver a proposta do $serviceName$pricePart. ")
        append("Se preferir, posso ajustar para uma opção mais econômica ou uma opção completa. 😊")
    }

    return ClientMessages(
        politeCharge = polite,
        premiumOffer = premium,
        followUp = follow
    )
}

/* =========================
   [SEÇÃO 13] — Validações
   ========================= */

private fun isValidBrazilPhone(digits: String): Boolean {
    if (digits.length !in 10..11) return false
    if (digits.startsWith("0")) return false
    return true
}

/* =========================
   [SEÇÃO 14] — Integração WhatsApp (wa.me)
   ========================= */

private fun openWhatsAppMessage(
    context: Context,
    phoneE164: String, // ex: 5511999999999
    message: String
) {
    val encoded = Uri.encode(message)
    val url = "https://wa.me/$phoneE164?text=$encoded"

    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

/* =========================
   [SEÇÃO 15] — Clipboard
   ========================= */

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    cm.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
}