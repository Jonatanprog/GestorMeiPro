package com.gestormei.pro.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Message
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gestormei.pro.navigation.AiRoutes

@Composable
fun AiHubScreen(
    onBack: () -> Unit,
    onOpen: (String) -> Unit
) {
    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF203A43),
            Color(0xFF2C5364)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            AiTopBar(title = "IA Inteligente", onBack = onBack)

            Text(
                text = "Ferramentas inteligentes para acelerar seu trabalho",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(20.dp))

            AiMenuCard(
                title = "Sugestão de preço",
                subtitle = "Análise inteligente baseada no histórico",
                icon = Icons.Filled.AutoAwesome,
                onClick = { onOpen(AiRoutes.PriceSuggestion) }
            )

            Spacer(Modifier.height(12.dp))

            AiMenuCard(
                title = "Cálculo de lucro real",
                subtitle = "Descubra margem e lucro líquido",
                icon = Icons.Filled.Calculate,
                onClick = { onOpen(AiRoutes.ProfitCalculator) }
            )

            Spacer(Modifier.height(12.dp))

            AiMenuCard(
                title = "Descrição automática",
                subtitle = "Gera textos profissionais de serviço",
                icon = Icons.Filled.Description,
                onClick = { onOpen(AiRoutes.ServiceDescription) }
            )

            Spacer(Modifier.height(12.dp))

            AiMenuCard(
                title = "Mensagem para cliente",
                subtitle = "Mensagem pronta para envio",
                icon = Icons.Filled.Message,
                onClick = { onOpen(AiRoutes.ClientMessage) }
            )
        }
    }
}

@Composable
private fun AiTopBar(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = Color.White
            )
            Spacer(Modifier.width(6.dp))
            Text("Voltar", color = Color.White, fontWeight = FontWeight.SemiBold)
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Spacer(Modifier.width(72.dp))
    }
}

@Composable
private fun AiMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF203A43)
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}