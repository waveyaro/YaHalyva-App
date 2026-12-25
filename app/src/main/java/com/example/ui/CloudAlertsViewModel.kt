package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdminPreferencesRepository
import com.example.data.model.UserAccountEntity
import com.example.fcm.CloudAlertCategory
import com.example.fcm.YaHalyavaNotificationHelper
import com.example.firebase.CloudAlertsRepository
import com.example.firebase.CloudUserSubscription
import com.example.firebase.PersonalizedAlert
import com.example.firebase.SiteBroadcastAlert
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface CloudStreamState<out T> {
    data object Loading : CloudStreamState<Nothing>
    data class Success<T>(val data: T) : CloudStreamState<T>
    data class Error(val message: String) : CloudStreamState<Nothing>
}

class CloudAlertsViewModel(
    private val repository: CloudAlertsRepository,
    private val adminPrefs: AdminPreferencesRepository,
    private val currentUserId: String
) : ViewModel() {

    private var initialPersonalizedLoaded = false
    private val seenPersonalizedIds = mutableSetOf<String>()
    private var initialBroadcastLoaded = false
    private val seenBroadcastIds = mutableSetOf<String>()
    private val syncMutex = Mutex()

    private val _fcmToken = MutableStateFlow("")
    val fcmToken: StateFlow<String> = _fcmToken.asStateFlow()

    private val _cloudActionStatus = MutableStateFlow<String?>(null)
    val cloudActionStatus: StateFlow<String?> = _cloudActionStatus.asStateFlow()

    val topicNewContent: StateFlow<Boolean> = adminPrefs.fcmTopicNewContent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val topicSiteUpdates: StateFlow<Boolean> = adminPrefs.fcmTopicSiteUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val topicGiftAlerts: StateFlow<Boolean> = adminPrefs.fcmTopicGiftAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val subscriptionState: StateFlow<CloudStreamState<CloudUserSubscription?>> =
        repository.observeSubscription(currentUserId)
            .map<CloudUserSubscription?, CloudStreamState<CloudUserSubscription?>> { CloudStreamState.Success(it) }
            .catch { error ->
                val rootError = unwrapFirestoreErrorOrThrow(error)
                Log.w(TAG, "Error observing subscription", rootError)
                emit(CloudStreamState.Error(rootError.localizedMessage ?: "Failed to load alert settings"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudStreamState.Loading
            )

    val personalizedAlertsState: StateFlow<CloudStreamState<List<PersonalizedAlert>>> =
        repository.observePersonalizedAlerts(currentUserId)
            .map<List<PersonalizedAlert>, CloudStreamState<List<PersonalizedAlert>>> { CloudStreamState.Success(it) }
            .catch { error ->
                val rootError = unwrapFirestoreErrorOrThrow(error)
                Log.w(TAG, "Error observing personalized alerts", rootError)
                emit(CloudStreamState.Error(rootError.localizedMessage ?: "Failed to load gift alerts"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudStreamState.Loading
            )

    val siteBroadcastsState: StateFlow<CloudStreamState<List<SiteBroadcastAlert>>> =
        repository.observeSiteBroadcastAlerts()
            .map<List<SiteBroadcastAlert>, CloudStreamState<List<SiteBroadcastAlert>>> { CloudStreamState.Success(it) }
            .catch { error ->
                val rootError = unwrapFirestoreErrorOrThrow(error)
                Log.w(TAG, "Error observing site alerts", rootError)
                emit(CloudStreamState.Error(rootError.localizedMessage ?: "Failed to load site alerts"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudStreamState.Loading
            )

    val unreadPersonalizedCount: StateFlow<Int> = personalizedAlertsState
        .map { state ->
            when (state) {
                is CloudStreamState.Success -> state.data.count { !it.acknowledged }
                else -> 0
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0)

    init {
        viewModelScope.launch {
            val savedToken = adminPrefs.fcmToken.first()
            if (savedToken.isNotBlank()) {
                _fcmToken.value = savedToken
            }
            val liveToken = YaHalyavaNotificationHelper.fetchFcmToken()
            if (liveToken.isNotBlank()) {
                _fcmToken.value = liveToken
                adminPrefs.saveFcmToken(liveToken)
            }
            val newContent = adminPrefs.fcmTopicNewContent.first()
            val siteUpdates = adminPrefs.fcmTopicSiteUpdates.first()
            val giftAlerts = adminPrefs.fcmTopicGiftAlerts.first()
            YaHalyavaNotificationHelper.syncTopicSubscriptions(newContent, siteUpdates, giftAlerts)
            syncCurrentSubscription(null)
        }
    }

    fun monitorRealtimeAlertsForNotifications(appContext: Context) {
        viewModelScope.launch {
            combine(personalizedAlertsState, topicGiftAlerts) { state, giftEnabled ->
                state to giftEnabled
            }.collect { (state, giftEnabled) ->
                if (state is CloudStreamState.Success) {
                    val alerts = state.data
                    if (!initialPersonalizedLoaded) {
                        seenPersonalizedIds.addAll(alerts.map { it.id })
                        initialPersonalizedLoaded = true
                    } else {
                        alerts.filter { it.id !in seenPersonalizedIds && !it.acknowledged }.forEach { alert ->
                            seenPersonalizedIds.add(alert.id)
                            if (giftEnabled) {
                                YaHalyavaNotificationHelper.showNotification(
                                    context = appContext,
                                    category = CloudAlertCategory.fromWire(alert.category),
                                    title = alert.title,
                                    body = alert.body,
                                    dealId = alert.dealId,
                                    promoCode = alert.promoCode
                                )
                            }
                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            combine(siteBroadcastsState, topicNewContent, topicSiteUpdates) { state, allowNew, allowUpdates ->
                Triple(state, allowNew, allowUpdates)
            }.collect { (state, allowNew, allowUpdates) ->
                if (state is CloudStreamState.Success) {
                    val alerts = state.data
                    if (!initialBroadcastLoaded) {
                        seenBroadcastIds.addAll(alerts.map { it.id })
                        initialBroadcastLoaded = true
                    } else {
                        alerts.filter { it.id !in seenBroadcastIds }.forEach { alert ->
                            seenBroadcastIds.add(alert.id)
                            val cat = CloudAlertCategory.fromWire(alert.category)
                            val allowed = when (cat) {
                                CloudAlertCategory.NEW_CONTENT -> allowNew
                                CloudAlertCategory.SITE_UPDATE -> allowUpdates
                                CloudAlertCategory.GIFT_INFO -> true
                            }
                            if (allowed) {
                                YaHalyavaNotificationHelper.showNotification(
                                    context = appContext,
                                    category = cat,
                                    title = alert.title,
                                    body = alert.body,
                                    dealId = alert.dealId,
                                    promoCode = alert.promoCode
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun syncCurrentSubscription(localUser: UserAccountEntity?) {
        viewModelScope.launch {
            performSyncSubscription(localUser)
                .onFailure { err ->
                    Log.w(TAG, "Background subscription sync skipped: ${err.message}", err)
                }
        }
    }

    private suspend fun performSyncSubscription(localUser: UserAccountEntity?): Result<Unit> =
        syncMutex.withLock {
            val firebaseUser = Firebase.auth.currentUser ?: return@withLock Result.success(Unit)
            if (firebaseUser.uid != currentUserId) return@withLock Result.success(Unit)
            val token = _fcmToken.value.ifBlank {
                YaHalyavaNotificationHelper.fetchFcmToken().also {
                    if (it.isNotBlank()) {
                        _fcmToken.value = it
                        adminPrefs.saveFcmToken(it)
                    }
                }
            }
            val newContent = adminPrefs.fcmTopicNewContent.first()
            val siteUpdates = adminPrefs.fcmTopicSiteUpdates.first()
            val giftAlerts = adminPrefs.fcmTopicGiftAlerts.first()

            repository.upsertSubscription(
                userId = currentUserId,
                displayName = localUser?.fullName?.takeIf { it.isNotBlank() }
                    ?: firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: "YaHalyava Member",
                email = firebaseUser.email.orEmpty(),
                fcmToken = token,
                topicNewContent = newContent,
                topicSiteUpdates = siteUpdates,
                topicGiftAlerts = giftAlerts,
                alertsEnabled = (localUser?.wantsNewDealAlerts ?: true) && (newContent || siteUpdates || giftAlerts),
                giftInterests = localUser?.giftPreferences.orEmpty(),
                birthdayDayMonth = localUser?.birthdayDayMonth.orEmpty(),
                postalHint = localUser?.postalAddress.orEmpty()
            )
        }

    fun updateTopicPreferences(
        newContent: Boolean,
        siteUpdates: Boolean,
        giftAlerts: Boolean,
        localUser: UserAccountEntity?
    ) {
        viewModelScope.launch {
            adminPrefs.saveFcmTopics(newContent, siteUpdates, giftAlerts)
            YaHalyavaNotificationHelper.syncTopicSubscriptions(newContent, siteUpdates, giftAlerts)
            performSyncSubscription(localUser)
                .onSuccess {
                    _cloudActionStatus.value = "FCM alert topics updated"
                }
                .onFailure { err ->
                    _cloudActionStatus.value = err.localizedMessage ?: "Failed to sync alert preferences"
                }
        }
    }

    fun refreshFcmToken(localUser: UserAccountEntity?) {
        viewModelScope.launch {
            val token = YaHalyavaNotificationHelper.fetchFcmToken()
            if (token.isNotBlank()) {
                _fcmToken.value = token
                adminPrefs.saveFcmToken(token)
                performSyncSubscription(localUser)
                    .onSuccess {
                        _cloudActionStatus.value = "FCM device token synced"
                    }
                    .onFailure { err ->
                        _cloudActionStatus.value = err.localizedMessage ?: "Failed to sync alert preferences"
                    }
            } else {
                _cloudActionStatus.value = "FCM token pending Play Services registration"
            }
        }
    }

    fun acknowledgeAlert(alertId: String) {
        viewModelScope.launch {
            repository.acknowledgePersonalizedAlert(currentUserId, alertId)
                .onFailure { err ->
                    _cloudActionStatus.value = err.localizedMessage ?: "Failed to mark alert read"
                }
        }
    }

    fun deletePersonalizedAlert(alertId: String) {
        viewModelScope.launch {
            repository.deletePersonalizedAlert(currentUserId, alertId)
                .onFailure { err ->
                    _cloudActionStatus.value = err.localizedMessage ?: "Failed to delete alert"
                }
        }
    }

    fun dispatchSiteBroadcast(
        appContext: Context,
        category: CloudAlertCategory,
        title: String,
        body: String,
        dealId: Long = 0L,
        promoCode: String = "",
        targetUrl: String = ""
    ) {
        viewModelScope.launch {
            repository.publishSiteBroadcastAlert(
                category = category,
                title = title,
                body = body,
                dealId = dealId,
                promoCode = promoCode,
                targetUrl = targetUrl
            ).onSuccess { createdId ->
                seenBroadcastIds.add(createdId)
                YaHalyavaNotificationHelper.showNotification(
                    context = appContext,
                    category = category,
                    title = title,
                    body = body,
                    dealId = dealId,
                    promoCode = promoCode
                )
                _cloudActionStatus.value = "Real-time alert published to subscribers"
            }.onFailure { err ->
                _cloudActionStatus.value = err.localizedMessage ?: "Failed to publish alert"
            }
        }
    }

    fun sendPersonalGiftAlertToSelf(
        appContext: Context,
        title: String,
        body: String,
        promoCode: String = "",
        giftTag: String = "Personal Gift"
    ) {
        viewModelScope.launch {
            repository.sendPersonalizedAlert(
                targetUserId = currentUserId,
                category = CloudAlertCategory.GIFT_INFO,
                title = title,
                body = body,
                promoCode = promoCode,
                giftTag = giftTag
            ).onSuccess { createdId ->
                seenPersonalizedIds.add(createdId)
                YaHalyavaNotificationHelper.showNotification(
                    context = appContext,
                    category = CloudAlertCategory.GIFT_INFO,
                    title = title,
                    body = body,
                    promoCode = promoCode
                )
                _cloudActionStatus.value = "Personalized gift alert sent"
            }.onFailure { err ->
                _cloudActionStatus.value = err.localizedMessage ?: "Failed to send gift alert"
            }
        }
    }

    fun deleteBroadcastAlert(alertId: String) {
        viewModelScope.launch {
            repository.deleteSiteBroadcastAlert(alertId)
                .onFailure { err ->
                    _cloudActionStatus.value = err.localizedMessage ?: "Failed to delete broadcast"
                }
        }
    }

    fun clearCloudActionStatus() {
        _cloudActionStatus.value = null
    }

    private fun unwrapFirestoreErrorOrThrow(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }

    private companion object {
        const val TAG = "CloudAlertsVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
