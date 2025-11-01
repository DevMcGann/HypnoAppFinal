package com.gsoft.hypnosoft

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.gsoft.hypnosoft.data.DataStoreHelper
import com.gsoft.hypnosoft.presentation.edit.HypnosisEditorScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class Phase(
    val intervalSec: Long,
    val durationSeconds: Int?,
    val useFlash: Boolean = true
)


class MainActivity : ComponentActivity() {

    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private var sessionJob: Job? = null
    private var sessionRunning = false
    private var mediaPlayer: MediaPlayer? = null
    private val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    private lateinit var dataStore: DataStoreHelper

    private var selectedAudioUri: Uri? = null

    // Launcher para seleccionar MP3
    private val pickAudioLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            selectedAudioUri = it
            contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cameraId = cameraManager.cameraIdList.firstOrNull()
        dataStore = DataStoreHelper(this)

        setContent {
            MaterialTheme {
                var phases by remember { mutableStateOf<List<Phase>>(listOf(
                    Phase(1,200),
                    Phase(2,200),
                    Phase(3,180),
                    Phase(4,180),
                    Phase(5,200),
                    Phase(10,null, useFlash = false)
                )) }

                HypnosisEditorScreen(
                    phases = phases,
                    onPhasesChange = { phases = it },
                    onSave = { /* Guardar fases si querés */ },
                    onStart = { startSession(phases) },
                    onStop = { stopSession() },
                    onPickAudio = { pickAudioLauncher.launch(arrayOf("audio/*")) }
                )
            }
        }
    }

    private fun startSession(phases: List<Phase>) {
        if (sessionRunning) return
        sessionRunning = true

        // Configurar audio
        mediaPlayer?.release()
        selectedAudioUri?.let {
            mediaPlayer = MediaPlayer.create(this, it)
        } ?: run {
            mediaPlayer = MediaPlayer.create(this, R.raw.binaural) // fallback
        }
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        sessionJob = CoroutineScope(Dispatchers.IO).launch {
            for (phase in phases) {
                if (!sessionRunning) break
                if (phase.durationSeconds == null) {
                    while (sessionRunning) {
                        triggerBeepAndFlash(phase.useFlash)
                        delay(phase.intervalSec * 1000)
                    }
                } else {
                    val phaseEnd = System.currentTimeMillis() + phase.durationSeconds * 1000
                    while (System.currentTimeMillis() < phaseEnd && sessionRunning) {
                        triggerBeepAndFlash(phase.useFlash)
                        delay(phase.intervalSec * 1000)
                    }
                }
            }
        }
    }

    private fun stopSession() {
        sessionRunning = false
        sessionJob?.cancel()
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun triggerBeepAndFlash(useFlash: Boolean) {
        // Beep corto
        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
        // Flash solo si está activado
        if (useFlash) {
            cameraId?.let {
                try {
                    cameraManager.setTorchMode(it, true)
                    Thread.sleep(200) // Flash 50% más corto
                    cameraManager.setTorchMode(it, false)
                } catch (e: CameraAccessException) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopSession()
        toneGen.release()
    }
}
