# CaisseFlow

Application Android (Java) de gestion d'opérations et de caisse multi-devises pour agents de
transfert d'argent, bureaux de change et petits commerces. Offline-first (Room), synchronisée
avec Firebase, avec dashboard analytique, clôture de caisse avec détection d'écarts, et export
PDF des reçus et rapports de clôture.


## 1. Prérequis

- **Android Studio** Ladybug (2024.2) ou plus récent, avec le SDK Android 34 installé.
- **JDK 17** (fourni automatiquement par Android Studio — pas besoin de l'installer séparément).
- Un compte Google pour créer un projet **Firebase** (gratuit).
- Connexion Internet pour la première synchronisation Gradle (téléchargement des dépendances).

## 2. Cloner / ouvrir le projet

1. Ouvrir Android Studio.
2. `File > Open...` puis sélectionner le dossier racine de ce projet (celui contenant
   `settings.gradle`).
3. Laisser Android Studio synchroniser Gradle — **cette première synchro échouera** tant que
   l'étape 3 (config Firebase) n'est pas faite, c'est normal (voir pourquoi ci-dessous).

## 3. Configuration Firebase (obligatoire avant la 1ère compilation)

Le fichier `app/google-services.json` n'est **volontairement pas fourni** (il contient des
identifiants propres à un projet Firebase précis). Le build échoue tant qu'il est absent — c'est
le plugin `com.google.gms.google-services` qui l'exige. Un fichier explicatif
[`app/google-services.json.placeholder`](app/google-services.json.placeholder) détaille aussi la
procédure. Résumé :

1. Aller sur [Firebase Console](https://console.firebase.google.com) → **Ajouter un projet**
   (ex. nommez-le "CaisseFlow").
2. Dans le projet, **Ajouter une application** → Android.
   - Nom de package : `com.caisseflow.app` (doit correspondre exactement à `applicationId` dans
     `app/build.gradle`).
   - (Optionnel à ce stade) empreinte SHA-1 de debug — voir commande ci-dessous si besoin plus
     tard pour Google Sign-In ou App Check.
3. Télécharger le `google-services.json` généré et le placer à la racine du module `app/` :
   ```
   app/google-services.json
   ```
   (au même niveau que `app/build.gradle`, **pas** dans `app/src/`).
4. Activer les services utilisés par l'app, dans la console Firebase :
   - **Authentication** → Sign-in method → activer **E-mail/Mot de passe**.
   - **Realtime Database** → Créer une base (choisir une région proche) → démarrer en mode test,
     puis restreindre les règles avant toute mise en production (voir section 6 ci-dessous).
   - **Cloud Messaging** : actif par défaut, aucune configuration supplémentaire n'est requise
     côté client pour recevoir des notifications.
5. Relancer la synchronisation Gradle dans Android Studio (icône éléphant / `File > Sync Project
   with Gradle Files`).

Empreinte SHA-1 de debug (si besoin) :
```
keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -alias androiddebugkey -storepass android -keypass android
```

## 4. Lancer l'application

1. Créer/démarrer un émulateur Android (API 24+) ou brancher un appareil physique en mode
   développeur (débogage USB activé).
2. Sélectionner la configuration de run `app` dans Android Studio et cliquer sur **Run ▶**.
3. Au premier lancement : créer un compte via l'écran d'inscription, ou se connecter si un compte
   existe déjà. Tout nouveau compte est créé avec le rôle **Agent** (voir section 5 pour
   promouvoir un compte en Superviseur).
4. Activer la biométrie dans **Réglages** si l'appareil/l'émulateur dispose d'une empreinte
   configurée (sur émulateur : `Extended controls > Fingerprint` pour simuler une empreinte).

### Build en ligne de commande

```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

L'APK généré se trouve dans `app/build/outputs/apk/debug/`.

## 5. Fonctionnalités principales

| Écran | Description |
|---|---|
| Connexion / Inscription | Firebase Auth (e-mail/mot de passe) ; tout nouveau compte est créé en rôle Agent |
| Verrouillage biométrique | BiometricPrompt, activable dans Réglages |
| Tableau de bord | Résumé du jour, graphiques MPAndroidChart (volume par devise/type, tendance) |
| Opérations | Créer/lister/filtrer/rechercher des dépôts, retraits, changes, transferts |
| Caisse | Solde temps réel par devise, clôture avec détection d'écart, historique, export PDF |
| Devises | Gestion des devises, taux de change (API publique + cache hors-ligne) |
| Réglages | Thème clair/sombre/système, biométrie, synchro manuelle, déconnexion |

Toutes les écritures (opérations, clôtures) fonctionnent **sans réseau** : elles sont stockées
immédiatement dans la base Room locale puis synchronisées vers Firebase dès que la connexion
revient (WorkManager), avec badge visuel "En attente / Synchronisé / Conflit" sur chaque
opération et carte.

### Promouvoir un compte en Superviseur

Le rôle n'est **jamais choisi par l'utilisateur** à l'inscription (tout nouveau compte est créé
`AGENT`) — c'est un choix de sécurité volontaire : seul un administrateur ayant accès à la
console Firebase peut accorder le rôle Superviseur. Pour promouvoir un compte :

1. Récupérer l'UID de l'utilisateur : Firebase Console → **Authentication** → onglet "Users" →
   copier la colonne "User UID" de la ligne correspondant à son e-mail.
2. Aller dans **Realtime Database** → naviguer jusqu'à `users/{uid}/role`.
3. Modifier la valeur du champ `role` de `"AGENT"` à `"SUPERVISEUR"` (respecter la casse exacte).
4. L'utilisateur doit se **déconnecter puis se reconnecter** (Réglages → Se déconnecter) pour que
   l'app relise son profil depuis Firebase et applique le nouveau rôle localement — un
   changement de rôle n'est pas répercuté automatiquement sur une session déjà ouverte.

## 6. Règles de sécurité Firebase (à appliquer avant toute mise en production)

Le mode test de Realtime Database autorise **tout accès en lecture/écriture sans authentification
pendant 30 jours** — à restreindre impérativement. Exemple de règles minimales (à adapter) :

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid == $uid",
        ".write": "auth != null && auth.uid == $uid"
      }
    },
    "operations": {
      "$agentId": {
        ".read": "auth != null",
        ".write": "auth != null && auth.uid == $agentId"
      }
    },
    "cash_closures": {
      ".read": "auth != null",
      ".write": "auth != null"
    }
  }
}
```

Ajustez selon vos besoins réels (ex. restreindre la lecture cross-agent aux seuls superviseurs via
une lecture du rôle stocké dans `/users/{uid}/role`).

## 7. Structure du projet

```
app/src/main/java/com/caisseflow/app/
 ├─ data/        Room, Retrofit, Firebase, repositories, préférences
 ├─ domain/      Enums métier et règles de calcul pures (conversion, écart de caisse)
 ├─ di/          ServiceLocator manuel (AppContainer, ViewModelFactory)
 ├─ sync/        WorkManager (SyncWorker, planification)
 ├─ notification/ Service FCM + notifications locales
 ├─ pdf/         Génération des PDF (reçus, rapports de clôture)
 ├─ util/        Constantes, formatage, validation, biométrie, exécuteurs
 └─ ui/          Fragments/ViewModels par écran (auth, dashboard, operations, cashregister,
                  currency, settings), Navigation Component single-activity
```

## 8. Dépannage courant

- **"google-services.json is missing"** → voir section 3.
- **Erreur de synchro Gradle sur la première ouverture** → normal si `google-services.json`
  n'est pas encore présent ; ajoutez-le puis resynchronisez.
- **Biométrie indisponible sur l'émulateur** → dans `Extended controls` de l'émulateur, onglet
  `Fingerprint`, cliquez sur "Touch the sensor" après avoir déclenché le prompt dans l'app.
- **Aucun taux de change affiché hors-ligne** → normal au tout premier lancement sans réseau ;
  les taux sont mis en cache dès la première actualisation réussie (bouton de rafraîchissement
  sur l'écran Devises).

## 9. Licence / usage

Projet pédagogique fourni tel quel, sans garantie. Adaptez les règles de sécurité Firebase et la
politique de conservation des données avant tout usage en production avec de vraies données
financières.
