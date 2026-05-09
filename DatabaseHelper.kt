package com.example.consulta

import com.google.firebase.firestore.FirebaseFirestore

class DatabaseHelper(context: android.content.Context? = null) {
    private val db = FirebaseFirestore.getInstance()
    
    // Nombres de colección y campos en Firestore (Ajustados a tus imágenes)
    private val COLLECTION_ENFERMEROS = "Enfermeros"
    private val FIELD_NOMBRE = "Nombre"
    private val FIELD_SERVICIO = "Sector"
    private val FIELD_TURNO = "Turno"

    fun getEnfermeros(servicio: String, turno: String, onResult: (List<String>) -> Unit) {
        val query = if (turno == "Todos") {
            db.collection(COLLECTION_ENFERMEROS)
                .whereEqualTo(FIELD_SERVICIO, servicio)
        } else {
            db.collection(COLLECTION_ENFERMEROS)
                .whereEqualTo(FIELD_SERVICIO, servicio)
                .whereEqualTo(FIELD_TURNO, turno)
        }

        query.get()
            .addOnSuccessListener { documents ->
                val list = mutableListOf<String>()
                for (document in documents) {
                    val nombre = document.getString(FIELD_NOMBRE)
                    if (nombre != null) list.add(nombre)
                }
                // Ordenamos la lista localmente para evitar la necesidad de crear índices compuestos en Firebase
                onResult(list.sorted())
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("DatabaseHelper", "Error al obtener datos de Firebase", exception)
                onResult(emptyList())
            }
    }

    // Obtener lista de Sectores dinámicamente
    fun getSectoresList(onResult: (List<String>) -> Unit) {
        db.collection("Sectores").get()
            .addOnSuccessListener { documents ->
                val list = documents.mapNotNull { it.getString("Nombre") }
                onResult(list.sorted())
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("DatabaseHelper", "Error al obtener sectores", exception)
                onResult(emptyList())
            }
    }

    // Obtener lista de Turnos dinámicamente
    fun getTurnosList(onResult: (List<String>) -> Unit) {
        db.collection("Turnos").get()
            .addOnSuccessListener { documents ->
                val list = documents.mapNotNull { it.getString("Nombre") }
                onResult(list.sorted())
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("DatabaseHelper", "Error al obtener turnos", exception)
                onResult(emptyList())
            }
    }

    // Función para probar la conexión y ver si hay datos en la colección
    fun testConnection(onComplete: (Boolean, Int, String) -> Unit) {
        db.collection(COLLECTION_ENFERMEROS).limit(1).get()
            .addOnSuccessListener { documents ->
                onComplete(true, documents.size(), "Conexión exitosa")
            }
            .addOnFailureListener { exception ->
                onComplete(false, 0, exception.message ?: "Error desconocido")
            }
    }

    // Funciones de compatibilidad por si se usan en otros lados
    fun getServicios(): List<String> = emptyList()
    fun getTurnos(): List<String> = emptyList()
}
