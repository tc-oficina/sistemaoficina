package com.grupo54.autorepairshopsystem.domain.model

/**
 * Value Object de placa veicular brasileira nos padrões antigo (LLLNNNN) e Mercosul (LLLNLNN),
 * armazenada normalizada em maiúsculas e sem hífen.
 */
class LicensePlate private constructor(val value: String) {

    override fun equals(other: Any?): Boolean = other is LicensePlate && other.value == value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value

    companion object {
        private val ALLOWED_CHARS = Regex("^[A-Za-z0-9-]+$")
        private val OLD_PATTERN = Regex("^[A-Z]{3}-?[0-9]{4}$")
        private val MERCOSUL_PATTERN = Regex("^[A-Z]{3}-?[0-9][A-Z][0-9]{2}$")

        fun normalize(raw: String): String =
            raw.trim().uppercase().replace("-", "")

        fun of(raw: String?): LicensePlate {
            require(!raw.isNullOrBlank()) { "Placa é obrigatória" }
            val upper = raw.trim().uppercase()
            require(ALLOWED_CHARS.matches(upper)) { "Placa contém caracteres inválidos" }
            require(OLD_PATTERN.matches(upper) || MERCOSUL_PATTERN.matches(upper)) {
                "Placa inválida. Utilize o padrão brasileiro antigo (ABC1234) ou Mercosul (ABC1D23)"
            }
            return LicensePlate(upper.replace("-", ""))
        }
    }
}
