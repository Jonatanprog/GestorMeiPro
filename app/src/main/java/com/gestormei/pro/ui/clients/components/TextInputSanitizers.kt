package com.gestormei.pro.ui.components

// ✅ Letras Unicode + marcas (acentos combinados) + números + pontuação comum
private val TEXT_ALLOWED = Regex("[^\\p{L}\\p{M}0-9 \\-.,'@()+:/]")

/**
 * Mantém acentos (João, Açúcar, São José, ç, ã, ê...).
 * Remove apenas caracteres bem estranhos que podem quebrar layout.
 */
fun keepPtBrText(input: String): String {
    return input.replace(TEXT_ALLOWED, "")
}

/**
 * Para valores monetários digitados:
 * permite dígitos e separadores (vírgula e ponto).
 */
fun keepMoneyChars(input: String): String {
    return input.filter { it.isDigit() || it == ',' || it == '.' }
}

/**
 * Para números inteiros (ex: duração em minutos)
 */
fun keepDigits(input: String): String {
    return input.filter { it.isDigit() }
}