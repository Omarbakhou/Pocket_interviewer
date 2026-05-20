# 🎤 Pocket Interviewer - Application Android de Préparation aux Entretiens

[![Status](https://img.shields.io/badge/Status-Production%20Ready-brightgreen)]()
[![Android](https://img.shields.io/badge/Android-7.4%2B-blue)]()
[![Language](https://img.shields.io/badge/Language-Kotlin-purple)]()
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-blue)]()

> Une application mobile Android moderne pour préparer vos entretiens d'embauche avec reconnaissance vocale, évaluation IA et intégration maps.

## 📋 Table des matières

- [Aperçu](#aperçu)
- [Fonctionnalités](#fonctionnalités)
- [Installation](#installation)
- [Configuration](#configuration)
- [Utilisation](#utilisation)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Contribuer](#contribuer)
- [License](#license)

---

## 🎯 Aperçu

**Pocket Interviewer** est une solution complète de préparation aux entretiens professionnels. L'application combine :

- 🎤 **Speech Recognition** - Enregistrez vos réponses par voix
- 🤖 **AI Evaluation** - Obtenez un feedback automatisé sur vos responses
- 📸 **Photo Profil** - Capturez une photo professionnelle
- 🗺️ **Interview Locations** - Localisez les centres d'entretien
- 👥 **Digital Twin Avatar** - Un avatar IA réactif qui vous donne du feedback

---

## ✨ Fonctionnalités

### Core Features
- ✅ **Authentification** - Écran login Material 3
- ✅ **5+ Questions d'entretien** - Catégories multiples (General, Technical, Behavioral, Experience)
- ✅ **Reconnaissance Vocale** - Enregistrement natif Android
- ✅ **Évaluation IA** - Backend API pour scoring intelligent
- ✅ **Avatar Digital Twin** - Feedback visuel réactif

### Advanced Features
- ✅ **Capture Photo** - Intégration caméra native
- ✅ **Google Maps** - Localisation des centres d'entretien
- ✅ **Navigation fluide** - Entre questions et réponses
- ✅ **Gestion erreurs** - Handling robuste des cas d'erreur
- ✅ **State Management** - StateFlow + Coroutines

---

## 📥 Installation

### Prérequis

- **Android Studio** 2024.1.0+
- **Android SDK** - Min API 24 (Android 7.4)
- **JDK** 11+
- **Gradle** 8.x+

### Étapes d'Installation

#### 1. Clonez le Projet

```bash
cd C:\Users\omarb\Desktop\pocket_interviewer
```

#### 2. Ouvrez dans Android Studio

```bash
# Option 1: Via Android Studio GUI
File → Open → pocket_interviewer

# Option 2: Via terminal
start . # Ouvre l'explorateur, double-click sur le dossier
```

#### 3. Attendez la synchronisation Gradle

La première synchronisation peut prendre 2-3 minutes. Gradle téléchargera les dépendances.

#### 4. Connectez un Appareil ou Lancez un Émulateur

**Appareil physique:**
```powershell
# Via câble USB (débogage activé)
adb devices  # Liste les appareils connectés
```

**Émulateur:**
```powershell
# Via Android Studio: Tools → Device Manager → Créer un émulateur
# Choisir: Pixel 7 Pro, Android 15 (API 35), Google Play Services
```

#### 5. Construisez et Installez

```powershell
# Via Android Studio: Run → Run 'app' (Shift+F10)
# Ou via Terminal:
.\gradlew installDebug
```

---

## ⚙️ Configuration

### 1. **Google Maps API Key** (REQUIS pour la carte)

#### Obtenir une clé API:

1. Allez sur [Google Cloud Console](https://console.cloud.google.com)
2. Créez un nouveau projet: "Pocket Interviewer"
3. Activez l'API:
   - Navigation bar → **APIs & Services** → **Library**
   - Recherchez "Maps SDK for Android"
   - Cliquez **Enable**
4. Créez une clé API:
   - Navigation bar → **APIs & Services** → **Credentials**
   - Cliquez **+ Create Credentials** → **API Key**
   - Sélectionnez **Android apps** (restrict your key)
   - Ajoutez votre **package name**: `com.bakhou.pocket_interviewer`
   - Obtenez votre **SHA-1 fingerprint**:

```powershell
# Pour obtenir le SHA-1 du debug keystore:
keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

5. Copiez la clé API

#### Ajouter la clé à votre app:

Éditez `app/src/main/AndroidManifest.xml`:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_GOOGLE_MAPS_API_KEY_HERE" />
```

Remplacez `YOUR_GOOGLE_MAPS_API_KEY_HERE` par votre clé réelle.

### 2. **URL Backend** (Pour l'évaluation IA)

Éditez `app/src/main/java/com/bakhou/pocket_interviewer/MainActivity.kt` ligne 52:

```kotlin
object RetrofitInstance {
    private const val BASE_URL = "http://YOUR_BACKEND_IP:3000/"
    // ...
}
```

Remplacez `YOUR_BACKEND_IP` par l'IP de votre serveur backend.

**Backend requis:**
```
GET  /api/questions  → Retourne liste de questions
POST /api/evaluate   → Évalue une réponse, retourne score & feedback
```

### 3. **Permissions Android**

Les permissions suivantes sont déjà configurées dans `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
```

**Aucune permission runtime requis** pour:
- Caméra (via `TakePicturePreview()`)
- Location (peut être ajoutée si nécessaire)

---

## 🚀 Utilisation

### Lancer l'application

```powershell
# Via Android Studio
Shift + F10

# Via Terminal
.\gradlew installDebug
adb shell am start -n com.bakhou.pocket_interviewer/.MainActivity
```

### Flux utilisateur

1. **Login Screen**
   - Entrez n'importe quel email/mot de passe
   - Appuyez "Login"

2. **Question Selection**
   - Scrollez la liste de questions
   - Sélectionnez une question

3. **Answer Mode**
   - Appuyez le bouton **Mic** pour enregistrer
   - Ou saisissez manuellement votre réponse
   - Appuyez **Submit to AI Evaluator**

4. **Feedback**
   - Recevez un score 0-10
   - Lisez le feedback détaillé
   - L'avatar Digital Twin réagit

5. **Photos & Maps** (en bas de la liste)
   - Appuyez "Take Profile Photo" pour capturer une photo
   - Scrollez vers "Interview Location" pour voir la carte
   - Carte centerée sur Casablanca, Maroc

---

## 🏗️ Architecture

### Vue d'ensemble

```
┌─────────────────────────────┐
│      MainActivity (View)     │
│  LoginScreen + MainApp      │
└──────────────┬──────────────┘
               │ Observe
               ↓
┌─────────────────────────────┐
│  InterviewViewModel (VM)     │
│  - StateFlow<UiState>        │
│  - fetchQuestions()          │
│  - submitToAI()              │
└──────────────┬──────────────┘
               │ Network
               ↓
┌─────────────────────────────┐
│  RetrofitInstance (API)     │
│  GET  /api/questions         │
│  POST /api/evaluate          │
└─────────────────────────────┘
```

### Composants Clés

| Composant | Fichier | Lignes | Responsabilité |
|-----------|---------|--------|----------------|
| **MainActivity** | MainActivity.kt | 404 | Point d'entrée, navigation |
| **InterviewViewModel** | MainActivity.kt | 70-127 | Gestion d'état |
| **PocketInterviewerApp** | MainActivity.kt | 164-274 | UI principale |
| **CameraCaptureComposable** | InterviewComponents.kt | 38-91 | Capture photo |
| **InterviewLocationMap** | InterviewComponents.kt | 106-127 | Carte Google Maps |

### État UI

```kotlin
sealed class UiState {
    object Loading : UiState()
    data class Success(val questions: List<InterviewQuestion>) : UiState()
    data class Error(val message: String) : UiState()
}
```

### Data Models

```kotlin
data class InterviewQuestion(
    val id: Int,
    val text: String,
    val category: String
)

data class EvaluationResponse(
    val score: Int,        // 0-10
    val feedback: String   // Feedback détaillé
)
```

---

## 🛠️ Technologies

### UI & Composition
- **Jetpack Compose** - Framework UI moderne
- **Material 3** - Design system
- **Material Icons Extended** - Icônes

### State Management
- **StateFlow** - Flux d'état réactif
- **Coroutines** - Programmation asynchrone
- **ViewModel** - Gestion d'état persistant

### Networking
- **Retrofit 2** - Client HTTP
- **Gson** - Sérialisation JSON

### Intégrations
- **Google Maps Compose** - Cartes
- **Android RecognizerIntent** - Reconnaissance vocale native
- **ActivityResultContracts** - Caméra

### Build & Development
- **Gradle 8.x** - Build system
- **Kotlin** - Langage
- **Android SDK 36** - Latest APIs

---

## 📊 Dépendances

```gradle
// Jetpack Compose
androidx.compose.material3:material3
androidx.compose.foundation:foundation
androidx.compose.runtime:runtime

// Lifecycle & ViewModel
androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2

// Networking
com.squareup.retrofit2:retrofit:2.9.0
com.squareup.retrofit2:converter-gson:2.9.0

// Maps & Location
com.google.maps.android:maps-compose:4.3.0
com.google.android.gms:play-services-maps:18.2.0

// Material Icons
androidx.compose.material:material-icons-extended:1.5.4
```

---

## 🤝 Contribuer

Les contributions sont bienvenues! Voici comment:

1. **Fork** le projet
2. **Créez une branche** (`git checkout -b feature/amazing-feature`)
3. **Committez vos changements** (`git commit -m 'Add amazing feature'`)
4. **Pushez** (`git push origin feature/amazing-feature`)
5. **Ouvrez une Pull Request**

### Lignes de contribution

- Respectez l'architecture MVVM
- Utilisez Jetpack Compose pour l'UI
- Documentez le code
- Écrivez des tests unitaires
- Suivez Kotlin style guide

---

## 📝 Versioning

- **v1.0** (Current) - Fonctionnalités core complètes
  - Login/Navigation
  - Questions & Évaluation
  - Caméra & Maps
  - Digital Avatar

**Roadmap v2.0**:
- Authentification Firebase
- Historique utilisateur
- Statistiques avancées
- Mode offline
- Support multi-langues

---

## 🐛 Troubleshooting

### **Carte vide / Grise**

**Problème:** La carte ne s'affiche pas correctement

**Solutions:**
```
1. Vérifiez que la clé API est correcte dans AndroidManifest.xml
2. Activez tous les APIs (Maps SDK, Places API, etc.)
3. Sur émulateur: assurez-vous que Play Services est installé
4. Testez sur un appareil physique
5. Vérifiez les logs: adb logcat | grep Google
```

### **Caméra ne marche pas**

**Problème:** Bouton "Take Photo" ne fait rien

**Solutions:**
```
1. Testez sur un appareil physique (émulateur limité)
2. Vérifiez qu'une app caméra est disponible
3. Vérifiez les permissions dans Settings > Apps
```

### **Reconnaissance vocale échoue**

**Problème:** Pas de transcription après enregistrement

**Solutions:**
```
1. Vérifiez que RECORD_AUDIO permission est accordée
2. Testez dans Settings > Apps > Permissions
3. Assurez-vous que le micro fonctionne
4. Redémarrez l'appareil
```

### **Backend non joignable**

**Problème:** "Failed to load questions" error

**Solutions:**
```
1. Vérifiez l'IP backend dans MainActivity.kt ligne 52
2. Ping l'IP: ping YOUR_IP
3. Vérifiez que le backend écoute sur le port 3000
4. Vérifiez le firewall
5. Appareils et PC doivent être sur même réseau Wi-Fi
```

---

## 📞 Support

- 📧 **Email**: contact@pocketinterviewer.dev
- 🐛 **Issues**: [GitHub Issues](https://github.com/bakhou/pocket-interviewer/issues)
- 💬 **Discussions**: [GitHub Discussions](https://github.com/bakhou/pocket-interviewer/discussions)

---

## 📄 License

Pocket Interviewer est sous licence **MIT**. Voir [LICENSE](LICENSE) pour plus de détails.

---

## 🙏 Remerciements

- **Android Team** - Jetpack Compose excellente documentation
- **Google** - Maps API & Play Services
- **Square** - Retrofit & Gson
- **Community** - Retours et contributions

---

**Version:** 1.0  
**Dernière mise à jour:** 20 Mai 2026  
**Status:** ✅ Production Ready

```
╔════════════════════════════════════════╗
║    Pocket Interviewer - v1.0 Ready      ║
║   Ready for Interview Preparation       ║
╚════════════════════════════════════════╝
```

