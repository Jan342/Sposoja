package com.example.pametnipaketnik.tsp

import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pametnipaketnik.R

data class Kraj(
    val id: Int,
    val ime: String,
    val lat: Double,
    val lon: Double,
    var izbran: Boolean = true,
)

class TspActivity : ComponentActivity() {
    private val kraji = listOf(
        Kraj(0, "Ljubljana", 46.0569, 14.5058),
        Kraj(1, "Maribor", 46.5547, 15.6459),
        Kraj(2, "Celje", 46.2397, 15.2677),
        Kraj(3, "Koper", 45.5481, 13.7302),
        Kraj(4, "Kranj", 46.2428, 14.3555),
    )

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

        findViewById<Button>(R.id.btnZazeni).setOnClickListener {
            val imena = kraji.filter { it.izbran }.joinToString { it.ime }
            Toast.makeText(this, imena, Toast.LENGTH_SHORT).show()
        }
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