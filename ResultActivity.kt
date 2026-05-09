package com.example.consulta

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ResultActivity : AppCompatActivity() {
    private val TAG = "PruebaConsola"
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_result)
        
        dbHelper = DatabaseHelper(this)
        
        setupEdgeToEdge()
        displayData()
        setupButtons()
    }

    private fun setupEdgeToEdge() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun displayData() {
        val servicio = intent.getStringExtra("SERVICIO") ?: ""
        val turno = intent.getStringExtra("TURNO") ?: ""

        Log.d(TAG, "=== INICIANDO PRUEBA DE CONSULTA ===")
        Log.d(TAG, "Servicio solicitado: $servicio")
        Log.d(TAG, "Turno solicitado: $turno")

        findViewById<TextView>(R.id.tvSelectedServicio).text = getString(R.string.label_servicio, servicio)
        findViewById<TextView>(R.id.tvSelectedTurno).text = getString(R.string.label_turno, turno)

        populateNurseList(servicio, turno)
    }

    private fun populateNurseList(servicio: String, turno: String) {
        val listContainer = findViewById<LinearLayout>(R.id.listEnfermeros)
        listContainer.removeAllViews()

        // Mostrar un indicador de carga o mensaje mientras se obtienen los datos
        val loadingText = TextView(this).apply {
            text = "Cargando enfermeros..."
            setPadding(16, 32, 16, 32)
            textAlignment = View.TEXT_ALIGNMENT_CENTER
        }
        listContainer.addView(loadingText)

        dbHelper.getEnfermeros(servicio, turno) { enfermeros ->
            listContainer.removeAllViews()
            Log.d(TAG, "Cantidad de resultados encontrados: ${enfermeros.size}")

            if (enfermeros.isEmpty()) {
                Log.d(TAG, "Resultado: No se encontraron enfermeros.")
                val emptyText = TextView(this).apply {
                    text = getString(R.string.msg_no_enfermeros)
                    setPadding(16, 32, 16, 32)
                    textAlignment = View.TEXT_ALIGNMENT_CENTER
                    setTextColor(Color.GRAY)
                }
                listContainer.addView(emptyText)
            } else {
                Log.d(TAG, "Listado de enfermeros extraídos:")
                for (nombre in enfermeros) {
                    Log.d(TAG, "- $nombre")
                    // Add Nurse Name
                    val textView = TextView(this).apply {
                        text = nombre
                        textSize = 16f
                        setPadding(16, 24, 16, 24)
                        setTextColor(resources.getColor(R.color.text_main, null))
                    }
                    listContainer.addView(textView)

                    // Add Divider
                    val divider = View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            2
                        )
                        setBackgroundColor(Color.LTGRAY)
                    }
                    listContainer.addView(divider)
                }
            }
            Log.d(TAG, "=== FIN DE LA PRUEBA ===")
        }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnNuevaConsulta).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnSalir).setOnClickListener {
            finishAffinity()
        }
    }
}