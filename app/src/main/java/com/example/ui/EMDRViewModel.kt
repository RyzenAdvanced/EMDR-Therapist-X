package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.ui.graphics.Color
import com.example.audio.ASMRSoundType
import com.example.audio.AudioEngine
import com.example.db.EMDRRepository
import com.example.db.SessionLog
import com.example.db.UserProfile
import com.example.ui.theme.EMDRStylesList
import com.example.ui.theme.EMDRThemeStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class EMDRState(
    val isRunning: Boolean = false,
    val speedDurationMs: Int = 1500, // Duration for a half-sweep (left to right)
    val styleIndex: Int = 0,         // Selected index from 20 EMDRStylesList
    val soundType: ASMRSoundType = ASMRSoundType.BINAURAL_BEAT,
    val asmrVisualsEnabled: Boolean = true,
    val beepSoundEnabled: Boolean = true,
    
    // Multi-language and NLP Goal settings
    val selectedLanguage: EMDRLanguage = EMDRLanguage.ENGLISH,
    val selectedGoal: EMDRGoal = EMDRGoal.ANXIETY_RELIEF,
    
    // Profiles
    val activeProfile: UserProfile? = null,
    val availableProfiles: List<UserProfile> = emptyList(),
    val isFirstTimeUser: Boolean = true,
    val tokenInputError: String? = null,
    
    // Active session details
    val sessionStartTime: Long = 0L,
    val sessionDurationSeconds: Int = 0,
    val activeLogs: List<SessionLog> = emptyList(),
    
    // SUDs Protocol tracking (Subjective Units of Disturbance)
    val showSudsPrompt: Boolean = false,
    val currentStep: SudsStep = SudsStep.NONE,
    val preSudsValue: Int = 5,
    val postSudsValue: Int = 5
)

enum class SudsStep {
    NONE,
    PRE_SESSION,    // Ask distress level (0-10) before starting
    READY_TO_START, // Explain how to focus
    ACTIVE_SESSION, // Running therapy
    POST_SESSION    // Ask distress level (0-10) after ending
}

class EMDRViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EMDRRepository(application)
    private val audioEngine = AudioEngine()
    
    private val _uiState = MutableStateFlow(EMDRState())
    val uiState: StateFlow<EMDRState> = _uiState.asStateFlow()
    
    private var timerJob: Job? = null
    
    val currentStyle: EMDRThemeStyle
        get() = EMDRStylesList[uiState.value.styleIndex]

    init {
        // Load profiles from local DB
        viewModelScope.launch {
            repository.getAllProfiles().collect { profiles ->
                _uiState.update { 
                    it.copy(
                        availableProfiles = profiles,
                        isFirstTimeUser = profiles.isEmpty()
                    ) 
                }
            }
        }
    }
    
    // Update continuous audio panning position in real-time
    fun updateAudioPan(pan: Float) {
        audioEngine.currentPan = pan
    }

    // Play discrete end-of-sweep binaural sound
    fun playBeep(isRightSide: Boolean) {
        if (uiState.value.beepSoundEnabled) {
            if (isRightSide) {
                audioEngine.playBeep(0.1f, 1.0f) // Soft left, full right
            } else {
                audioEngine.playBeep(1.0f, 0.1f) // Full left, soft right
            }
        }
    }

    // Onboarding Actions
    fun createProfile(name: String) {
        viewModelScope.launch {
            val uniqueToken = "EMDR-${UUID.randomUUID().toString().substring(0, 4).uppercase()}-${UUID.randomUUID().toString().substring(0, 4).uppercase()}"
            val newProfile = UserProfile(
                token = uniqueToken,
                name = name.ifBlank { "User" }
            )
            repository.saveProfile(newProfile)
            selectProfile(uniqueToken)
        }
    }

    fun restoreProfile(token: String) {
        viewModelScope.launch {
            val formattedToken = token.trim().uppercase()
            val profile = repository.getProfileByToken(formattedToken)
            if (profile != null) {
                _uiState.update { it.copy(tokenInputError = null) }
                selectProfile(formattedToken)
            } else {
                _uiState.update { it.copy(tokenInputError = "Token not found. Please verify and retry.") }
            }
        }
    }

    fun selectProfile(token: String) {
        viewModelScope.launch {
            val profile = repository.getProfileByToken(token) ?: return@launch
            
            // Collect logs for this user profile
            launch {
                repository.getLogsForUser(token).collect { logs ->
                    _uiState.update { it.copy(activeLogs = logs) }
                }
            }
            
            _uiState.update {
                it.copy(
                    activeProfile = profile,
                    speedDurationMs = profile.speedPreference,
                    styleIndex = profile.styleIndex,
                    soundType = ASMRSoundType.valueOf(profile.soundType),
                    beepSoundEnabled = profile.beepSoundEnabled,
                    asmrVisualsEnabled = profile.asmrVisualsEnabled,
                    isFirstTimeUser = false
                )
            }
            
            // Sync current active audio settings
            if (uiState.value.isRunning) {
                audioEngine.startContinuousSound(uiState.value.soundType)
            }
        }
    }

    fun logoutProfile() {
        audioEngine.stopContinuousSound()
        _uiState.update {
            it.copy(
                activeProfile = null,
                isRunning = false,
                currentStep = SudsStep.NONE,
                showSudsPrompt = false
            )
        }
    }

    // SUDs protocol step progression
    fun startSudsFlow() {
        _uiState.update {
            it.copy(
                showSudsPrompt = true,
                currentStep = SudsStep.PRE_SESSION
            )
        }
    }

    fun setPreSuds(value: Int) {
        _uiState.update { it.copy(preSudsValue = value) }
    }

    fun setPostSuds(value: Int) {
        _uiState.update { it.copy(postSudsValue = value) }
    }

    fun proceedToReadyToStart() {
        _uiState.update { it.copy(currentStep = SudsStep.READY_TO_START) }
    }

    fun startEmdrTherapy() {
        _uiState.update {
            it.copy(
                isRunning = true,
                currentStep = SudsStep.ACTIVE_SESSION,
                sessionStartTime = System.currentTimeMillis(),
                sessionDurationSeconds = 0,
                showSudsPrompt = false
            )
        }
        
        // Start continuous sound
        audioEngine.startContinuousSound(uiState.value.soundType)
        
        // Start duration timer
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (uiState.value.isRunning) {
                delay(1000)
                _uiState.update { it.copy(sessionDurationSeconds = it.sessionDurationSeconds + 1) }
            }
        }
    }

    fun stopEmdrTherapy() {
        timerJob?.cancel()
        timerJob = null
        audioEngine.stopContinuousSound()
        
        _uiState.update {
            it.copy(
                isRunning = false,
                showSudsPrompt = true,
                currentStep = SudsStep.POST_SESSION
            )
        }
    }

    fun saveSessionLog() {
        val activeToken = uiState.value.activeProfile?.token ?: "GUEST"
        val pre = uiState.value.preSudsValue
        val post = uiState.value.postSudsValue
        val duration = uiState.value.sessionDurationSeconds
        val style = currentStyle.name
        
        viewModelScope.launch {
            repository.insertLog(
                SessionLog(
                    userToken = activeToken,
                    durationSeconds = duration,
                    preSuds = pre,
                    postSuds = post,
                    styleName = style
                )
            )
            
            _uiState.update {
                it.copy(
                    showSudsPrompt = false,
                    currentStep = SudsStep.NONE
                )
            }
        }
    }

    fun cancelSudsFlow() {
        timerJob?.cancel()
        timerJob = null
        audioEngine.stopContinuousSound()
        _uiState.update {
            it.copy(
                isRunning = false,
                showSudsPrompt = false,
                currentStep = SudsStep.NONE
            )
        }
    }

    fun clearHistory() {
        val activeToken = uiState.value.activeProfile?.token ?: return
        viewModelScope.launch {
            repository.clearLogsForUser(activeToken)
        }
    }

    // Set active localization language
    fun setLanguage(language: EMDRLanguage) {
        _uiState.update { it.copy(selectedLanguage = language) }
    }

    // Set therapy goal and apply tailored preset configurations (NLP element)
    fun setGoal(goal: EMDRGoal) {
        _uiState.update { state ->
            val updatedState = state.copy(selectedGoal = goal)
            when (goal) {
                EMDRGoal.TRAUMA_PTSD -> updatedState.copy(
                    speedDurationMs = 1800,
                    soundType = ASMRSoundType.BINAURAL_BEAT
                )
                EMDRGoal.ANXIETY_RELIEF -> updatedState.copy(
                    speedDurationMs = 1400,
                    soundType = ASMRSoundType.BINAURAL_BEAT
                )
                EMDRGoal.STRESS_DESENSITIZATION -> updatedState.copy(
                    speedDurationMs = 1600,
                    soundType = ASMRSoundType.OCEAN_TIDES
                )
                EMDRGoal.PANIC_PHOBIA -> updatedState.copy(
                    speedDurationMs = 1100,
                    soundType = ASMRSoundType.BINAURAL_BEAT
                )
                EMDRGoal.SLEEP_PREP -> updatedState.copy(
                    speedDurationMs = 2600,
                    soundType = ASMRSoundType.SOFT_RAIN
                )
                EMDRGoal.SELF_ESTEEM -> updatedState.copy(
                    speedDurationMs = 1500,
                    soundType = ASMRSoundType.BINAURAL_BEAT
                )
                EMDRGoal.VISION_REPAIR -> updatedState.copy(
                    speedDurationMs = 2200,
                    soundType = ASMRSoundType.OCEAN_TIDES
                )
                EMDRGoal.CBT_COACH -> updatedState.copy(
                    speedDurationMs = 1700,
                    soundType = ASMRSoundType.BINAURAL_BEAT
                )
            }
        }
        
        // Update active audio configuration immediately if therapy is running
        if (uiState.value.isRunning) {
            audioEngine.startContinuousSound(uiState.value.soundType)
        }
        
        savePreferencesToDb()
    }

    // Speed Preference
    fun setSpeed(durationMs: Int) {
        _uiState.update { it.copy(speedDurationMs = durationMs) }
        savePreferencesToDb()
    }

    // Toggle Beep sound at borders
    fun toggleBeep() {
        _uiState.update { it.copy(beepSoundEnabled = !it.beepSoundEnabled) }
        savePreferencesToDb()
    }

    // Sound Selection (None, Binaural, Ocean, Rain)
    fun setSoundType(type: ASMRSoundType) {
        _uiState.update { it.copy(soundType = type) }
        if (uiState.value.isRunning) {
            audioEngine.startContinuousSound(type)
        } else {
            audioEngine.stopContinuousSound()
        }
        savePreferencesToDb()
    }

    // Visuals Toggles
    fun toggleVisuals() {
        _uiState.update { it.copy(asmrVisualsEnabled = !it.asmrVisualsEnabled) }
        savePreferencesToDb()
    }

    // Choose Theme style from the 20 styles
    fun selectStyle(index: Int) {
        _uiState.update { it.copy(styleIndex = index) }
        savePreferencesToDb()
    }

    private fun savePreferencesToDb() {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch {
            val updated = profile.copy(
                speedPreference = uiState.value.speedDurationMs,
                soundType = uiState.value.soundType.name,
                styleIndex = uiState.value.styleIndex,
                beepSoundEnabled = uiState.value.beepSoundEnabled,
                asmrVisualsEnabled = uiState.value.asmrVisualsEnabled
            )
            repository.saveProfile(updated)
            _uiState.update { it.copy(activeProfile = updated) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stopContinuousSound()
    }
}
