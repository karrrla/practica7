package mx.ipn.escom.practica7.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import mx.ipn.escom.practica7.databinding.ItemNotificationBinding
import mx.ipn.escom.practica7.model.NotificationModel
import java.text.SimpleDateFormat
import java.util.Locale

class NotificationsAdapter(
    private val items: List<NotificationModel>
) : RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemNotificationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvTitle.text = item.title
        holder.binding.tvBody.text = item.body
        val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.binding.tvDate.text = item.timestamp?.toDate()?.let { fmt.format(it) } ?: ""
    }

    override fun getItemCount() = items.size
}
