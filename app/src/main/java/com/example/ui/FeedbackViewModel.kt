package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.FeedbackCategory
import com.example.firebase.FeedbackEntry
import com.example.firebase.FeedbackRepository
import com.example.firebase.FeedbackStatus
import com.example.firebase.FeedbackType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FeedbackViewModel(
    private val repository: FeedbackRepository,
    private val currentUserId: String,
    private val isAdminFeedEnabled: Boolean
) : ViewModel() {

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _lastSubmittedId = MutableStateFlow<String?>(null)
    val lastSubmittedId: StateFlow<String?> = _lastSubmittedId.asStateFlow()

    val userFeedbackState: StateFlow<CloudStreamState<List<FeedbackEntry>>> =
        repository.observeUserFeedback(currentUserId)
            .map<List<FeedbackEntry>, CloudStreamState<List<FeedbackEntry>>> { CloudStreamState.Success(it) }
            .catch { error ->
                val rootError = unwrapFirestoreErrorOrThrow(error)
                Log.w(TAG, "Error observing user feedback", rootError)
                emit(CloudStreamState.Error(rootError.localizedMessage ?: "Failed to load your feedback"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudStreamState.Loading
            )

    val adminFeedbackState: StateFlow<CloudStreamState<List<FeedbackEntry>>> =
        if (isAdminFeedEnabled) {
            repository.observeAllFeedbackForAdmin()
                .map<List<FeedbackEntry>, CloudStreamState<List<FeedbackEntry>>> { CloudStreamState.Success(it) }
                .catch { error ->
                    val rootError = unwrapFirestoreErrorOrThrow(error)
                    Log.w(TAG, "Error observing admin feedback", rootError)
                    emit(CloudStreamState.Error(rootError.localizedMessage ?: "Failed to load feedback queue"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = CloudStreamState.Loading
                )
        } else {
            flowOf<CloudStreamState<List<FeedbackEntry>>>(CloudStreamState.Success(emptyList()))
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = CloudStreamState.Success(emptyList())
                )
        }

    fun submitFeedback(
        authorName: String,
        authorEmail: String,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String,
        successMessage: String
    ) {
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            repository.submitFeedback(
                authorName = authorName,
                authorEmail = authorEmail,
                type = type,
                category = category,
                title = title,
                message = message,
                appVersion = appVersion
            ).onSuccess { id ->
                _lastSubmittedId.value = id
                _actionMessage.value = successMessage
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to submit feedback"
            }
            _isSubmitting.value = false
        }
    }

    fun updateOwnPendingFeedback(
        feedbackId: String,
        type: FeedbackType,
        category: FeedbackCategory,
        title: String,
        message: String,
        appVersion: String,
        successMessage: String
    ) {
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            repository.updateOwnPendingFeedback(
                feedbackId = feedbackId,
                type = type,
                category = category,
                title = title,
                message = message,
                appVersion = appVersion
            ).onSuccess {
                _actionMessage.value = successMessage
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to update feedback"
            }
            _isSubmitting.value = false
        }
    }

    fun reviewFeedbackAsAdmin(
        feedbackId: String,
        status: FeedbackStatus,
        adminNote: String,
        successMessage: String
    ) {
        viewModelScope.launch {
            repository.reviewFeedbackAsAdmin(
                feedbackId = feedbackId,
                status = status,
                adminNote = adminNote
            ).onSuccess {
                _actionMessage.value = successMessage
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save feedback review"
            }
        }
    }

    fun deleteFeedback(feedbackId: String, successMessage: String) {
        viewModelScope.launch {
            repository.deleteFeedback(feedbackId)
                .onSuccess {
                    _actionMessage.value = successMessage
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to delete feedback"
                }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearLastSubmittedId() {
        _lastSubmittedId.value = null
    }

    private fun unwrapFirestoreErrorOrThrow(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }

    private companion object {
        const val TAG = "FeedbackVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
