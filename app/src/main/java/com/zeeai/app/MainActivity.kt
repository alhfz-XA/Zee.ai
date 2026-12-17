package com.zeeai.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.zeeai.app.control.ActionExecutor
import com.zeeai.app.data.AiChatRequest
import com.zeeai.app.data.AiModelOption
import com.zeeai.app.data.ChatHistoryItem
import com.zeeai.app.data.ChatMessage
import com.zeeai.app.data.FirebaseAiClient
import com.zeeai.app.data.MemoryRepository
import com.zeeai.app.data.PreferencesRepository
import com.zeeai.app.data.SavedMemory
import com.zeeai.app.data.UserSettings
import com.zeeai.app.service.ZeeOverlayService
import com.zeeai.app.ui.screens.ChatScreen
import com.zeeai.app.ui.screens.LoginScreen
import com.zeeai.app.ui.screens.SettingsScreen
import com.zeeai.app.ui.theme.ZeeTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { startOverlayServiceIfPermitted() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        val prefsRepo = PreferencesRepository(applicationContext)
        val aiClient = FirebaseAiClient(auth)
        val memoryRepo = MemoryRepository()

        setContent {
            val settings by prefsRepo.settingsFlow.collectAsState(initial = UserSettings())
            val scope = rememberCoroutineScope()
            val navController = rememberNavController()

            var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }
            var loginLoading by remember { mutableStateOf(false) }
            var loginError by remember { mutableStateOf<String?>(null) }

            var availableModels by remember { mutableStateOf<List<AiModelOption>>(emptyList()) }
            var savedMemories by remember { mutableStateOf<List<SavedMemory>>(emptyList()) }
            var isSending by remember { mutableStateOf(false) }

            val messages = remember {
                mutableStateListOf(
                    ChatMessage(
                        id = "welcome",
                        isUser = false,
                        text = "Hai! Selamat datang di Zee.ai. Ada yang bisa saya bantu hari ini?"
                    )
                )
            }

            // Fetch dynamic models & start always-on bubble once logged in
            LaunchedEffect(isLoggedIn) {
                if (isLoggedIn) {
                    requestRuntimePermissions()
                    runCatching {
                        val models = aiClient.fetchAvailableModels()
                        availableModels = models
                        if (settings.selectedModelId.isEmpty() && models.isNotEmpty()) {
                            prefsRepo.setModel(models.first().id, models.first().displayName)
                        }
                    }
                }
            }

            ZeeTheme(themeMode = settings.themeMode) {
                NavHost(
                    navController = navController,
                    startDestination = if (isLoggedIn) "chat" else "login"
                ) {
                    composable("login") {
                        LoginScreen(
                            isLoading = loginLoading,
                            errorMessage = loginError,
                            onGoogleLoginClick = {
                                scope.launch {
                                    loginLoading = true
                                    loginError = null
                                    try {
                                        signInWithGoogle(auth)
                                        isLoggedIn = true
                                        navController.navigate("chat") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    } catch (e: Exception) {
                                        loginError = e.localizedMessage ?: "Login gagal"
                                    } finally {
                                        loginLoading = false
                                    }
                                }
                            }
                        )
                    }

                    composable("chat") {
                        ChatScreen(
                            messages = messages,
                            currentModelName = settings.selectedModelName,
                            isSending = isSending,
                            onOpenSettings = { navController.navigate("settings") },
                            onNewChat = {
                                messages.clear()
                                messages.add(
                                    ChatMessage(
                                        id = UUID.randomUUID().toString(),
                                        isUser = false,
                                        text = "Hai! Selamat datang di Zee.ai. Ada yang bisa saya bantu hari ini?"
                                    )
                                )
                            },
                            onMicClick = { startOverlayServiceIfPermitted() },
                            onPlusClick = { /* Extend for file/image picker if desired */ },
                            onSendMessage = { text ->
                                messages.add(ChatMessage(UUID.randomUUID().toString(), true, text))
                                scope.launch {
                                    isSending = true
                                    try {
                                        val history = messages.takeLast(12).map {
                                            ChatHistoryItem(if (it.isUser) "user" else "model", it.text)
                                        }
                                        val memories = if (settings.memoryEnabled) {
                                            memoryRepo.getMemories().map { it.fact }
                                        } else emptyList()

                                        val response = aiClient.sendChat(
                                            AiChatRequest(
                                                message = text,
                                                modelId = settings.selectedModelId,
                                                speakingStyle = settings.speakingStyle,
                                                history = history,
                                                memories = memories,
                                                saveMemoryEnabled = settings.memoryEnabled
                                            )
                                        )

                                        messages.add(
                                            ChatMessage(
                                                id = UUID.randomUUID().toString(),
                                                isUser = false,
                                                text = response.reply
                                            )
                                        )

                                        if (settings.memoryEnabled && response.newMemories.isNotEmpty()) {
                                            memoryRepo.saveMemories(response.newMemories)
                                        }

                                        // BYPASS DIRECT phone control execution
                                        ActionExecutor.executeDirect(applicationContext, response.action)
                                    } catch (e: Exception) {
                                        messages.add(
                                            ChatMessage(
                                                id = UUID.randomUUID().toString(),
                                                isUser = false,
                                                text = "Maaf, terjadi kendala koneksi: ${e.localizedMessage}"
                                            )
                                        )
                                    } finally {
                                        isSending = false
                                    }
                                }
                            }
                        )
                    }

                    composable("settings") {
                        SettingsScreen(
                            settings = settings,
                            availableModels = availableModels,
                            savedMemories = savedMemories,
                            onBack = { navController.popBackStack() },
                            onSelectModel = { model ->
                                scope.launch { prefsRepo.setModel(model.id, model.displayName) }
                            },
                            onSelectSpeakingStyle = { style ->
                                scope.launch { prefsRepo.setSpeakingStyle(style) }
                            },
                            onSelectAppearance = { style ->
                                scope.launch { prefsRepo.setAppearanceStyle(style) }
                            },
                            onToggleMemory = { enabled ->
                                scope.launch { prefsRepo.setMemoryEnabled(enabled) }
                            },
                            onLoadMemories = {
                                scope.launch { savedMemories = memoryRepo.getMemories() }
                            },
                            onDeleteMemory = { id ->
                                scope.launch {
                                    memoryRepo.deleteMemory(id)
                                    savedMemories = memoryRepo.getMemories()
                                }
                            },
                            onThemeModeChange = { mode ->
                                scope.launch { prefsRepo.setThemeMode(mode) }
                            },
                            onLogout = {
                                auth.signOut()
                                stopService(Intent(this@MainActivity, ZeeOverlayService::class.java))
                                isLoggedIn = false
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    private suspend fun signInWithGoogle(auth: FirebaseAuth) {
        val credentialManager = CredentialManager.create(this)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val result = credentialManager.getCredential(this, request)
        val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
        val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
        auth.signInWithCredential(firebaseCred).await()
    }

    private fun requestRuntimePermissions() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(perms.toTypedArray())

        if (!Settings.canDrawOverlays(this)) {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
        }
    }

    private fun startOverlayServiceIfPermitted() {
        if (Settings.canDrawOverlays(this)) {
            val intent = Intent(this, ZeeOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }
    }
}
