package com.michael.renvoiappel.domain

/**
 * Construit les codes MMI GSM standards (3GPP TS 22.030) pour le renvoi d'appel.
 *
 * Activer :      **SC*numéro#   (sans réponse : **61*numéro**délai#)
 * Désactiver :   ##SC#
 * Vérifier :     *#SC#
 */
object MmiCodeBuilder {

    /** Code de service : tous les renvois conditionnels (occupé + sans réponse + injoignable). */
    const val ALL_CONDITIONAL = "004"

    /** Code de service : tous les renvois. */
    const val ALL_FORWARDING = "002"

    val ALLOWED_DELAYS = listOf(5, 10, 15, 20, 25, 30)
    const val DEFAULT_DELAY = 20

    /**
     * Nettoie un numéro saisi : retire espaces, points, tirets et parenthèses.
     * Garde un "+" initial. Retourne null si le numéro n'est pas valide.
     */
    fun normalizeNumber(raw: String): String? {
        val cleaned = raw.trim().replace(Regex("[\\s.\\-()/]"), "")
        val withPlus = if (cleaned.startsWith("00")) "+" + cleaned.drop(2) else cleaned
        return if (Regex("^\\+?[0-9]{3,15}$").matches(withPlus)) withPlus else null
    }

    fun activate(type: ForwardingType, number: String, delaySeconds: Int = DEFAULT_DELAY): String {
        val n = requireNotNull(normalizeNumber(number)) { "Numéro invalide : $number" }
        return if (type == ForwardingType.NO_REPLY) {
            require(delaySeconds in ALLOWED_DELAYS) { "Délai invalide : $delaySeconds" }
            "**${type.serviceCode}*$n**$delaySeconds#"
        } else {
            "**${type.serviceCode}*$n#"
        }
    }

    fun activateAllConditional(number: String): String {
        val n = requireNotNull(normalizeNumber(number)) { "Numéro invalide : $number" }
        return "**$ALL_CONDITIONAL*$n#"
    }

    fun deactivate(type: ForwardingType): String = "##${type.serviceCode}#"

    fun deactivateAll(): String = "##$ALL_FORWARDING#"

    fun query(type: ForwardingType): String = "*#${type.serviceCode}#"
}
