package com.zeeai.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.zeeai.app.control.ActionExecutor
import com.zeeai.app.data.AiChatRequest
import com.zeeai.app.data.FirebaseAiClient
import com.zeeai.app.data.MemoryRepository
import com.zeeai.app.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

class ZeeOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayRoot: LinearLayout
    private lateinit var transcriptTextView: TextView
    private lateinit var dismissZoneView: TextView
    private lateinit var overlayParams: WindowManager.LayoutParams
    private lateinit var dismissParams: WindowManager.LayoutParams

    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var prefsRepo: PreferencesRepository
    private val aiClient = FirebaseAiClient()
    private val memoryRepo = MemoryRepository()

    override fun onCreate() {
        super.onCreate()
        prefsRepo = PreferencesRepository(applicationContext)
        startForegroundNotification()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        setupDismissZone()
        setupFloatingOverlay()
        setupSpeechRecognizer()
    }

    private fun startForegroundNotification() {
        val channelId = "zee_overlay_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Zee.ai Standby",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("ZEEE.AI")
            .setContentText("Standby aktif")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()

        startForeground(1001, notification)
    }

    private fun dp(value: Float): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics
    ).toInt()

    private fun setupDismissZone() {
        dismissZoneView = TextView(this).apply {
            text = "X"
            setTextColor(Color.WHITE)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#CC222222"))
            }
            visibility = View.GONE
        }

        dismissParams = WindowManager.LayoutParams(
            dp(54f),
            dp(54f),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = dp(42f)
        }
        windowManager.addView(dismissZoneView, dismissParams)
    }

    private fun setupFloatingOverlay() {
        overlayRoot = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4f), dp(4f), dp(4f), dp(4f))
        }

        // Element 1: Small white floating circle avatar with black "Z"
        val avatarView = TextView(this).apply {
            text = "Z"
            setTextColor(Color.BLACK)
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            elevation = dp(8f).toFloat()
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
            }
            layoutParams = LinearLayout.LayoutParams(dp(48f), dp(48f))
        }

        // Element 2: Connected small white floating rectangular bubble
        transcriptTextView = TextView(this).apply {
            text = "teks obrolan live/suara/langsung akan ditampilkan di sini"
            setTextColor(Color.BLACK)
            textSize = 13f
            maxWidth = dp(240f)
            elevation = dp(8f).toFloat()
            setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18f).toFloat()
                setColor(Color.WHITE)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(8f)
            }
        }

        overlayRoot.addView(avatarView)
        overlayRoot.addView(transcriptTextView)

        overlayParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20f)
            y = dp(240f)
        }

        attachDragAndTapListener(overlayRoot)
        windowManager.addView(overlayRoot, overlayParams)
    }

    private fun attachDragAndTapListener(view: View) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        view.setOnTouchListener { _, event ->
            val metrics = resources.displayMetrics
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = overlayParams.x
                    initialY = overlayParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) {
                        moved = true
                        dismissZoneView.visibility = View.VISIBLE
                    }
                    overlayParams.x = initialX + dx
                    overlayParams.y = initialY + dy
                    windowManager.updateViewLayout(overlayRoot, overlayParams)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    dismissZoneView.visibility = View.GONE
                    if (!moved) {
                        toggleVoiceListening()
                    } else {
                        // Check if dropped in center-bottom dismiss target
                        val inCenterX = event.rawX in (metrics.widthPixels * 0.30f)..(metrics.widthPixels * 0.70f)
                        val inBottomY = event.rawY >= metrics.heightPixels * 0.80f
                        if (inCenterX && inBottomY) {
                            stopSelf()
                        }
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun setupSpeechRecognizer() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) return
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    transcriptTextView.text = "Mendengarkan..."
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val text = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!text.isNullOrBlank()) {
                        transcriptTextView.text = text
                    }
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        transcriptTextView.text = spoken
                        processVoiceCommand(spoken)
                    }
                }
                override fun onError(error: Int) {
                    isListening = false
                    transcriptTextView.text = "Ketuk Z untuk mulai bicara"
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }

    private fun toggleVoiceListening() {
        if (isListening) {
            speechRecognizer?.stopListening()
            isListening = false
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            speechRecognizer?.startListening(intent)
            isListening = true
        }
    }

    private fun processVoiceCommand(text: String) {
        serviceScope.launch {
            try {
                val settings = prefsRepo.settingsFlow.first()
                val memories = if (settings.memoryEnabled) {
                    memoryRepo.getMemories().map { it.fact }
                } else emptyList()

                val response = aiClient.sendChat(
                    AiChatRequest(
                        message = text,
                        modelId = settings.selectedModelId,
                        speakingStyle = settings.speakingStyle,
                        history = emptyList(),
                        memories = memories,
                        saveMemoryEnabled = settings.memoryEnabled
                    )
                )
                transcriptTextView.text = response.reply
                if (settings.memoryEnabled && response.newMemories.isNotEmpty()) {
                    memoryRepo.saveMemories(response.newMemories)
                }
                // BYPASS DIRECT execution
                ActionExecutor.executeDirect(applicationContext, response.action)
            } catch (e: Exception) {
                transcriptTextView.text = "Gagal memproses: ${e.localizedMessage}"
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        speechRecognizer?.destroy()
        runCatching { windowManager.removeView(overlayRoot) }
        runCatching { windowManager.removeView(dismissZoneView) }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
