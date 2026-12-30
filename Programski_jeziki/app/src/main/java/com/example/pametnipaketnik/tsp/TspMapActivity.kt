package com.example.pametnipaketnik.tsp

import android.icu.text.CaseMap
import android.icu.util.BuddhistCalendar
import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import com.example.pametnipaketnik.R
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

class TspMapActivity : ComponentActivity(){
    private lateinit var zemljevid: MapView

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)

        val config = Configuration.getInstance()
        config.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        config.userAgentValue = "PametniPaketnik-Sposoja/1.0"

        setContentView(R.layout.activity_tsp_map)
        zemljevid = findViewById(R.id.zemljevid)
        zemljevid.setTileSource(TileSourceFactory.OpenTopo)
        zemljevid.setMultiTouchControls(true)
        zemljevid.overlays.add(CopyrightOverlay(this))

        val imena = intent.getStringArrayExtra(IMENA) ?: emptyArray()
        val lat = intent.getDoubleArrayExtra(LAT) ?: doubleArrayOf()
        val lon = intent.getDoubleArrayExtra(LON) ?: doubleArrayOf()
        val tocke = imena.indices.map { GeoPoint(lat[it], lon[it]) }
        if (tocke.isEmpty()) {
            finish()
            return
        }

        findViewById<TextView>(R.id.tvPovzetek).text = imena.joinToString(" → ")

        tocke.forEachIndexed { i, tocka ->
            val oznaka = Marker(zemljevid)
            oznaka.position = tocka
            oznaka.title = "${i + 1}. ${imena[i]}"
            oznaka.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            zemljevid.overlays.add(oznaka)
        }

        zemljevid.addOnFirstLayoutListener { _, _, _, _, _ ->
            zemljevid.zoomToBoundingBox(BoundingBox.fromGeoPoints(tocke),false,100)
        }
    }
    override fun onResume() {
        super.onResume()
        zemljevid.onResume()
    }

    override fun onPause() {
        super.onPause()
        zemljevid.onPause()
    }

    companion object {
        const val IMENA = "imena"
        const val LAT = "lat"
        const val LON = "lon"
    }
}