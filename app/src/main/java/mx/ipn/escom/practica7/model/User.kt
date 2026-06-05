package mx.ipn.escom.practica7.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "normal",
    val fcmToken: String = ""
)
