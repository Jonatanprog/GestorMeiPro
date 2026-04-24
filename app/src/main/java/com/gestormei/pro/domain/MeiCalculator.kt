package com.gestormei.pro.domain

object MeiCalculator {

    private const val LIMITE_ANUAL = 81000.0

    fun calcularDas(tipo: String): Double {
        return when (tipo) {
            "comercio" -> 71.60
            "servico" -> 75.60
            "comercio_servico" -> 76.60
            else -> 71.60
        }
    }

    fun calcularPercentualLimite(faturamentoAnual: Double): Double {
        return (faturamentoAnual / LIMITE_ANUAL) * 100
    }

    fun verificarAlerta(percentual: Double): String {
        return when {
            percentual >= 100 -> "⚠️ Limite anual ultrapassado!"
            percentual >= 80 -> "⚠️ Atenção! Você já usou mais de 80% do limite anual."
            else -> "✅ Dentro do limite anual."
        }
    }

    fun getLimiteAnual(): Double {
        return LIMITE_ANUAL
    }
}