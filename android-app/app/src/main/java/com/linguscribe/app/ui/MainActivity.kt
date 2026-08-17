package com.linguscribe.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.linguscribe.app.camera.CameraController
import com.linguscribe.app.ml.CustomSignSample
import com.linguscribe.app.ml.SignRecognizer
import com.linguscribe.app.speech.SpeechToTextManager
import com.linguscribe.app.speech.TextToSpeechManager
import com.linguscribe.app.ui.theme.DeepTealPrimary
import com.linguscribe.app.ui.theme.LinguScribeTheme

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Ana Sayfa")
    object Translate : Screen("translate", "Çevir")
    object Settings : Screen("settings", "Ayarlar")
    object AddCustomSign : Screen("add_custom_sign", "Özel İşaret")
}

class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: TextToSpeechManager
    private lateinit var sttManager: SpeechToTextManager
    private lateinit var signRecognizer: SignRecognizer
    private var cameraController: CameraController? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val audioGranted = permissions[Manifest.permission.RECORD_AUDIO] ?: false
        if (!cameraGranted) {
            Toast.makeText(this, "Kamera izni gereklidir.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ttsManager = TextToSpeechManager(this)
        signRecognizer = SignRecognizer(this)

        checkPermissions()

        setContent {
            LinguScribeTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
                var recognizedWords by remember { mutableStateOf(listOf<String>()) }
                var isListeningMic by remember { mutableStateOf(false) }
                var autoSpeakEnabled by remember { mutableStateOf(true) }
                var communityOptInEnabled by remember { mutableStateOf(false) }
                var customSignsCount by remember { mutableStateOf(0) }

                sttManager = remember {
                    SpeechToTextManager(
                        context = this@MainActivity,
                        onResult = { text ->
                            recognizedWords = recognizedWords + text
                            isListeningMic = false
                        },
                        onError = { errorMsg ->
                            Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_SHORT).show()
                            isListeningMic = false
                        }
                    )
                }

                // Sentence completion event callback
                LaunchedEffect(Unit) {
                    signRecognizer.onWordRecognized = { result ->
                        recognizedWords = recognizedWords + result.word
                    }
                    signRecognizer.onSentenceCompleted = {
                        if (autoSpeakEnabled && recognizedWords.isNotEmpty()) {
                            val sentence = recognizedWords.joinToString(" ")
                            ttsManager.speak(sentence)
                        }
                    }
                }

                Scaffold(
                    bottomBar = {
                        if (currentScreen != Screen.AddCustomSign) {
                            NavigationBar(
                                containerColor = Color.White,
                                contentColor = DeepTealPrimary
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Home,
                                    onClick = { currentScreen = Screen.Home },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Ana Sayfa") },
                                    label = { Text("Ana Sayfa") }
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Translate,
                                    onClick = { currentScreen = Screen.Translate },
                                    icon = { Icon(Icons.Default.Translate, contentDescription = "Çevir") },
                                    label = { Text("Çevir") }
                                )
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Settings,
                                    onClick = { currentScreen = Screen.Settings },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Ayarlar") },
                                    label = { Text("Ayarlar") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            Screen.Home -> HomeScreen(
                                onNavigateToTranslate = { currentScreen = Screen.Translate }
                            )

                            Screen.Translate -> TranslateScreen(
                                recognizedWords = recognizedWords,
                                isListeningMicrophone = isListeningMic,
                                onMicClick = {
                                    if (isListeningMic) {
                                        sttManager.stopListening()
                                        isListeningMic = false
                                    } else {
                                        sttManager.startListening()
                                        isListeningMic = true
                                    }
                                },
                                onClearClick = {
                                    recognizedWords = emptyList()
                                    signRecognizer.reset()
                                },
                                onPreviewViewCreated = { previewView ->
                                    cameraController = CameraController(
                                        context = this@MainActivity,
                                        lifecycleOwner = this@MainActivity,
                                        onFrameLandmarks = { landmarks ->
                                            signRecognizer.processLandmarkFrame(landmarks)
                                        }
                                    )
                                    cameraController?.bindCamera(previewView)
                                }
                            )

                            Screen.Settings -> SettingsScreen(
                                autoSpeakEnabled = autoSpeakEnabled,
                                onAutoSpeakChange = { autoSpeakEnabled = it },
                                communityOptInEnabled = communityOptInEnabled,
                                onCommunityOptInChange = { communityOptInEnabled = it },
                                customSignsCount = customSignsCount,
                                onAddCustomSignClick = { currentScreen = Screen.AddCustomSign },
                                onExportPackageClick = {
                                    val jsonPkg = signRecognizer.customMatcher.exportPackageJson()
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Özel işaret paketi dışa aktarıldı (${jsonPkg.length} bayt).",
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                onImportPackageClick = {
                                    val imported = signRecognizer.customMatcher.importPackageJson("{\"signs\":[]}")
                                    customSignsCount = signRecognizer.customMatcher.getCustomSignsCount()
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Paket içe aktarıldı. Toplam özel işaret: $customSignsCount",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )

                            Screen.AddCustomSign -> AddCustomSignScreen(
                                onBackClick = { currentScreen = Screen.Settings },
                                onSaveCustomSign = { label, frames ->
                                    val sample = CustomSignSample(label, frames)
                                    signRecognizer.customMatcher.addCustomSign(sample)
                                    customSignsCount = signRecognizer.customMatcher.getCustomSignsCount()
                                    Toast.makeText(
                                        this@MainActivity,
                                        "'$label' kişisel sözlüğe eklendi.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    currentScreen = Screen.Settings
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun checkPermissions() {
        val neededPermissions = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            neededPermissions.add(Manifest.permission.CAMERA)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            neededPermissions.add(Manifest.permission.RECORD_AUDIO)
        }

        if (neededPermissions.isNotEmpty()) {
            requestPermissionLauncher.launch(neededPermissions.toTypedArray())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsManager.shutdown()
        sttManager.destroy()
        cameraController?.shutdown()
    }
}
