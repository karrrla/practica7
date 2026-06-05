package mx.ipn.escom.practica7

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import mx.ipn.escom.practica7.adapter.UsersAdapter
import mx.ipn.escom.practica7.databinding.ActivityUsersListBinding
import mx.ipn.escom.practica7.model.User

class UsersListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUsersListBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUsersListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Usuarios Registrados"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.rvUsers.layoutManager = LinearLayoutManager(this)
        loadUsers()
    }

    private fun loadUsers() {
        binding.progressBar.visibility = View.VISIBLE
        val currentUid = auth.currentUser?.uid

        db.collection("users").get()
            .addOnSuccessListener { snap ->
                binding.progressBar.visibility = View.GONE
                val users = snap.documents.mapNotNull { doc ->
                    doc.toObject(User::class.java)
                }.filter { it.uid != currentUid }

                if (users.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvUsers.adapter = UsersAdapter(users) { /* read-only list */ }
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Error al cargar usuarios", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
