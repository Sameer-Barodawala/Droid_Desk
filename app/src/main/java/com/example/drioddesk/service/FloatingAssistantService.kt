package com.example.drioddesk.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Observer
import com.example.drioddesk.MainActivity
import com.example.drioddesk.R
import com.example.drioddesk.ai.PetAIBrain
import com.example.drioddesk.utils.helpers.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class FloatingAssistantService : Service() {

    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private var petImageView: ImageView? = null
    private var petEmojiView: android.widget.TextView? = null
    private var micImageView: ImageView? = null

    private var dismissView: ImageView? = null
    
    private var sttManager: com.example.drioddesk.voice.SpeechToTextManager? = null
    private var ttsManager: com.example.drioddesk.voice.TextToSpeechManager? = null
    private var petAIBrain: PetAIBrain? = null
    
    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    private var initialX: Int = 0
    private var initialY: Int = 0
    private var initialTouchX: Float = 0f
    private var initialTouchY: Float = 0f

    override fun onCreate() {
        super.onCreate()

        // Start as foreground service
        startForeground(Constants.NOTIFICATION_ASSISTANT, createNotification())

        // Initialize floating window
        initializeFloatingView()
        
        // Initialize dismiss target
        initializeDismissView()

        // Initialize Voice AI
        sttManager = com.example.drioddesk.voice.SpeechToTextManager(this)
        ttsManager = com.example.drioddesk.voice.TextToSpeechManager(this)
        petAIBrain = PetAIBrain.getInstance(this)

        sttManager?.spokenText?.observeForever(Observer { text ->
            if (!text.isNullOrEmpty()) {
                Log.d("VoiceAssistant", "Heard: $text")
                serviceScope.launch {
                    val response = petAIBrain?.processUserInput(text)
                    if (response != null) {
                        ttsManager?.speak(response.message)
                        updatePetMood(response.mood)
                    } else {
                        ttsManager?.speak("I heard you, but I'm thinking right now.")
                    }
                }
            }
        })

        sttManager?.isListening?.observeForever(Observer { listening ->
            val alphaValue = if (listening) 0.5f else 1.0f
            petImageView?.alpha = alphaValue
            petEmojiView?.alpha = alphaValue
        })
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun initializeFloatingView() {
        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_assistant, null)
        petImageView = floatingView?.findViewById(R.id.pet_image)
        petEmojiView = floatingView?.findViewById(R.id.pet_emoji)
        micImageView = floatingView?.findViewById(R.id.mic_button)

        // Set up window manager parameters
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        // Initial position - top right corner
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 0
        params.y = 100

        // Add view to window manager
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager?.addView(floatingView, params)

        // Set up touch listener for dragging
        setupTouchListener(params)

        // Set up click listener
        setupClickListener()

        // Apply custom pet if one is selected
        updatePetMood(Constants.MOOD_HAPPY)
    }

    private fun initializeDismissView() {
        dismissView = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
            setPadding(40, 40, 40, 40)
            visibility = View.GONE
        }

        val dismissParams = WindowManager.LayoutParams(
            250, // width
            250, // height
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = 150 // 150 pixels from bottom
        }

        windowManager?.addView(dismissView, dismissParams)
    }

    private fun isOverDismissTarget(rawX: Float, rawY: Float): Boolean {
        val metrics = resources.displayMetrics
        val screenHeight = metrics.heightPixels
        val screenWidth = metrics.widthPixels

        // If touch is in the bottom 15% and center 30%
        val isAtBottom = rawY > (screenHeight - 350)
        val isAtCenter = rawX > (screenWidth * 0.3) && rawX < (screenWidth * 0.7)
        return isAtBottom && isAtCenter
    }

    private fun setupTouchListener(params: WindowManager.LayoutParams) {
        floatingView?.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    
                    dismissView?.visibility = View.VISIBLE
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(floatingView, params)
                    
                    if (isOverDismissTarget(event.rawX, event.rawY)) {
                        dismissView?.alpha = 0.5f
                        dismissView?.scaleX = 1.2f
                        dismissView?.scaleY = 1.2f
                    } else {
                        dismissView?.alpha = 1.0f
                        dismissView?.scaleX = 1.0f
                        dismissView?.scaleY = 1.0f
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    dismissView?.visibility = View.GONE
                    
                    if (isOverDismissTarget(event.rawX, event.rawY)) {
                        stopSelf()
                        return@setOnTouchListener true
                    }

                    // Check if it was a click (not a drag)
                    val deltaX = event.rawX - initialTouchX
                    val deltaY = event.rawY - initialTouchY
                    if (Math.abs(deltaX) < 10 && Math.abs(deltaY) < 10) {
                        view.performClick()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun setupClickListener() {
        floatingView?.setOnClickListener {
            // Open main app when pet is clicked
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
        }

        floatingView?.setOnLongClickListener {
            if (sttManager?.isListening?.value != true) {
                ttsManager?.speak("Listening")
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    sttManager?.startListening()
                }, 800)
            } else {
                sttManager?.stopListening()
            }
            true
        }

        micImageView?.setOnClickListener {
            if (sttManager?.isListening?.value != true) {
                ttsManager?.speak("Listening")
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    sttManager?.startListening()
                }, 800)
            } else {
                sttManager?.stopListening()
            }
        }
    }

    fun updatePetMood(mood: String) {
        val prefs = com.example.drioddesk.data.local.preferences.PreferencesManager(this)
        
        // 1. Check if user drew a custom pet
        val customPetPath = prefs.getString("pet_drawing_path", null)
        val legacyCustomPet = prefs.getString("selected_custom_pet", null)
        
        val validCustomPath = if (!customPetPath.isNullOrEmpty() && java.io.File(customPetPath).exists()) customPetPath
                              else if (!legacyCustomPet.isNullOrEmpty() && java.io.File(legacyCustomPet).exists()) legacyCustomPet
                              else null

        if (validCustomPath != null) {
            val bitmap = android.graphics.BitmapFactory.decodeFile(validCustomPath)
            petImageView?.setImageBitmap(bitmap)
            petImageView?.visibility = View.VISIBLE
            petEmojiView?.visibility = View.GONE
            return
        }

        // 2. Otherwise use the selected emoji
        val emoji = prefs.getString("pet_model_emoji", "🐶")
        petEmojiView?.text = emoji
        petEmojiView?.visibility = View.VISIBLE
        petImageView?.visibility = View.GONE
    }

    private fun createNotification(): Notification {
        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.CHANNEL_ASSISTANT,
                "Assistant Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps your floating assistant active"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent to open app
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        return NotificationCompat.Builder(this, Constants.CHANNEL_ASSISTANT)
            .setContentTitle("Droid Desk Assistant")
            .setContentText("Your assistant is active")
            .setSmallIcon(R.drawable.ic_pet_happy)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        // Remove floating view when service is destroyed
        if (floatingView != null) {
            windowManager?.removeView(floatingView)
        }
        if (dismissView != null) {
            windowManager?.removeView(dismissView)
        }
        sttManager?.destroy()
        ttsManager?.shutdown()
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, FloatingAssistantService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingAssistantService::class.java)
            context.stopService(intent)
        }
    }
}