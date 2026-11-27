# Architecture Technique — `cgt-mobile-app`

## 1. Stack Kotlin Multiplatform (KMP)

- **Modules Gradle :**
  - `:androidApp` : point d'entrée Android (`MainActivity`), `BuildConfig` injecté depuis `local.properties`, `FileProvider` pour capture photo, sélecteur de fichiers et photo locale de carte.
  - `:shared` : code partagé `commonMain` (Compose Multiplatform Material 3, ViewModel, Repositories, Ktor Client, sérialisation JSON, cache local), spécialisations `androidMain` (`OkHttp`, `WorkManager`, `NotificationCompat`, `Intent` GPS/Agenda/Share) et `iosMain` (`Darwin`, `Skia`).
- **Règle réseau stricte :** Ktor Client uniquement (`ktor-client-core`, `ktor-client-okhttp`, `ktor-client-darwin`), aucun Ktor Server.

---

## 2. Séparation stricte Local RGPD vs Réseau Offline-First

### Données 100 % locales (`LocalMemberStorage.kt`)
Conformément à l'article 9 du RGPD, les données syndicales personnelles ne transitent jamais sur le réseau :
- Identité du/de la syndiqué·e, numéro NI, fédération, établissement.
- Photo de carte stockée dans `filesDir/member_card_photo.jpg` (redimensionnée localement, jamais envoyée).
- Grille annuelle des **13 timbres** (12 mois + 13e timbre FNI), calculateur fiscal 66 % et rappels mensuels via `StampReminderWorker` (`WorkManager`).
- État de déverrouillage local de l'Espace Militant et préférences de notifications.

### Cache hors-ligne & Résilience (`LocalCacheStore.kt`)
- Les articles (`wp/v2`) et l'agenda (`cgt-calendar/v1`) sont mis en cache localement via `multiplatform-settings`.
- Au démarrage, l'UI s'hydrate immédiatement depuis le cache puis synchronise en arrière-plan.
- En cas de perte réseau, l'application bascule sur le cache ou les contenus embarqués (`OfflineLivretData.kt`) sans jamais planter.

---

## 3. Organisation des packages (`shared/src/commonMain/...`)

- `theme/` : tokens alignés sur `cgt-wp-theme` (`#D20012`, `#A8000E`, `#FFFFFF`, `#F1F3F5`, `#1C1E21`, `#CBD5E1`, `CgtRadius`).
- `model/` : modèles UI et entités locales (`CgtModels.kt`).
- `network/` : `ApiConfig.kt`, `HttpClientFactory.kt`, `WpModels.kt`, `CalendarModels.kt`, `FormsModels.kt`, `HtmlTextUtils.kt`, `RemoteImageLoader.kt`.
- `data/` : `LocalCacheStore.kt`, `LocalMemberStorage.kt`, `NewsRepository.kt`, `CalendarRepository.kt`, `FormsRepository.kt`, `PushRepository.kt`, `OfflineLivretData.kt`.
- `viewmodel/` : `MainViewModel.kt` + `MainUiState`.
- `ui/` : `FormsSheets.kt`, `OutilsSheets.kt` et écrans principaux dans `App.kt`.
