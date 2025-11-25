package mx.edu.utng.arg.firebaseexample.data

/**
 * data class Note
 *
 * Una data class es una clase diseñada para representar datos.
 * En español: es una "caja" donde guardamos información.
 *
 * ¿Qué la hace especial?
 * Kotlin automáticamente genera por ti:
 *  - equals()     → comparar dos notas
 *  - hashCode()   → identificarlas en listas
 *  - toString()   → imprimir bonito
 *  - copy()       → clonar un objeto cambiando algunos campos
 *
 * Perfecto para modelos de datos: JSON, BD, API, etc.
 */
data class Note(

    /**
     * ID de la nota
     *
     * Este campo NO lo escribimos nosotros al crear la nota.
     * Firestore lo genera automáticamente cuando hacemos ".add()".
     *
     * ⚠️ Necesario para:
     *  - Identificar la nota
     *  - Actualizar
     *  - Eliminar
     *
     * Ejemplo:
     * note.id = "a3GHTYUBK"
     */
    var id: String = "",

    /**
     * Título de la nota
     *
     * Texto visible en la UI.
     */
    var title: String = "",

    /**
     * Contenido de la nota
     *
     * El "cuerpo" o descripción.
     */
    var content: String = ""
)
