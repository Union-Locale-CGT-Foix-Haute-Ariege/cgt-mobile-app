# Intégration API REST & Notifications Push — `cgt-fha.fr`

Base URL de production : `https://cgt-fha.fr`  
Contrat détaillé : [`../api-contract.json`](../api-contract.json)

---

## 1. Actualités (`wp/v2`)

- `GET /wp-json/wp/v2/categories?hide_empty=true&per_page=100&_fields=id,name,slug,count`
- `GET /wp-json/wp/v2/posts?_embed=wp:featuredmedia,wp:term&per_page=20&page={n}&_fields=id,date,slug,link,title,excerpt,content,categories,_links,_embedded`
- Pagination via en-têtes `X-WP-Total` et `X-WP-TotalPages`.
- Décodage des entités HTML (`HtmlTextUtils.kt`), extraction de l'image à la une (`_embedded["wp:featuredmedia"]`) et détection des liens `.pdf` de tracts pour le partage natif.

---

## 2. Agenda & Push (`cgt-calendar/v1`)

1. Appel de `GET /wp-json/cgt-calendar/v1/manifest`.
2. Comparaison locale de `events_generation` :
   - Identique : lecture directe depuis `LocalCacheStore`.
   - Différent : synchro initiale (`GET /events?include_past=true&per_page=100&page=1` avec repli automatique sur `GET /events/sync?since=2000-01-01T00:00:00Z`) ou delta sync (`GET /events/sync?since={last_server_utc}`).
3. Notifications :
   - **Alertes actualités (`WorkManager`) :** `NewsPollingWorker` vérifie périodiquement `wp/v2/posts?per_page=1` et notifie sur le canal `cgt_events`.
   - **Rappels timbres (`WorkManager`) :** `StampReminderWorker` fonctionne 100 % en local sur le canal `cgt_local_reminders`.
   - **FCM (`CgtFirebaseMessagingService.kt` + `PushRepository.kt`) :** `com.google.gms.google-services`, `firebase-messaging` et `CgtFirebaseMessagingService` sont branchés sur le canal `cgt_events` et synchronisés automatiquement avec `POST /wp-json/cgt-calendar/v1/push/register` / `POST /push/unregister` pour les topics `["all"]` ou slugs `cgt_event_type`. Il suffit d'avoir `androidApp/google-services.json` (hors Git) et `push_enabled = true` dans WordPress (`cgt-wp-calendar`).

---

## 3. Formulaires (`cgt-wp-forms` — `/wp-json/ul-cgt/v1/`)

Authentification mobile par en-tête `X-CGT-App-Key` (chargé depuis `local.properties` -> `BuildConfig.CGT_FORMS_API_KEY`).

- `POST /forms/contact` (`application/json`)
- `POST /forms/adhesion` (`application/json` — `payment_mode` strictement dans `virement` | `cheque` | `especes`, zéro IBAN)
- `POST /forms/permanence` (`application/json` ou `multipart/form-data` avec `attachments[]`, max 5 fichiers / 3 Mo par fichier / 10 Mo total)
- Codes gérés : `201` (référence + message), `401` (clé API), `413`/`415` (PJ), `422` (`data.errors` champ par champ), `429` (rate limit).

---

## 4. Checklist de mise en ligne Gitea

Avant de pousser `cgt-mobile-app/` vers `https://git.cgt-fha.fr/Union_Locale_CGT_Foix_Haute-Ariege/cgt-mobile-app.git` :

```bash
cd cgt-mobile-app
git init
git status   # Vérifier que local.properties, google-services.json et *.keystore n'apparaissent PAS
git add .
git commit -m "Refonte conforme cgt-wp-theme et connexion API cgt-fha.fr"
git remote add origin https://git.cgt-fha.fr/Union_Locale_CGT_Foix_Haute-Ariege/cgt-mobile-app.git
git push -u origin main
```
