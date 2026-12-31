package com.example.pametnipaketnik.tsp

import android.content.Context

object Direct4mePodatki {
    // id,"kraj","naslov","posta",lat,lon
    private val VRSTICA = Regex("""^(\d+),"([^"]*)","([^"]*)","([^"]*)",([\d.]+),([\d.]+)$""")

    fun kraji(context: Context): List<Kraj> =
        context.assets.open("direct4me_locations.csv").bufferedReader().useLines { vrstice ->
            vrstice.drop(1).filter { it.isNotBlank() }.map { vrstica ->
                val ujemanje = VRSTICA.find(vrstica.trim())
                    ?: error("Neveljavna vrstica: $vrstica")
                val (id, kraj, naslov, _, lat, lon) = ujemanje.destructured
                Kraj(id.toInt(), "$kraj, $naslov", lat.toDouble(), lon.toDouble())
            }.toList()
        }

    fun matrika(context: Context, cas: Boolean): Array<DoubleArray> {
        val datoteka = if (cas) "direct4me_time.tsp" else "direct4me_distance.tsp"
        return context.assets.open(datoteka).bufferedReader().useLines { vrstice ->
            vrstice.dropWhile { it.trim() != "EDGE_WEIGHT_SECTION" }
                .drop(1)
                .takeWhile { it.trim() != "DISPLAY_DATA_SECTION" }
                .map { vrstica ->
                    vrstica.trim().split(" ").map { it.toDouble() }.toDoubleArray()
                }
                .toList()
                .toTypedArray()
        }
    }
}