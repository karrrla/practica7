package mx.ipn.escom.practica7.model

import com.google.firebase.Timestamp

data class NotificationModel(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val timestamp: Timestamp? = null,
    val read: Boolean = false
)
