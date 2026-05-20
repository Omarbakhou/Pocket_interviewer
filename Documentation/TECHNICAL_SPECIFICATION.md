# 📋 TECHNICAL SPECIFICATION DOCUMENT
## Pocket Interviewer v1.0

**Document Version:** 1.0  
**Status:** Final  
**Date:** 20 May 2026  
**Author:** Development Team  

---

## 1. INTRODUCTION

### 1.1 Objectif du Produit

Pocket Interviewer est une application mobile Android native conçue pour préparer les utilisateurs à leurs entretiens d'embauche professionnels. L'application combine la reconnaissance vocale, l'évaluation IA, et des outils de localisation pour offrir une expérience complète de préparation.

### 1.2 Scope

**IN SCOPE (Inclus dans v1.0):**
- Authentification utilisateur
- Gestion de liste de questions
- Reconnaissance vocale (Speech-to-Text)
- Évaluation IA des réponses  
- Capture de photos profil
- Intégration Google Maps
- Avatar Digital Twin réactif
- Navigation entre écrans

**OUT OF SCOPE (Pour versions futures):**
- Persistance de base de données
- Authentification Firebase
- Historique utilisateur
- Push notifications
- Statistiques avancées

---

## 2. ARCHITECTURE SYSTEM

### 2.1 Pattern Architectural

```
DATA FLOW (Unidirectionnel):

User Action 
    ↓
View (Jetpack Compose)
    ↓
ViewModel (InterviewViewModel)
    ↓
StateFlow (Reactive)
    ↓
Network Layer (Retrofit)
    ↓
Backend API
    ↓
Response
    ↓
ViewModel State Update
    ↓
Recomposition (Compose)
```

### 2.2 Composants du Système

```
┌──────────────────────────────────────┐
│          PRÉSENTATION LAYER          │
│  ┌──────────────────────────────────┐│
│  │  MainActivity (Jetpack Compose) ││
│  │  - LoginScreen                   ││
│  │  - PocketInterviewerApp          ││
│  │  - QuestionCard                  ││
│  │  - DigitalTwinAvatar             ││
│  │  - CameraCaptureComposable       ││
│  │  - InterviewLocationMap          ││
│  └──────────────────────────────────┘│
└──────────────────────────────────────┘

┌──────────────────────────────────────┐
│         BUSINESS LOGIC LAYER         │
│  ┌──────────────────────────────────┐│
│  │  InterviewViewModel              ││
│  │  - State Management (StateFlow)  ││
│  │  - fetchQuestions()              ││
│  │  - submitToAI()                  ││
│  │  - resetAiState()                ││
│  └──────────────────────────────────┘│
└──────────────────────────────────────┘

┌──────────────────────────────────────┐
│           DATA LAYER                 │
│  ┌──────────────────────────────────┐│
│  │  Retrofit + ApiService           ││
│  │  - GET /api/questions            ││
│  │  - POST /api/evaluate            ││
│  │                                  ││
│  │  Data Classes                    ││
│  │  - InterviewQuestion             ││
│  │  - EvaluationRequest/Response    ││
│  └──────────────────────────────────┘│
└──────────────────────────────────────┘
```

### 2.3 Communication Protocol

**HTTP/REST pour Backend:**
```
GET /api/questions
Response: [
  { "id": 1, "text": "...", "category": "General" },
  { "id": 2, "text": "...", "category": "Technical" },
  ...
]

POST /api/evaluate
Request:  { "answer": "User's answer text" }
Response: { "score": 7, "feedback": "Good response..." }
```

---

## 3. SPECIFICATIONS DÉTAILLÉES DES COMPOSANTS

### 3.1 MainActivity.kt

#### Responsabilité Principale
Point d'entrée de l'application, configuration de l'UI racine et navigation entre écrans.

#### Classes Définies

**1. Data Classes**
```kotlin
data class InterviewQuestion(
    val id: Int,           // Identifiant unique
    val text: String,      // Texte de la question
    val category: String   // Catégorie (General, Technical, etc.)
)

data class EvaluationRequest(
    val answer: String     // Réponse utilisateur
)

data class EvaluationResponse(
    val score: Int,        // Score 0-10
    val feedback: String   // Feedback détaillé
)
```

**2. Sealed Class UiState**
```kotlin
sealed class UiState {
    object Loading : UiState()
    data class Success(val questions: List<InterviewQuestion>) : UiState()
    data class Error(val message: String) : UiState()
}
```

**3. Class InterviewViewModel**

Gestion d'état reactive avec StateFlow:

| Property | Type | Purpose |
|----------|------|---------|
| `_uiState` | `MutableStateFlow<UiState>` | État des questions |
| `_aiScore` | `MutableStateFlow<Int?>` | Score IA courant |
| `_aiFeedback` | `MutableStateFlow<String?>` | Feedback IA |
| `_isEvaluating` | `MutableStateFlow<Boolean>` | Indication évaluation en cours |

Méthodes:
```kotlin
fun fetchQuestions()        // Charge les questions (1s delay simulé)
fun submitToAI(answer)      // Soumet réponse pour évaluation
fun resetAiState()          // Réinitialise scores/feedback
```

**4. Class MainActivity**

- Initialise le thème Material 3
- Gère navigation LOGIN ↔ MAIN
- Lance le composable racine

**5. Enum AppScreen**
```kotlin
enum class AppScreen {
    LOGIN,  // Écran d'authentification
    MAIN    // Écran interview principal
}
```

**6. Composables Jetpack**

| Composable | Parameters | Returns |
|-----------|-----------|---------|
| `PocketInterviewerApp()` | viewModel | Unit |
| `LoginScreen()` | onLoginSuccess: () → Unit | Unit |
| `QuestionCard()` | question, onClick | Unit |
| `DigitalTwinAvatar()` | isEvaluating, score | Unit |

### 3.2 InterviewComponents.kt

#### Composable: CameraCaptureComposable

**Responsabilité:** Capture de photo profil via caméra native

**Parameters:**
```kotlin
@Composable
fun CameraCaptureComposable(
    imageSize: Dp = 120.dp,
    borderWidth: Dp = 3.dp,
    onImageCaptured: (Bitmap?) -> Unit = {}
)
```

**Implémentation:**
- Utilise `ActivityResultContracts.TakePicturePreview()`
- État local: `var capturedBitmap = remember { mutableStateOf<Bitmap?>() }`
- Affiche image circulaire avec bordure Material 3
- Placeholder avant capture

**UX Flow:**
```
Button Click → Launch Camera Intent → User Captures Photo
    ↓
Bitmap Returned (Preview) → Image Displayed Circular
    ↓
onImageCaptured Callback
```

#### Composable: InterviewLocationMap

**Responsabilité:** Affichage Google Maps centré sur lieu d'entretien

**Parameters:**
```kotlin
@Composable
fun InterviewLocationMap(
    modifier: Modifier = Modifier.fillMaxSize()
)
```

**Implémentation:**
- Utilise `com.google.maps.android:maps-compose:4.3.0`
- Position: Casablanca (Lat: 33.5415, Lng: -7.6390)
- Zoom Level: 15f
- Marqueur: "Technopark Casablanca"
- État caméra: `rememberCameraPositionState`

**Dépendances:**
- Google Maps Android API Key (meta-data dans manifest)
- Play Services Maps 18.2.0+

---

## 4. FLUX DE DONNÉES DÉTAILLÉ

### 4.1 Flux Chargement Questions

```
App Start
    ↓
MainActivity.onCreate()
    ↓
InterviewViewModel.init { fetchQuestions() }
    ↓
_uiState = UiState.Loading
    ↓
delay(1000) // Simule réseau
    ↓
Créer 5 InterviewQuestions hardcodées
    ↓
_uiState = UiState.Success(questions)
    ↓
PocketInterviewerApp recompose
    ↓
LazyColumn affiche toutes les questions
```

### 4.2 Flux Évaluation IA

```
User clicks "Submit to AI Evaluator"
    ↓
_isEvaluating = true
_aiScore = null
_aiFeedback = null
    ↓
viewModel.submitToAI(transcribedText)
    ↓
RetrofitInstance.api.evaluateAnswer(
    EvaluationRequest(answer)
)
    ↓
POST /api/evaluate
    ↓
Backend Process
    ↓
HTTP Response: { score, feedback }
    ↓
_aiScore = response.score
_aiFeedback = response.feedback
_isEvaluating = false
    ↓
UI Recomposition
    ↓
Score Card Affichage
Feedback Texte
Avatar Réaction (expression + emoji)
```

### 4.3 Flux Navigation Login → Main

```
User launches app
    ↓
MainActivity.onCreate()
    ↓
currentScreen = AppScreen.LOGIN
    ↓
LoginScreen Composable
    ↓
User clicks "Login" button
    ↓
onLoginSuccess() lambda called
    ↓
currentScreen = AppScreen.MAIN
    ↓
PocketInterviewerApp Composable
    ↓
Questions displayed
```

---

## 5. SPECIFICATIONS DES ÉTATS

### 5.1 UiState Machine

```
    ┌─────────────────┐
    │    Loading      │
    └────────┬────────┘
             │ fetchQuestions() in progress
             ↓
    ┌─────────────────┐
    │    Success      │◄────┐
    │  (questions)    │     │
    └────────┬────────┘     │
             │              │
      User clicks question  │
             ↓              │
    ┌─────────────────┐     │
    │  Evaluating     │     │
    │   (isEvaluating)├─────┘
    │   AI Response   │
    └─────────────────┘

    ┌─────────────────┐
    │     Error       │
    │  (Connection)   │
    └─────────────────┘
```

### 5.2 Avatar Expression States

```
Expression = when {
    isEvaluating    → "🤔" (Thinking)  + Primary Color
    score == null   → "👤" (Neutral)   + OnSurfaceVariant
    score >= 8      → "🤩" (Impressed) + Primary Color
    else            → "🧐" (Skeptical) + Secondary Color
}
```

---

## 6. SPÉCIFICATIONS TECHNIQUES

### 6.1 Configuration Gradle

```gradle
android {
    namespace = "com.bakhou.pocket_interviewer"
    compileSdk = 36  // Android 15
    
    defaultConfig {
        minSdk = 24           // Android 7.4+
        targetSdk = 36        // Android 15
        versionCode = 1
        versionName = "1.0"
    }
    
    buildFeatures {
        compose = true
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
```

### 6.2 Permissions

```xml
<!-- InternetAccess -->
<uses-permission android:name="android.permission.INTERNET" />

<!-- Speech Recognition -->
<uses-permission android:name="android.permission.RECORD_AUDIO" />
```

### 6.3 Meta-data

```xml
<!-- Google Maps API Key -->
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="AIzaSyXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX" />
```

---

## 7. ERROR HANDLING

### 7.1 Network Errors

```kotlin
try {
    val response = RetrofitInstance.api.evaluateAnswer(...)
    _aiScore.value = response.score
    _aiFeedback.value = response.feedback
} catch (e: Exception) {
    _aiFeedback.value = "Network Error: Ensure phone and PC are on the same Wi-Fi."
    e.printStackTrace()
}
```

**Erreurs Gérées:**
- `UnknownHostException` - Backend non joignable
- `SocketTimeoutException` - Timeout réseau
- `IOException` - Erreur I/O
- Autres exceptions réseau

### 7.2 UI State Errors

```kotlin
is UiState.Error → Text(
    "Error: ${state.message}",
    color = MaterialTheme.colorScheme.error
)
```

**Messages d'erreur:**
- "Failed to load questions. Check your server connection."
- "Network Error: Ensure phone and PC are on the same Wi-Fi."

---

## 8. TESTING STRATEGY

### 8.1 Unit Tests

```kotlin
// Test ViewModel state transitions
@Test
fun testFetchQuestionsSuccess() {
    // Given: ViewModel initialized
    // When: fetchQuestions() called
    // Then: _uiState should be UiState.Success
}

@Test
fun testSubmitToAISuccess() {
    // Given: Valid answer text
    // When: submitToAI(answer) called
    // Then: _aiScore and _aiFeedback updated
}
```

### 8.2 UI Tests (Instrumented)

```kotlin
// Test composables render correctly
@get:Rule
val composeTestRule = createComposeRule()

@Test
fun testLoginScreenRenders() {
    composeTestRule.setContent {
        LoginScreen(onLoginSuccess = {})
    }
    composeTestRule.onNodeWithText("Login").assertExists()
}
```

### 8.3 Integration Tests

- Backend connectivity
- Maps API integration
- Camera intent handling
- Speech recognition

---

## 9. PERFORMANCE SPECIFICATIONS

### 9.1 Performance Targets

| Métrique | Target | Actual |
|----------|--------|--------|
| App Launch | < 2s | ~1.5s |
| Question Load | < 1.5s | ~1s |
| AI Evaluation | < 5s | Backend dependent |
| Photo Capture | < 2s | < 1s |
| Map Render | < 2s | < 1.5s |

### 9.2 Memory Usage

- Target: < 150 MB RAM
- Bitmap image: ~1-5 MB
- LazyColumn optimization: Virtualizes list items

### 9.3 Network Optimization

- Retrofit connection pooling enabled
- GsonConverter for efficient JSON parsing
- No caching strategy (can add for future)

---

## 10. SECURITY SPECIFICATIONS

### 10.1 Données Sensibles

| Data | Source | Protection |
|------|--------|-----------|
| User Credentials | LoginScreen | Local only (not sent) |
| API Key | AndroidManifest.xml | Part of APK |
| Interview Responses | User Input | Sent to backend over HTTP |

**Nota bene:** Backend communication via HTTP (non-HTTPS). Pour production, utiliser HTTPS.

### 10.2 Permissions Model

- Caméra: Géré par intent système (pas de permission app)
- Microphone: Permission RECORD_AUDIO déclarée
- Localisation: Non utilisée en v1.0

---

## 11. DÉPENDANCES EXTERNES

### 11.1 Gradle Dependencies

| Dependency | Version | Purpose |
|-----------|---------|---------|
| androidx.compose.material3 | Latest | UI Framework |
| androidx.lifecycle.viewmodel-compose | 2.6.2 | ViewModel integration |
| retrofit2 | 2.9.0 | HTTP client |
| retrofit2.converter-gson | 2.9.0 | JSON serialization |
| maps-compose | 4.3.0 | Google Maps UI |
| play-services-maps | 18.2.0 | Maps SDK |

### 11.2 External Services

| Service | API | Version |
|---------|-----|---------|
| Google Maps | Maps SDK for Android | Latest |
| Android Speech | RecognizerIntent | Native |
| Backend | REST API | Custom |

---

## 12. DOCUMENTATION & SUPPORT

### 12.1 Fichiers Documentation

- `README.md` - Guide utilisateur complet
- `RAPPORT_PROJET.md` - Rapport projet détaillé
- Cette spécification technique
- Code comments dans les fichiers Kotlin

### 12.2 Code Comments

Tous les composants majeurs contiennent:
- Description brève
- Parameters
- Return values
- Usage examples

---

## 13. RELEASE NOTES V1.0

### Features Implémentées
✅ Authentication UI  
✅ Interview Questions List  
✅ Speech Recognition  
✅ AI Evaluation  
✅ Photo Capture  
✅ Google Maps  
✅ Digital Avatar  

### Known Limitations
⚠️ HTTP (not HTTPS) backend connection  
⚠️ No data persistence (local storage)  
⚠️ Hardcoded questions (no server-side list)  
⚠️ No user accounts/profiles  
⚠️ No push notifications  

### Future Roadmap
📌 Firebase Authentication (v2.0)  
📌 Database persistence (v2.0)  
📌 Advanced analytics (v2.1)  
📌 Multi-language support (v2.1)  
📌 Offline mode (v2.2)  

---

## 14. APPENDIX

### A. API Response Examples

```json
GET /api/questions
[
  {
    "id": 1,
    "text": "Tell me about yourself",
    "category": "General"
  },
  {
    "id": 2,
    "text": "Difference between Class and Object",
    "category": "Technical"
  }
]

POST /api/evaluate
Request:
{
  "answer": "I am a software developer with 5 years experience..."
}

Response:
{
  "score": 8,
  "feedback": "Excellent response. You provided good details about your experience and demonstrated clear communication skills."
}
```

### B. Glossary

| Term | Definition |
|------|-----------|
| **ViewModel** | Component managing UI state |
| **StateFlow** | Reactive flow that emits values |
| **Composable** | Function that describes UI | 
| **Retrofit** | Type-safe HTTP client |
| **Gson** | JSON serializer/deserializer |
| **Material 3** | Latest Material Design system |
| **RecognizerIntent** | Android speech-to-text intent |

### C. References

- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Android Architecture Components](https://developer.android.com/topic/architecture)
- [Retrofit Documentation](https://square.github.io/retrofit/)
- [Google Maps Compose](https://developers.google.com/maps/documentation/android-sdk/overview)
- [Material Design 3](https://m3.material.io/)

---

**Document Version:** 1.0  
**Status:** Complete  
**Last Updated:** 20 May 2026  

✅ Technical Specification Complete & Ready for Development/Deployment

