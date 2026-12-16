package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.HunterArchetype
import com.example.firebase.HunterBadgeProfile
import com.example.firebase.HunterQuizRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HunterQuizViewModel(
    private val repository: HunterQuizRepository,
    currentUserId: String
) : ViewModel() {

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    val badgesState: StateFlow<CloudStreamState<List<HunterBadgeProfile>>> =
        repository.observeUserBadges(currentUserId)
            .map<List<HunterBadgeProfile>, CloudStreamState<List<HunterBadgeProfile>>> {
                CloudStreamState.Success(it)
            }
            .catch { error ->
                val rootError = unwrapFirestoreErrorOrThrow(error)
                Log.w(TAG, "Error observing hunter badges", rootError)
                emit(CloudStreamState.Error(rootError.localizedMessage ?: "Failed to load badges"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudStreamState.Loading
            )

    val equippedBadge: StateFlow<HunterBadgeProfile?> = badgesState
        .map { state ->
            when (state) {
                is CloudStreamState.Success ->
                    state.data.firstOrNull { it.equipped } ?: state.data.firstOrNull()
                else -> null
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    fun saveQuizArchetype(
        archetype: HunterArchetype,
        successMessage: String
    ) {
        if (_isSaving.value) return
        _isSaving.value = true
        viewModelScope.launch {
            repository.saveQuizResult(archetype)
                .onSuccess {
                    _actionMessage.value = successMessage
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to save quiz badge"
                }
            _isSaving.value = false
        }
    }

    fun equipBadge(
        badgeId: String,
        successMessage: String
    ) {
        if (_isSaving.value) return
        _isSaving.value = true
        viewModelScope.launch {
            repository.equipBadge(badgeId)
                .onSuccess {
                    _actionMessage.value = successMessage
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to equip badge"
                }
            _isSaving.value = false
        }
    }

    fun deleteBadge(
        badgeId: String,
        successMessage: String
    ) {
        if (_isSaving.value) return
        _isSaving.value = true
        viewModelScope.launch {
            repository.deleteBadge(badgeId)
                .onSuccess {
                    _actionMessage.value = successMessage
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to delete badge"
                }
            _isSaving.value = false
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    private fun unwrapFirestoreErrorOrThrow(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }

    private companion object {
        const val TAG = "HunterQuizVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
