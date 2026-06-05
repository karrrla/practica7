package mx.ipn.escom.practica7

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import mx.ipn.escom.practica7.adapter.UsersAdapter
import mx.ipn.escom.practica7.databinding.ActivitySendNotificationBinding
import mx.ipn.escom.practica7.model.User

class SendNotificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySendNotificationBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var adapter: UsersAdapter? = null
    private var allUsers = listOf<User>()
    private var selectedUsers = listOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySendNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Enviar Notificación"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.rvUsers.layoutManager = LinearLayoutManager(this)

        binding.switchAll.setOnCheckedChangeListener { _, checked ->
            binding.rvUsers.visibility = if (checked) View.GONE else View.VISIBLE
        }

        binding.btnSend.setOnClickListener { sendNotification() }
        loadUsers()
    }

    private fun loadUsers() {
        binding.progressBar.visibility = View.VISIBLE
        val currentUid = auth.currentUser?.uid

        db.collection("users").get()
            .addOnSuccessListener { snap ->
                binding.progressBar.visibility = View.GONE
                allUsers = snap.documents.mapNotNull { it.toObject(User::class.java) }
                    .filter { it.uid != currentUid }
                adapter = UsersAdapter(allUsers) { selected ->
                    selectedUsers = selected
                }
                binding.rvUsers.adapter = adapter
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Error al cargar usuarios", Toast.LENGTH_SHORT).show()
            }
    }

    private fun sendNotification() {
        val title = binding.etTitle.text.toString().trim()
        val body = binding.etBody.text.toString().trim()

        if (title.isEmpty() || body.isEmpty()) {
            Toast.makeText(this, "Completa título y mensaje", Toast.LENGTH_SHORT).show()
            return
        }

        val sendAll = binding.switchAll.isChecked
        val targets = if (sendAll) allUsers else selectedUsers

        if (targets.isEmpty()) {
            Toast.makeText(this, "Selecciona al menos un destinatario", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSend.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE

        // Escribir notificación directo en Firestore para cada destinatario.
        // El Firestore trigger en Cloud Functions envía el FCM automáticamente.
        val batch = db.batch()
        for (user in targets) {
            val notifRef = db.collection("users")
                .document(user.uid)
                .collection("notifications")
                .document()
            batch.set(notifRef, mapOf(
                "title" to title,
                "body" to body,
                "timestamp" to FieldValue.serverTimestamp(),
                "read" to false
            ))
        }

        batch.commit()
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                binding.btnSend.isEnabled = true
                Toast.makeText(this, "Notificación enviada exitosamente", Toast.LENGTH_SHORT).show()
                binding.etTitle.text?.clear()
                binding.etBody.text?.clear()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.btnSend.isEnabled = true
                Toast.makeText(this, "Error al enviar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
