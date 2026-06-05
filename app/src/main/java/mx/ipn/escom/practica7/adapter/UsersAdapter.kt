package mx.ipn.escom.practica7.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import mx.ipn.escom.practica7.databinding.ItemUserBinding
import mx.ipn.escom.practica7.model.User

class UsersAdapter(
    private val items: List<User>,
    private val onSelectionChanged: (List<User>) -> Unit
) : RecyclerView.Adapter<UsersAdapter.ViewHolder>() {

    private val selected = mutableSetOf<String>()

    fun getSelectedUsers(): List<User> = items.filter { it.uid in selected }

    inner class ViewHolder(val binding: ItemUserBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = items[position]
        holder.binding.tvName.text = user.name
        holder.binding.tvEmail.text = user.email
        holder.binding.tvRole.text = if (user.role == "admin") "Admin" else "Usuario"
        holder.binding.checkbox.isChecked = user.uid in selected

        holder.binding.checkbox.setOnCheckedChangeListener { _, checked ->
            if (checked) selected.add(user.uid) else selected.remove(user.uid)
            onSelectionChanged(getSelectedUsers())
        }
        holder.itemView.setOnClickListener {
            holder.binding.checkbox.isChecked = !holder.binding.checkbox.isChecked
        }
    }

    override fun getItemCount() = items.size
}
