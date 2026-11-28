# Renvoi d'appel

Application Android pour activer, désactiver et vérifier les renvois d'appel depuis son téléphone.

## Fonctions

- Renvoi inconditionnel, si occupé, sans réponse (délai de 5 à 30 s) et injoignable
- Vérification de l'état auprès de l'opérateur
- Désactivation de tous les renvois en une touche
- Numéros récents
- Renvois programmés : plages horaires par jour (ex. du lundi au vendredi de 18 h à 8 h), activés et désactivés automatiquement

L'app utilise les codes GSM standards (`**21*`, `**67*`, `**61*`, `**62*`, `##002#`…), pris en charge par la plupart des opérateurs.

## Compiler

```
./gradlew assembleDebug
```

Kotlin, Jetpack Compose, Material 3. Android 8.0 (API 26) minimum.
