# `cgt-mobile-app` — Application Mobile UL CGT Foix Haute-Ariège

Application **Kotlin Multiplatform / Compose Multiplatform** officielle de l'**Union Locale CGT de Foix et de la Haute-Ariège** (`https://cgt-fha.fr/`).

---

## 1. Fonctionnalités des 5 onglets

1. **Actus (`wp/v2`)** : actualités syndicales en direct depuis `cgt-fha.fr`, filtres par catégories WordPress, images à la une (`_embed`), lecture complète, partage de tracts PDF et cache hors-ligne.
2. **Agenda (`cgt-calendar/v1`)** : calendrier des mobilisations, formations et instances avec synchronisation différentielle (`events_generation` + `/events/sync`), filtres par types colorés, boutons **Y aller (GPS)** / **Ajouter à mon agenda**, alertes locales `WorkManager` et préparation Push FCM (`cgt_events`).
3. **Ma carte (100 % Local — RGPD)** : carte de syndiqué·e virtuelle avec photo locale, sélecteur des fédérations CGT, grille interactive des **13 timbres** (12 mois + 13e timbre FNI), calculateur fiscal 66 %, rappels mensuels locaux (`WorkManager`). **Aucune donnée de cet onglet n'est jamais envoyée sur Internet.**
4. **UL FHA (`ul-cgt/v1`)** : Hub Contact (*Me syndiquer* avec simulateur 1 % / 66 % sans IBAN, *Contacter l'UL*, *Demande de permanence juridique* avec pièce jointe photo/PDF `multipart/form-data`), plus les coordonnées pratiques d'Espace Sabart (Tarascon-sur-Ariège) et les horaires de Foix/Tarascon.
5. **Outils (Hors-ligne & Militants)** : check-list d'urgence juridique, annuaire Conseillers du Salarié 09, Livret & Fiches « Mes Droits » consultables 100 % hors-ligne, et Espace Militant (modèles CSE/DS/CFESES et formations).

---

## 2. Configuration locale & Secrets (Hors Git)

Ne jamais commiter `local.properties` ni `google-services.json`.

1. Copiez les clés depuis `local.properties.example` dans `local.properties` :
   ```properties
   sdk.dir=C:\\Users\\VOTRE_UTILISATEUR\\AppData\\Local\\Android\\Sdk
   cgt.baseUrl=https://cgt-fha.fr
   cgt.forms.apiKey=VOTRE_CLE_API_MOBILE_CGT_WP_FORMS
   cgt.calendar.apiKey=
   ```
   *(La clé `cgt.forms.apiKey` se trouve dans **WordPress Admin > Formulaires UL > Réglages > section 5**.)*
2. Optionnel (Push temps réel Firebase) : placez `google-services.json` dans `androidApp/google-services.json` et activez Push dans le back-office `cgt-wp-calendar`.

---

## 3. Commandes utiles

- Build Android Debug :
  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
- Tests partagés :
  ```bash
  ./gradlew :shared:testAndroidHostTest
  ```

---

## 4. Documentation technique & Dépôt

- [Architecture technique (`docs/architecture.md`)](./docs/architecture.md)
- [Intégration API REST & Push (`docs/api-integration.md`)](./docs/api-integration.md)
- [Contrat API JSON (`api-contract.json`)](./api-contract.json)
- Dépôt Gitea officiel : `https://git.cgt-fha.fr/Union_Locale_CGT_Foix_Haute-Ariege/cgt-mobile-app.git`
