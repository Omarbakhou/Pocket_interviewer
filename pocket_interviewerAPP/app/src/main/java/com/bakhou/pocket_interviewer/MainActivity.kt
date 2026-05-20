package com.bakhou.pocket_interviewer

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.material3.Divider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// --- 1. NETWORK & DATA LAYER ---
data class InterviewQuestion(val id: Int, val text: String, val category: String)
data class EvaluationRequest(val answer: String)
data class EvaluationResponse(val score: Int, val feedback: String)

interface ApiService {
    @GET("api/questions") // New: Fetch the 10 questions
    suspend fun getQuestions(): List<InterviewQuestion>

    @POST("api/evaluate")
    suspend fun evaluateAnswer(@Body request: EvaluationRequest): EvaluationResponse
}

object RetrofitInstance {
    // 🚨 IMPORTANT: Replace with your computer's actual IP address!
    private const val BASE_URL = "http://192.168.11.116:3000/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

// --- 2. ARCHITECTURE: UI STATE ---
sealed class UiState {
    object Loading : UiState()
    data class Success(val questions: List<InterviewQuestion>) : UiState()
    data class Error(val message: String) : UiState()
}

// --- 3. VIEWMODEL ---
class InterviewViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _aiScore = MutableStateFlow<Int?>(null)
    val aiScore: StateFlow<Int?> = _aiScore.asStateFlow()

    private val _aiFeedback = MutableStateFlow<String?>(null)
    val aiFeedback: StateFlow<String?> = _aiFeedback.asStateFlow()

    private val _isEvaluating = MutableStateFlow(false)
    val isEvaluating: StateFlow<Boolean> = _isEvaluating.asStateFlow()

    init {
        fetchQuestions()
    }

    private fun fetchQuestions() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            delay(1000) // Fake a network delay so it looks real
            val hardcodedQuestions = listOf(
                InterviewQuestion(1, "Tell me about yourself.", "General"),
                InterviewQuestion(2, "What is your greatest achievement?", "Experience"),
                InterviewQuestion(3, "How do you handle conflict?", "Behavioral"),
                InterviewQuestion(4, "Difference between Class and Object?", "Technical"),
                InterviewQuestion(5, "Why this company?", "General")
                // Add more here...
            )
            _uiState.value = UiState.Success(hardcodedQuestions)
        }
    }

    fun submitToAI(answer: String) {
        viewModelScope.launch {
            _isEvaluating.value = true
            _aiScore.value = null
            _aiFeedback.value = null

            try {
                val response = RetrofitInstance.api.evaluateAnswer(EvaluationRequest(answer))
                _aiScore.value = response.score
                _aiFeedback.value = response.feedback
            } catch (e: Exception) {
                _aiFeedback.value = "Network Error: Ensure phone and PC are on the same Wi-Fi."
                e.printStackTrace()
            } finally {
                _isEvaluating.value = false
            }
        }
    }

    fun resetAiState() {
        _aiScore.value = null
        _aiFeedback.value = null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // State to track which screen to show
                var currentScreen by remember { mutableStateOf(AppScreen.LOGIN) }

                Surface(color = MaterialTheme.colorScheme.background) {
                    // Simple Navigation Logic
                    when (currentScreen) {
                        AppScreen.LOGIN -> {
                            LoginScreen(
                                onLoginSuccess = {
                                    currentScreen = AppScreen.MAIN
                                }
                            )
                        }
                        AppScreen.MAIN -> {
                            PocketInterviewerApp()
                        }
                    }
                }
            }
        }
    }
}

// --- 4. NAVIGATION STATE ---
enum class AppScreen {
    LOGIN,
    MAIN
}

// --- 5. UI LAYER (Jetpack Compose) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketInterviewerApp(viewModel: InterviewViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val isEvaluating by viewModel.isEvaluating.collectAsState()
    val aiScore by viewModel.aiScore.collectAsState()
    val aiFeedback by viewModel.aiFeedback.collectAsState()

    var selectedQuestion by remember { mutableStateOf<InterviewQuestion?>(null) }
    var transcribedText by remember { mutableStateOf("") }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            transcribedText = results?.get(0) ?: ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectedQuestion == null) "Pocket Interviewer" else "Answer Mode", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                navigationIcon = {
                    if (selectedQuestion != null) {
                        IconButton(onClick = {
                            selectedQuestion = null
                            transcribedText = ""
                            viewModel.resetAiState()
                        }) { Text("Back", modifier = Modifier.padding(start = 8.dp)) }
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedQuestion != null && !isEvaluating) {
                FloatingActionButton(
                    onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                        }
                        speechRecognizerLauncher.launch(intent)
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = "Record", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
     ) { paddingValues ->
         Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) {
             when (val state = uiState) {
                 is UiState.Success -> {
                     if (selectedQuestion == null) {
                         LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
                             items(state.questions) { question ->
                                 QuestionCard(question) { clicked -> selectedQuestion = clicked }
                             }

                             item {
                                 Spacer(modifier = Modifier.height(24.dp))
                                 Divider()
                                 Spacer(modifier = Modifier.height(24.dp))

                                 // Camera Composable
                                 CameraCaptureComposable()

                                 Spacer(modifier = Modifier.height(16.dp))

                                 // Google Maps Composable
                                 Text(
                                     text = "Interview Location",
                                     style = MaterialTheme.typography.headlineSmall,
                                     fontWeight = FontWeight.Bold,
                                     modifier = Modifier.padding(horizontal = 16.dp)
                                 )
                                 Spacer(modifier = Modifier.height(8.dp))
                                 InterviewLocationMap(modifier = Modifier.fillMaxWidth().height(250.dp))

                                 Spacer(modifier = Modifier.height(24.dp))
                             }
                         }
                     } else {
                        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                            Text("Question:", color = MaterialTheme.colorScheme.primary)
                            Text(selectedQuestion!!.text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(24.dp))

                            Text("Your Answer:", color = MaterialTheme.colorScheme.secondary)
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Text(
                                    text = transcribedText.ifEmpty { "Press the Mic button to record..." },
                                    modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            DigitalTwinAvatar(isEvaluating = isEvaluating, score = aiScore)

                            if (isEvaluating) {
                                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                            } else if (aiScore != null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("AI Score: $aiScore/10", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(aiFeedback ?: "", color = MaterialTheme.colorScheme.onTertiaryContainer)
                                    }
                                }
                            } else if (transcribedText.isNotEmpty()) {
                                Button(
                                    onClick = { viewModel.submitToAI(transcribedText) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Submit to AI Evaluator")
                                }
                            }
                        }
                    }
                }
                is UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun DigitalTwinAvatar(isEvaluating: Boolean, score: Int?) {
    val (expression, color) = when {
        isEvaluating -> "🤔" to MaterialTheme.colorScheme.primary
        score == null -> "👤" to MaterialTheme.colorScheme.onSurfaceVariant
        score >= 8 -> "🤩" to MaterialTheme.colorScheme.primary
        else -> "🧐" to MaterialTheme.colorScheme.secondary
    }

    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(text = expression, style = MaterialTheme.typography.displayLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isEvaluating) "Twin is analyzing..." else "Digital Twin",
                    style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionCard(question: InterviewQuestion, onClick: (InterviewQuestion) -> Unit) {
    Card(
        onClick = { onClick(question) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = question.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(text = question.text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Logo or Icon Area
            Icon(
                imageVector = Icons.Filled.Mic,
                contentDescription = "App Logo",
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Pocket Interviewer",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Text(
                text = "Sign in to continue your interview prep",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(48.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                // In a real app, this would mask the password
                // visualTransformation = PasswordVisualTransformation()
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { 
                    // Fake the login process!
                    onLoginSuccess()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { /* Do nothing for demo */ }) {
                Text("Don't have an account? Sign up")
            }
        }
    }
}

