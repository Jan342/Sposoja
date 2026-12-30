package com.example.pametnipaketnik.tsp

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.io.IOException

data class CestnaPot(
    val tocke: List<GeoPoint>,
    val metri: Double,
    val sekunde: Double,
)

object OsrmClient {
    private const val NASLOV = "https://router.project-osrm.org/route/v1/driving/"
    private const val NAJVEC_TOCK = 50
    private val client = OkHttpClient()

    fun pridobiPot(kraji: List<GeoPoint>): CestnaPot {
        val krozna = kraji + kraji.first()
        val tocke = mutableListOf<GeoPoint>()
        var metri = 0.0
        var sekunde = 0.0

        krozna.windowed(NAJVEC_TOCK, NAJVEC_TOCK - 1, partialWindows = true)
            .filter { it.size >= 2 }
            .forEach { del ->
                val pot = pridobiDel(del)
                tocke += pot.tocke
                metri += pot.metri
                sekunde += pot.sekunde
            }
        return CestnaPot(tocke, metri, sekunde)
    }

    private fun pridobiDel(kraji: List<GeoPoint>): CestnaPot {

        val koordinate = kraji.joinToString(";") { "${it.longitude},${it.latitude}" }
        val zahteva = Request.Builder()
            .url("$NASLOV$koordinate?overview=full&geometries=geojson")
            .header("User-Agent", "PametniPaketnik-Sposoja/1.0")
            .build()

        client.newCall(zahteva).execute().use { odgovor ->
            if (!odgovor.isSuccessful) throw IOException("OSRM napaka ${odgovor.code}")
            val json = JSONObject(odgovor.body?.string().orEmpty())
            val pot = json.getJSONArray("routes").getJSONObject(0)
            val geometrija = pot.getJSONObject("geometry").getJSONArray("coordinates")
            val tocke = (0 until geometrija.length()).map { i ->
                val par = geometrija.getJSONArray(i)
                GeoPoint(par.getDouble(1), par.getDouble(0))
            }
            return CestnaPot(tocke, pot.getDouble("distance"), pot.getDouble("duration"))
        }
    }
}