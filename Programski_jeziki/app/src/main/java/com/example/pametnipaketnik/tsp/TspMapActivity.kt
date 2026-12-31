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
import android.graphics.Color
import android.util.Log
import org.osmdroid.views.overlay.Polyline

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

        val opis = if (imena.size <= 6) {
            (imena.toList() + imena.first()).joinToString(" → ")
        } else {
            "${imena.size} krajev, začetek: ${imena.first()}"
        }
        val cilj = if (intent.getBooleanExtra(CAS, false)) "najkrajši čas" else "najkrajša razdalja"
        narisiPot(tocke, "Iskano: $cilj\n$opis")
    }

    private fun narisiPot(kraji: List<GeoPoint>, vrstniRed: String) {
        val tvPovzetek = findViewById<TextView>(R.id.tvPovzetek)
        tvPovzetek.text = "$vrstniRed\nIščem pot po cestah ..."

        Thread {
            try {
                val pot = OsrmClient.pridobiPot(kraji)
                runOnUiThread {
                    if (isDestroyed) return@runOnUiThread
                    val crta = Polyline(zemljevid)
                    crta.setPoints(pot.tocke)
                    crta.outlinePaint.color = Color.BLUE
                    crta.outlinePaint.strokeWidth = 10f
                    zemljevid.overlays.add(0, crta)
                    zemljevid.invalidate()

                    val minute = (pot.sekunde / 60).toInt()
                    val km = "%.1f".format(pot.metri / 1000)
                    val dolzina = "Skupna dolžina: $km km"
                    val trajanje = "Skupni čas: ${minute / 60} h ${minute % 60} min"
                    tvPovzetek.text = if (intent.getBooleanExtra(CAS, false)) {
                        "$vrstniRed\n➤ $trajanje\n$dolzina"
                    } else {
                        "$vrstniRed\n➤ $dolzina\n$trajanje"
                    }
                }
            } catch (e: Exception) {
                Log.e("TSP", "Poti ni bilo mogoče pridobiti", e)
                runOnUiThread {
                    tvPovzetek.text = "$vrstniRed\nPoti ni bilo mogoče pridobiti: ${e.message}"
                }
            }
        }.start()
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
        const val CAS = "cas"
    }
}