package com.example.consulta

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        dbHelper = DatabaseHelper(this)
        
        // --- PRUEBA DE CONEXIÓN ---
        dbHelper.testConnection { success, count, message ->
            if (success) {
                android.util.Log.d("TestFirebase", "Conexión exitosa. Documentos encontrados: $count")
                if (count == 0) {
                    Toast.makeText(this, "Conectado a Firebase, pero la colección está vacía", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "¡Conexión a Firebase OK!", Toast.LENGTH_SHORT).show()
                }
            } else {
                android.util.Log.e("TestFirebase", "Error de conexión: $message")
                Toast.makeText(this, "Error de conexión: $message", Toast.LENGTH_LONG).show()
            }
        }
        
        setupEdgeToEdge()
        setupDropdowns()
        setupButtons()
    }

    private fun setupEdgeToEdge() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupDropdowns() {
        // Usamos nombres SIN ACENTOS para coincidir exactamente con tu base de datos (Sector: "Clinica Medica")
        val servicios = listOf("Clinica Medica", "Cirugia", "Terapia Intensiva", "Urgencias")
        val turnos = listOf("Mañana", "Tarde", "Noche", "SADOFE", "Todos")

        val adapterServicios = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, servicios)
        val adapterTurnos = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, turnos)

        findViewById<AutoCompleteTextView>(R.id.autoCompleteServicio).setAdapter(adapterServicios)
        findViewById<AutoCompleteTextView>(R.id.autoCompleteTurno).setAdapter(adapterTurnos)
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnConsultar).setOnClickListener {
            val servicio = findViewById<AutoCompleteTextView>(R.id.autoCompleteServicio).text.toString()
            val turno = findViewById<AutoCompleteTextView>(R.id.autoCompleteTurno).text.toString()

            if (servicio.isNotEmpty() && turno.isNotEmpty()) {
                val intent = Intent(this, ResultActivity::class.java).apply {
                    putExtra("SERVICIO", servicio)
                    putExtra("TURNO", turno)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, getString(R.string.error_seleccione_opciones), Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }
}