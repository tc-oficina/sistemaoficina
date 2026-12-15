package com.grupo54.autorepairshopsystem.domain.model

/** Value Object de CPF (somente dígitos) ou CNPJ (numérico ou alfanumérico, padrão RFB 2026), normalizado sem máscara. */
class Document private constructor(val number: String, val type: DocumentType) {

    override fun equals(other: Any?): Boolean = other is Document && other.number == number

    override fun hashCode(): Int = number.hashCode()

    override fun toString(): String = number

    companion object {
        private val CPF_WEIGHTS = IntArray(10) { 11 - it }
        private val CNPJ_WEIGHTS = intArrayOf(6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
        private val CPF_ALLOWED_CHARS = Regex("^[0-9.\\-]+$")
        private val CNPJ_ALLOWED_CHARS = Regex("^[0-9A-Za-z.\\-/]+$")
        private val CNPJ_NORMALIZED = Regex("^[0-9A-Z]{12}[0-9]{2}$")

        fun normalize(raw: String): String =
            raw.trim().uppercase().filterNot { it == '.' || it == '-' || it == '/' }

        fun of(raw: String?): Document {
            require(!raw.isNullOrBlank()) { "Documento é obrigatório" }
            val trimmed = raw.trim()
            val normalized = normalize(trimmed)
            return when (normalized.length) {
                11 -> {
                    require(CPF_ALLOWED_CHARS.matches(trimmed) && isValidCpf(normalized)) { "CPF inválido" }
                    Document(normalized, DocumentType.CPF)
                }
                14 -> {
                    require(
                        CNPJ_ALLOWED_CHARS.matches(trimmed) &&
                            CNPJ_NORMALIZED.matches(normalized) &&
                            isValidCnpj(normalized),
                    ) { "CNPJ inválido" }
                    Document(normalized, DocumentType.CNPJ)
                }
                else -> throw IllegalArgumentException("Documento deve conter 11 (CPF) ou 14 (CNPJ) caracteres")
            }
        }

        private fun isValidCpf(d: String): Boolean {
            if (d.all { it == d[0] }) return false
            val first = checkDigit(d.substring(0, 9), CPF_WEIGHTS.drop(1).toIntArray())
            val second = checkDigit(d.substring(0, 9) + first, CPF_WEIGHTS)
            return d[9].digitToInt() == first && d[10].digitToInt() == second
        }

        private fun isValidCnpj(d: String): Boolean {
            if (d.all { it == d[0] }) return false
            val first = checkDigit(d.substring(0, 12), CNPJ_WEIGHTS.drop(1).toIntArray())
            val second = checkDigit(d.substring(0, 12) + first, CNPJ_WEIGHTS)
            return d[12].digitToInt() == first && d[13].digitToInt() == second
        }

        private fun checkDigit(base: String, weights: IntArray): Int {
            val sum = base.indices.sumOf { (base[it].code - '0'.code) * weights[it] }
            val mod = sum % 11
            return if (mod < 2) 0 else 11 - mod
        }
    }
}
