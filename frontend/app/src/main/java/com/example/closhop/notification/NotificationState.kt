package com.example.closhop.notification

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * A simple singleton object to hold the notification count state across the app.
 */
object NotificationState {

    private val _notificationCount = MutableStateFlow(0)
    val notificationCount = _notificationCount.asStateFlow()

    fun increment() {
        _notificationCount.value++
    }

    fun reset() {
        _notificationCount.value = 0
    }
}
