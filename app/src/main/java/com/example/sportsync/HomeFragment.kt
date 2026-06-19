package com.example.sportsync

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.*
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.sportsync.utils.SessionManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private lateinit var bannerViewPager: ViewPager2
    private lateinit var bannerDots: LinearLayout
    private val sliderHandler = Handler(Looper.getMainLooper())
    private val sliderRunnable = Runnable {
        if (isAdded) {
            val nextItem = (bannerViewPager.currentItem + 1) % bannerImages.size
            bannerViewPager.currentItem = nextItem
        }
    }

    // Banner images: ig1=stadium, igb2=football grass, igb3=goalkeeper dive
    private val bannerImages = listOf(
        R.drawable.ig1,
        R.drawable.igb2,
        R.drawable.igb3
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        // Greeting
        val heyUserText = view.findViewById<TextView>(R.id.heyUserText)
        val firstName = (sessionManager.getUserName() ?: "Athlete").split(" ")[0]
        heyUserText.text = "Hey $firstName!"

        // Location
        checkLocationPermission()

        // Banner
        bannerViewPager = view.findViewById(R.id.bannerViewPager)
        bannerDots = view.findViewById(R.id.bannerDots)
        bannerViewPager.adapter = BannerAdapter(bannerImages)
        setupBannerDots()
        bannerViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDots(position)
                sliderHandler.removeCallbacks(sliderRunnable)
                sliderHandler.postDelayed(sliderRunnable, 3000)
            }
        })

        // Notification
        view.findViewById<ImageView>(R.id.notificationIcon).setOnClickListener {
            (activity as? HomeActivity)?.navigateToTab(2)
        }

        // Settings popup
        view.findViewById<ImageView>(R.id.menuOptionsIcon).setOnClickListener { v ->
            showMenuPopup(v)
        }

        // Category cards
        view.findViewById<CardView>(R.id.gamesCard).setOnClickListener {
            (activity as? HomeActivity)?.navigateToTab(1)
        }
        view.findViewById<CardView>(R.id.trainersCard).setOnClickListener {
            startActivity(Intent(requireContext(), TrainersActivity::class.java))
        }
        view.findViewById<CardView>(R.id.venuesCard).setOnClickListener {
            startActivity(Intent(requireContext(), VenuesActivity::class.java))
        }
        view.findViewById<CardView>(R.id.squadsCard).setOnClickListener {
            startActivity(Intent(requireContext(), SquadsActivity::class.java))
        }

        // Nearby match cards
        view.findViewById<CardView>(R.id.matchCard1)?.setOnClickListener {
            (activity as? HomeActivity)?.navigateToTab(1)
        }
        view.findViewById<CardView>(R.id.matchCard2)?.setOnClickListener {
            (activity as? HomeActivity)?.navigateToTab(1)
        }

        // See All
        view.findViewById<TextView>(R.id.seeAllMatches)?.setOnClickListener {
            (activity as? HomeActivity)?.navigateToTab(1)
        }
    }

    private fun setupBannerDots() {
        bannerDots.removeAllViews()
        bannerImages.forEachIndexed { index, _ ->
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    if (index == 0) dpToPx(10) else dpToPx(7),
                    if (index == 0) dpToPx(10) else dpToPx(7)
                ).apply { setMargins(dpToPx(4), 0, dpToPx(4), 0) }
                background = ContextCompat.getDrawable(
                    requireContext(),
                    if (index == 0) android.R.drawable.presence_online
                    else android.R.drawable.presence_away
                )
            }
            bannerDots.addView(dot)
        }
    }

    private fun updateDots(selectedIndex: Int) {
        for (i in 0 until bannerDots.childCount) {
            val dot = bannerDots.getChildAt(i)
            val size = if (i == selectedIndex) dpToPx(10) else dpToPx(7)
            dot.layoutParams = (dot.layoutParams as LinearLayout.LayoutParams).apply {
                width = size
                height = size
            }
            dot.requestLayout()
        }
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()

    private fun showMenuPopup(view: View) {
        val popup = PopupMenu(requireContext(), view)
        popup.menuInflater.inflate(R.menu.popup_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_settings -> { showAboutDialog(); true }
                R.id.menu_about    -> { showAboutDialog(); true }
                R.id.menu_logout   -> { logoutUser(); true }
                else -> false
            }
        }
        popup.show()
    }

    private fun showAboutDialog() {
        context?.let {
            AlertDialog.Builder(it)
                .setTitle("About SportSync")
                .setMessage("SportSync v1.0\nConnecting athletes and venues seamlessly.")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun logoutUser() {
        sessionManager.logoutUser()
        val intent = Intent(requireActivity(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun checkLocationPermission() {
        val ctx = context ?: return
        if (ActivityCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION), 1001
            )
            return
        }
        getLastLocation()
    }

    private fun getLastLocation() {
        val ctx = context ?: return
        if (ActivityCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient?.lastLocation?.addOnSuccessListener { location: Location? ->
                if (isAdded) location?.let { updateLocationUI(it.latitude, it.longitude) }
            }
        }
    }

    private fun updateLocationUI(lat: Double, lon: Double) {
        val ctx = context ?: return
        try {
            val geocoder = Geocoder(ctx, Locale.getDefault())
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                val locationName = addresses[0].subLocality
                    ?: addresses[0].locality
                    ?: "Unknown"
                view?.findViewById<TextView>(R.id.locationSubText)?.text = locationName
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        if (requestCode == 1001 && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) getLastLocation()
    }

    override fun onPause()       { super.onPause();       sliderHandler.removeCallbacks(sliderRunnable) }
    override fun onResume()      { super.onResume();      sliderHandler.postDelayed(sliderRunnable, 3000) }
    override fun onDestroyView() { super.onDestroyView(); sliderHandler.removeCallbacks(sliderRunnable) }

    private inner class BannerAdapter(private val images: List<Int>)
        : RecyclerView.Adapter<BannerAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imageView: ImageView = view.findViewById(R.id.bannerImage)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            ViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_banner, parent, false)
            )

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.imageView.setImageResource(images[position])
            holder.imageView.scaleType = ImageView.ScaleType.CENTER_CROP
        }

        override fun getItemCount() = images.size
    }
}