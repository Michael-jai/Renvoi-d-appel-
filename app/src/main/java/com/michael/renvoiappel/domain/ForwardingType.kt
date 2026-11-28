package com.michael.renvoiappel.domain

/**
 * Les 4 types de renvoi d'appel GSM, avec leur code de service (MMI).
 */
enum class ForwardingType(val serviceCode: String, val label: String, val description: String) {
    UNCONDITIONAL("21", "Inconditionnel", "Tous les appels sont renvoyés"),
    BUSY("67", "Si occupé", "Quand vous êtes déjà en ligne"),
    NO_REPLY("61", "Sans réponse", "Quand vous ne décrochez pas"),
    NOT_REACHABLE("62", "Injoignable", "Téléphone éteint ou hors réseau"),
}
