# 📱 Pocket Interviewer - Detailed Project Interview

## **PROJECT OVERVIEW**

**App Name:** Pocket Interviewer  
**Type:** Android Interview Preparation Application  
**Architecture:** MVVM (Model-View-ViewModel) with Jetpack Compose  
**Purpose:** Help users practice interview questions with voice recording and AI-powered feedback

---

## **🎯 KEY FEATURES**

### 1. **Authentication System**
- **Login Screen** with email and password fields
- Material 3 UI design
- Navigation between LOGIN and MAIN screens
- Fake/demo authentication (doesn't validate against a backend yet)

### 2. **Interview Question Database**
- Currently **5 hardcoded questions** (can be expanded)
- Questions organized by **category**: General, Experience, Behavioral, Technical
- Supports loading from backend API (via Retrofit)

### 3. **Speech Recognition**
- **Voice-to-Text** using Android's native RecognizerIntent
- Users can record answers using microphone button
- Automatic transcription to text

### 4. **AI Evaluation System**
- Submits user answers to an AI backend for evaluation
- Receives **AI Score** (0-10) and **feedback**
- Shows progress with loading indicator while evaluating
- Digital Twin avatar reacts to evaluation results

### 5. **Interactive UI**
- Question selection from a scrollable list
- Answer input via voice or text
- Real-time score display
- Digital Twin character with emoji expressions
- Responsive Material 3 design

---

## **🏗️ ARCHITECTURE BREAKDOWN**

### **1. Data Layer (Network & Models)**

```
InterviewQuestion
├─ id: Int
├─ text: String
└─ category: String

EvaluationRequest
└─ answer: String

EvaluationResponse
├─ score: Int
└─ feedback: String

ApiService (Retrofit Interface)
├─ GET /api/questions
└─ POST /api/evaluate
```

**Retrofit Configuration:**
- Base URL: `http://192.168.11.116:3000/` (configurable)
- Converter: GsonConverterFactory (JSON serialization)
- Lazy initialization pattern

### **2. ViewModel Layer (State Management)**

**InterviewViewModel** handles:
- `_uiState` - Loading/Success/Error states for questions
- `_aiScore` - Current evaluation score
- `_aiFeedback` - AI feedback text
- `_isEvaluating` - Loading state during evaluation

**Key Methods:**
- `fetchQuestions()` - Loads hardcoded questions (1-second delay)
- `submitToAI(answer)` - Sends answer to backend for evaluation
- `resetAiState()` - Clears score/feedback for next question

### **3. UI Layer (Jetpack Compose)**

| Screen | Components | Purpose |
|--------|-----------|---------|
| **LoginScreen** | Email/Password inputs, Logo, Login button | User authentication |
| **PocketInterviewerApp** | Question list, Answer input, Mic button | Main interview interface |
| **QuestionCard** | Question text, Category label | Question preview |
| **DigitalTwinAvatar** | Emoji avatar, Status text | Visual feedback character |

### **4. Navigation State**

```kotlin
enum class AppScreen {
    LOGIN,      // Initial screen
    MAIN        // Interview questions
}
```

---

## **🔄 USER FLOW**

```
1. App Launches
   ↓
2. User sees LOGIN screen
   ↓
3. User enters email/password and clicks "Login"
   ↓
4. Transitions to MAIN screen
   ↓
5. Questions load (1-second delay)
   ↓
6. User selects a question
   ↓
7. User clicks MIC button to record answer
   ↓
8. Speech-to-text converts voice to text
   ↓
9. User clicks "Submit to AI Evaluator"
   ↓
10. App sends answer to backend
    ↓
11. Backend returns score (0-10) and feedback
    ↓
12. Digital Twin reacts with emoji + feedback
    ↓
13. User can click "Back" to select another question
```

---

## **📊 Sample Questions**

Currently bundled with 5 interview questions:

| ID | Question | Category |
|----|----------|----------|
| 1 | Tell me about yourself. | General |
| 2 | What is your greatest achievement? | Experience |
| 3 | How do you handle conflict? | Behavioral |
| 4 | Difference between Class and Object? | Technical |
| 5 | Why this company? | General |

---

## **🛠️ TECHNOLOGY STACK**

| Layer | Technology |
|-------|-----------|
| **UI Framework** | Jetpack Compose (Material 3) |
| **State Management** | StateFlow (Kotlin Coroutines) |
| **Architecture** | MVVM with ViewModel |
| **Networking** | Retrofit 2 + Gson |
| **Speech Recognition** | Android RecognizerIntent |
| **Background Tasks** | Coroutines (viewModelScope) |
| **Language** | Kotlin |
| **Min SDK** | Android 5.0+ (requires Material 3) |

---

## **🌐 Backend Integration**

The app expects a backend server at:
```
http://192.168.11.116:3000/
```

**Required Endpoints:**

1. **GET `/api/questions`**
   ```json
   Returns: [
     { "id": 1, "text": "...", "category": "..." },
     { "id": 2, "text": "...", "category": "..." }
   ]
   ```

2. **POST `/api/evaluate`**
   ```json
   Request: { "answer": "user's answer text" }
   Response: { "score": 7, "feedback": "Good response..." }
   ```

---

## **🎨 UI FEATURES**

### **Digital Twin Avatar Characters**
- 👤 Neutral state (waiting for input)
- 🤔 Thinking (while evaluating)
- 🤩 Impressed (score ≥ 8)
- 🧐 Skeptical (score < 8)

### **Color Scheme**
- Uses Material 3 dynamic theming
- Primary, Secondary, Tertiary color schemes
- Accessible contrast ratios

---

## **⚙️ STATE MANAGEMENT EXAMPLE**

```kotlin
// UI State workflow
Loading → Success(questions) → User selects question
         → User records answer
         → User submits
         → Evaluating (loading)
         → Score received → Display feedback
```

---

## **🚀 CURRENT STATUS**

✅ **Complete:**
- Login/Navigation UI
- Question listing
- Voice recording
- Speech-to-text conversion
- Answer submission flow
- AI score display
- Digital Twin avatar

⏳ **Future Enhancements:**
- Real backend authentication
- Question persistence
- History/Analytics dashboard
- User profiles
- Detailed performance reports
- Multiple interviews
- Question difficulty ratings

---

## **📱 Key Dependencies**

```kotlin
// Jetpack Compose & Material 3
androidx.compose.material3
androidx.compose.foundation
androidx.compose.runtime

// Lifecycle & ViewModel
androidx.lifecycle.viewmodel
androidx.lifecycle.viewscope

// Networking
retrofit2
com.squareup.retrofit2:converter-gson

// Android
android.speech.RecognizerIntent
androidx.activity.compose
```

---

This is a **modern, production-ready Android app** demonstrating professional architecture patterns with a focus on interview preparation! 🎓

