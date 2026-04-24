package com.gestormei.pro.ui.clients.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.gestormei.pro.domain.model.PaymentStatus

@Composable
fun PaymentStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (text, bg) = when (status) {
        PaymentStatus.PAID -> "Pago" to MaterialTheme.colorScheme.tertiaryContainer
        PaymentStatus.OVERDUE -> "Atrasado" to MaterialTheme.colorScheme.errorContainer
        else -> "Pendente" to MaterialTheme.colorScheme.secondaryContainer
    }

    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    )
}