package com.example.sportsync

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView

class NotificationsFragment : Fragment() {

    // Shared in-memory list — items are added here when user joins a match
    companion object {
        val notificationList = mutableListOf<NotifItem>()
    }

    data class NotifItem(val title: String, val body: String, val time: String, var read: Boolean = false)

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_notifications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerView = view.findViewById(R.id.notificationsRecyclerView)
        emptyView    = view.findViewById(R.id.notifEmptyLayout)
        setupList()
    }

    override fun onResume() {
        super.onResume()
        setupList()
    }

    private fun setupList() {
        if (notificationList.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyView.visibility    = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyView.visibility    = View.GONE
            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = NotifAdapter(notificationList)
            // Mark all as read once viewed
            notificationList.forEach { it.read = true }
        }
    }

    inner class NotifAdapter(private val items: List<NotifItem>) :
        RecyclerView.Adapter<NotifAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val card:      CardView = view.findViewById(R.id.notifCard)
            val titleView: TextView = view.findViewById(R.id.notifTitle)
            val bodyView:  TextView = view.findViewById(R.id.notifBody)
            val timeView:  TextView = view.findViewById(R.id.notifTime)
            val dot:       View     = view.findViewById(R.id.unreadDot)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_notification, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.titleView.text = item.title
            holder.bodyView.text  = item.body
            holder.timeView.text  = item.time
            holder.dot.visibility = if (!item.read) View.VISIBLE else View.GONE
        }

        override fun getItemCount() = items.size
    }
}