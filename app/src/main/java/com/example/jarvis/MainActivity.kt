package com.example.jarvis

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import java.util.UUID

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tvStatus: TextView
    private lateinit var tvReply: TextView
    private lateinit var etCommand: EditText
    private lateinit var btnSend: Button

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvReply = findViewById(R.id.tvReply)
        etCommand = findViewById(R.id.etCommand)
        btnSend = findViewById(R.id.btnSend)

        tts = TextToSpeech(this, this)

        btnSend.setOnClickListener {
            val input = etCommand.text.toString().trim()
            if (input.isNotEmpty()) {
                handleCommand(input)
                etCommand.text.clear()
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val arLocale = Locale("ar")
            val res = tts?.setLanguage(arLocale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.getDefault()
            }

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    runOnUiThread {
                        tvStatus.text = "JARVIS يتحدث الآن..."
                    }
                }

                override fun onDone(utteranceId: String?) {
                    runOnUiThread {
                        tvStatus.text = "جاهز للأمر التالي"
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    runOnUiThread {
                        tvStatus.text = "حدث خطأ أثناء النطق"
                    }
                }
            })

            isTtsReady = true
            speakAndWrite("أهلاً بك، نظام JARVIS جاهز للعمل.")
        } else {
            isTtsReady = false
            tvReply.text = "أهلاً بك، تعذر تشغيل محرك النطق الصوتي على هذا الجهاز."
        }
    }

    private fun handleCommand(command: String) {
        val lower = command.lowercase(Locale.ROOT)

        when {
            lower.contains("صوت") || lower.contains("ارفع الصوت") -> {
                setVolume(increase = true)
                speakAndWrite("تم رفع مستوى الصوت على الهاتف.")
            }

            lower.contains("اخفض الصوت") || lower.contains("وطي الصوت") -> {
                setVolume(increase = false)
                speakAndWrite("تم خفض مستوى الصوت على الهاتف.")
            }

            lower.contains("إعدادات") || lower.contains("اعدادات") -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                speakAndWrite("جاري فتح إعدادات الهاتف.")
            }

            lower.contains("أخبار") || lower.contains("اخبار") -> {
                val newsSummary = fetchWorldNewsPlaceholder()
                speakAndWrite(newsSummary)
            }

            lower.contains("إيميل") || lower.contains("ايميل") || lower.contains("بريد") -> {
                val mailSummary = fetchLatestEmailPlaceholder()
                speakAndWrite(mailSummary)
            }

            else -> {
                speakAndWrite("تم استلام أمرك: $command. يمكنك إضافة مهارة جديدة لمعالجته محلياً.")
            }
        }
    }

    private fun setVolume(increase: Boolean) {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val direction = if (increase) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
        audioManager.adjustStreamVolume(AudioManager.STREAM_RING, direction, AudioManager.FLAG_SHOW_UI)
    }

    private fun fetchWorldNewsPlaceholder(): String {
        return "لجلب آخر الأخبار العالمية وقت الطلب، اربط هذه الدالة بمصدر أخبار أو خلاصة RSS عبر الإنترنت."
    }

    private fun fetchLatestEmailPlaceholder(): String {
        return "لعرض آخر إيميل وصلك، اربط هذه الدالة بصلاحية قراءة البريد أو إشعارات البريد بعد تفعيل الأذونات."
    }

    private fun speakAndWrite(text: String) {
        tvReply.text = text
        if (isTtsReady) {
            val utteranceId = UUID.randomUUID().toString()
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
