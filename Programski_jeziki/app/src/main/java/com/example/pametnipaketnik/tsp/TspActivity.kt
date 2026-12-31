package com.example.pametnipaketnik.tsp

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pametnipaketnik.R
import Utility.RandomUtils
import algorithms.GA
import problems.TSP
import android.util.Log

data class Kraj(
    val id: Int,
    val ime: String,
    val lat: Double,
    val lon: Double,
    var izbran: Boolean = true,
)

class TspActivity : ComponentActivity() {
    private val kraji by lazy { Direct4mePodatki.kraji(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tsp)

        val tvIzbrani = findViewById<TextView>(R.id.tvIzbrani)
        fun osvezi() {
            tvIzbrani.text = "Izbrani kraji: ${kraji.count { it.izbran }} / ${kraji.size}"
        }
        osvezi()

        val seznam = findViewById<RecyclerView>(R.id.rvKraji)
        seznam.layoutManager = LinearLayoutManager(this)
        seznam.adapter = KrajAdapter(kraji) { osvezi() }

        findViewById<Button>(R.id.btnVsi).setOnClickListener {
            val oznaci = kraji.any { !it.izbran }
            kraji.forEach { it.izbran = oznaci }
            seznam.adapter?.notifyDataSetChanged()
            osvezi()
        }

        findViewById<Button>(R.id.btnZazeni).setOnClickListener {
            val izbrani = kraji.filter { it.izbran }
            val nastavitve = preberiNastavitve()
            if (izbrani.size < 3) {
                Toast.makeText(this, "Izberi vsaj 3 kraje.", Toast.LENGTH_SHORT).show()
            } else if (nastavitve != null) {
                poisciPot(izbrani, nastavitve)
            }
        }
    }
    private fun poisciPot(izbrani: List<Kraj>, nastavitve: GaNastavitve) {
        val gumb = findViewById<Button>(R.id.btnZazeni)
        gumb.isEnabled = false
        gumb.text = "Iščem najboljšo pot ..."

        Thread {
            var pot: List<Kraj>? = null
            var napaka: String? = null
            try {
                val celotna = Direct4mePodatki.matrika(this, nastavitve.optimizirajCas)
                val matrika = Array(izbrani.size) { i ->
                    DoubleArray(izbrani.size) { j -> celotna[izbrani[i].id - 1][izbrani[j].id - 1] }
                }

                RandomUtils.setSeedFromTime()
                val ponovitve = if (izbrani.size <= 30) 10 else 3
                val najboljsa = (1..ponovitve).map {
                    val problem = TSP(matrika, 1000 * izbrani.size)
                    GA(nastavitve.populacija, nastavitve.krizanje, nastavitve.mutacija).execute(problem)
                }.minBy { it.distance }
                Log.d("TSP", "cas=${nastavitve.optimizirajCas}, vrednost=${najboljsa.distance}")
                val krog = najboljsa.path.map { izbrani[it.index] }

                val zacetek = krog.indexOf(izbrani.first())
                pot = krog.drop(zacetek) + krog.take(zacetek)
            } catch (e: Exception) {
                napaka = e.message ?: "Neznana napaka"
            }

            val koncnaPot = pot
            val sporocilo = napaka
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                gumb.isEnabled = true
                gumb.text = "Zaženi"
                if (koncnaPot != null) {
                    odpriZemljevid(koncnaPot, nastavitve.optimizirajCas)
                } else {
                    Toast.makeText(this, "Napaka: $sporocilo", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
    private fun odpriZemljevid(pot: List<Kraj>, cas: Boolean) {
        startActivity(
            Intent(this, TspMapActivity::class.java)
                .putExtra(TspMapActivity.CAS, cas)
                .putExtra(TspMapActivity.IMENA, pot.map { it.ime }.toTypedArray())
                .putExtra(TspMapActivity.LAT, pot.map { it.lat }.toDoubleArray())
                .putExtra(TspMapActivity.LON, pot.map { it.lon }.toDoubleArray())

        )
    }

    private fun preberiNastavitve(): GaNastavitve? {
        val etPopulacija = findViewById<EditText>(R.id.etPopulacija)
        val populacija = etPopulacija.text.toString().toIntOrNull()
        if (populacija == null || populacija < 10) {
            etPopulacija.error = "Vnesi vsaj 10"
            return null
        }
        val krizanje = preberiVerjetnost(R.id.etKrizanje) ?: return null
        val mutacija = preberiVerjetnost(R.id.etMutacija) ?: return null
        val cas = findViewById<RadioButton>(R.id.rbCas).isChecked
        return GaNastavitve(populacija, krizanje, mutacija, cas)
    }

    private fun preberiVerjetnost(id: Int): Double? {
        val polje = findViewById<EditText>(id)
        val vrednost = polje.text.toString().replace(',', '.').toDoubleOrNull()
        if (vrednost == null || vrednost !in 0.0..1.0) {
            polje.error = "Vnesi število od 0 do 1"
            return null
        }
        return vrednost
    }
}

class KrajAdapter(
    private val kraji: List<Kraj>,
    private val obSpremembi: () -> Unit,
) : RecyclerView.Adapter<KrajAdapter.Vrstica>() {

    class Vrstica(val check: CheckBox) : RecyclerView.ViewHolder(check)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vrstica {
        val check = CheckBox(parent.context)
        check.layoutParams = RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        return Vrstica(check)
    }

    override fun getItemCount() = kraji.size

    override fun onBindViewHolder(holder: Vrstica, position: Int) {
        val kraj = kraji[position]
        holder.check.setOnCheckedChangeListener(null)
        holder.check.text = kraj.ime
        holder.check.isChecked = kraj.izbran
        holder.check.setOnCheckedChangeListener { _, izbran ->
            kraj.izbran = izbran
            obSpremembi()
        }
    }
}