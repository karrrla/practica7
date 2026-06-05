package mx.ipn.escom.practica7

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import mx.ipn.escom.practica7.databinding.ActivityRegisterAdminBinding

class RegisterAdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterAdminBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Contraseña maestra definida por el desarrollador
    private val MASTER_PASSWORD = "ESCOM_ADMIN_2026"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Registro de Administrador"

        binding.btnRegisterAdmin.setOnClickListener { doRegister() }
        binding.tvLogin.setOnClickListener { finish() }
    }

    private fun doRegister() {
        val masterPassword = binding.etMasterPassword.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirm = binding.etConfirmPassword.text.toString().trim()

        if (masterPassword.isEmpty() || name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (masterPassword != MASTER_PASSWORD) {
            Toast.makeText(this, "Contraseña maestra incorrecta", Toast.LENGTH_LONG).show()
            binding.etMasterPassword.error = "Contraseña maestra incorrecta"
            return
        }

        if (password != confirm) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }
        if (password.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user!!.uid
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    val userData = mapOf(
                        "uid" to uid,
                        "name" to name,
                        "email" to email,
                        "role" to "admin",
                        "fcmToken" to token
                    )
                    db.collection("users").document(uid).set(userData)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Cuenta de administrador creada", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, MainActivity::class.java))
                            finishAffinity()
                        }
                        .addOnFailureListener {
                            setLoading(false)
                            Toast.makeText(this, "Error al guardar datos", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener {
                setLoading(false)
                Toast.makeText(this, it.message ?: "Error al registrar", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegisterAdmin.isEnabled = !loading
    }
}
