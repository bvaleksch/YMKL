package ru.valentin3131.ymkl

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.Html
import android.view.MenuItem
import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Polyline
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.MapObjectCollection
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

val shortDuration: Duration = 10.minutes
val longDuration: Duration = 1.days

class MainActivity : AppCompatActivity() {
    private var longTrack: Boolean = false
    private var duration: Duration = shortDuration
    private var trackCollection: MapObjectCollection? = null
    private lateinit var satellite: MySatellite
    private val RAW_URL: String = "https://celestrak.org/NORAD/elements/gp.php?CATNR=48274&FORMAT=tle"
    private val mapView: MapView by lazy { findViewById(R.id.mapView) }

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapKitFactory.setApiKey(BuildConfig.MAPKIT_API_KEY)
        MapKitFactory.initialize(this)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val appBar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.topAppBar)
        appBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.visible_btn -> onClickVisible(menuItem)
                R.id.btn_about -> onClickAbout(menuItem)
                else -> false
            }
        }
    }

    private fun showAboutDialog() {
        val messageText = "Satellite Tracking Application (Lab Project).<br><br>" +
                "<a href=\"https://yandex.ru/legal/maps_termsofuse\">Условия использования сервиса Яндекс.Карты</a>"
        val formattedMessage = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            Html.fromHtml(messageText, Html.FROM_HTML_MODE_COMPACT)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(messageText)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("About App")
            .setMessage(formattedMessage)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()

        val messageTextView = dialog.findViewById<TextView>(android.R.id.message)
        messageTextView?.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun onClickVisible(menuItem: MenuItem): Boolean {
        longTrack = !longTrack
        if (longTrack) {
            duration = longDuration
            menuItem.setIcon(R.drawable.visibility_off_24)
        } else {
            duration = shortDuration
            menuItem.setIcon(R.drawable.visibility_24)
        }
        updateTrack()

        return true
    }

    private fun onClickAbout(menuItem: MenuItem): Boolean {
        showAboutDialog()
        return true
    }

    private fun run() {
        trackCollection = mapView.map.mapObjects.addCollection()
        updateTrack()
        val currentPos = satellite.getCurrentPoint()
        val icon = ImageProvider.fromResource(this, R.drawable.satellite_64)
        val iconStyle = IconStyle().setScale(0.25f)
        val satellitePlacemark = mapView.map.mapObjects.addPlacemark(currentPos)
        satellitePlacemark.setIcon(icon, iconStyle)

        lifecycleScope.launch {
            var ticks = 0
            while (isActive) {
                val currentPos = satellite.getCurrentPoint()
                satellitePlacemark.geometry = currentPos
                if (ticks == 50) {
                    updateTrack()
                    ticks = 0
                } else
                    ticks++

                delay(100L)
            }
        }
    }

    private fun updateTrack() {
        trackCollection?.clear()
        val segments = satellite.getPointsSegments(duration)
        val color = android.graphics.Color.rgb(0, 148, 255)
        for (segment in segments) {
            val polyline = Polyline(segment.toList())
            val polylineObject = trackCollection?.addPolyline(polyline)
            polylineObject?.setStrokeColor(color)
            polylineObject?.setStrokeWidth(1f)
        }
    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        mapView.onStart()

        lifecycleScope.launch {
            try {
                val tleData = withContext(Dispatchers.IO) { URL(RAW_URL).readText() }
                val lines = tleData.lines()
                if (lines.size >= 3) {
                    satellite = MySatellite(lines[0], lines[1], lines[2])
                    run()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onStop() {
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }
}