package com.gestormei.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.*

@Composable
fun SummaryCard(
    title: String,
    value: Double,
    backgroundColor: Color
) {

    val formatter = NumberFormat
        .getCurrencyInstance(Locale("pt", "BR"))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .background(backgroundColor.copy(alpha = 0.1f))
                .padding(16.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = backgroundColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formatter.format(value),
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}