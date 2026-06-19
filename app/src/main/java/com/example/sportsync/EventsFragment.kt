package com.example.sportsync

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.app.NotificationCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.example.sportsync.utils.PostRepository

class EventsFragment : Fragment() {

    private lateinit var eventsRecyclerView: RecyclerView
    private lateinit var emptyStateLayout:   LinearLayout
    private lateinit var matchAdapter:       MatchAdapter
    private lateinit var postRepository:     PostRepository
    private lateinit var searchEditText:     TextInputEditText
    private lateinit var filterChipGroup:    ChipGroup
    private lateinit var fabScrollTop:       FloatingActionButton

    private var allMatches      = mutableListOf<Match>()
    private var currentFilter   = "All"
    private var currentQuery    = ""

    companion object {
        const val CHANNEL_ID   = "sportsync_match_channel"
        const val CHANNEL_NAME = "Match Notifications"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_events, container, false)
        eventsRecyclerView = view.findViewById(R.id.eventsRecyclerView)
        emptyStateLayout   = view.findViewById(R.id.emptyStateLayout)
        searchEditText     = view.findViewById(R.id.searchEditText)
        filterChipGroup    = view.findViewById(R.id.filterChipGroup)
        fabScrollTop       = view.findViewById(R.id.fabScrollTop)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        postRepository = PostRepository(requireContext())

        // Load persisted joined matches
        JoinedMatchesStore.load(requireContext())

        createNotificationChannel()
        setupRecyclerView()
        setupSearch()
        setupChipFilter()
        setupFab()
    }

    override fun onResume() {
        super.onResume()
        loadMatches()
    }

    // ── RecyclerView ────────────────────────────────────────────────────────
    private fun setupRecyclerView() {
        matchAdapter = MatchAdapter(mutableListOf()) { match ->
            onJoinMatch(match)
        }
        eventsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = matchAdapter
        }
    }

    private fun loadMatches() {
        allMatches = postRepository.getAllPosts().toMutableList()
        applyFilters()
    }

    private fun applyFilters() {
        var filtered = allMatches.toList()

        // Sport chip filter
        if (currentFilter != "All") {
            filtered = filtered.filter {
                it.sport.lowercase() == currentFilter.lowercase()
            }
        }

        // Text search — match title or venue
        if (currentQuery.isNotBlank()) {
            val q = currentQuery.lowercase()
            filtered = filtered.filter {
                it.title.lowercase().contains(q) ||
                        it.sport.lowercase().contains(q) ||
                        it.venue.lowercase().contains(q)
            }
        }

        matchAdapter.updateMatches(filtered.toMutableList())

        if (filtered.isEmpty()) {
            eventsRecyclerView.visibility = View.GONE
            emptyStateLayout.visibility   = View.VISIBLE
        } else {
            eventsRecyclerView.visibility = View.VISIBLE
            emptyStateLayout.visibility   = View.GONE
        }
    }

    // ── Search bar ──────────────────────────────────────────────────────────
    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s?.toString() ?: ""
                applyFilters()
            }
        })
    }

    // ── Filter chips ────────────────────────────────────────────────────────
    private fun setupChipFilter() {
        filterChipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilter = when {
                checkedIds.contains(R.id.chipFootball)   -> "Football"
                checkedIds.contains(R.id.chipBasketball) -> "Basketball"
                checkedIds.contains(R.id.chipCricket)    -> "Cricket"
                checkedIds.contains(R.id.chipBadminton)  -> "Badminton"
                else                                     -> "All"
            }
            applyFilters()
        }
    }

    // ── FAB scroll-to-top ───────────────────────────────────────────────────
    private fun setupFab() {
        eventsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                fabScrollTop.visibility =
                    if (layoutManager.findFirstVisibleItemPosition() > 2) View.VISIBLE else View.GONE
            }
        })
        fabScrollTop.setOnClickListener {
            eventsRecyclerView.smoothScrollToPosition(0)
        }
    }

    // ── Join callback ───────────────────────────────────────────────────────
    private fun onJoinMatch(match: Match) {
        // Add to in-app notification list
        NotificationsFragment.notificationList.add(0,
            NotificationsFragment.NotifItem(
                title = "✅ Joined: ${match.title}",
                body  = "📍 ${match.venue}  ·  📅 ${match.date} at ${match.time}",
                time  = "Just now",
                read  = false
            )
        )

        // Persist
        JoinedMatchesStore.add(requireContext(), match)

        // System notification
        sendMatchNotification(match)
    }

    private fun sendMatchNotification(match: Match) {
        val mgr = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(requireContext(), CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle("✅  You joined: ${match.title}")
            .setContentText("${match.venue}  ·  ${match.date} at ${match.time}")
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "You joined ${match.title}!\n📍 ${match.venue}\n📅 ${match.date} ⏰ ${match.time}"
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        mgr.notify(match.title.hashCode(), notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Match join notifications"
            }
            (requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }
}