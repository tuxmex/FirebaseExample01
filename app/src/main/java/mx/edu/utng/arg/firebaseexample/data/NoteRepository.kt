package mx.edu.utng.arg.firebaseexample.data

// Librerías de Firebase necesarias para leer, escribir y escuchar datos.
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// await() convierte llamadas Firebase a tareas suspendidas (coroutines)
import kotlinx.coroutines.tasks.await

/**
 * 💾 CLASE REPOSITORY
 *
 * En arquitectura MVVM:
 * View → UI (Compose)                 NO toca datos
 * ViewModel → Lógica de la pantalla  NO toca Firebase
 * Repository → Acceso a los datos (Firebase, REST, Room, Mongo, etc.)
 *
 * El Repository actúa como “cajero del banco” 🏦:
 * - La UI le pide algo,
 * - él va a Firebase,
 * - trae/actualiza lo que corresponde.
 *
 * Así aislamos la lógica → el día que tú cambies Firebase por Mongo u otro,
 * NO tienes que tocar la UI ni el ViewModel.
 */
class NoteRepository {

    /**
     * Obtenemos una instancia global de Firestore.
     * FirebaseFirestore.getInstance()
     * 🔥 Siempre devuelve la misma instancia (patrón singleton)
     */
    private val db = FirebaseFirestore.getInstance()

    /**
     * "collection" es como una tabla.
     * Aquí decimos: quieres trabajar con la colección llamada "notes"
     * Es como decir:
     * SELECT * FROM notes
     */
    private val collection = db.collection("notes")
    suspend fun addNote(note: Note): Result<String> {
        return try {

            /**
             * .add() → crea un nuevo documento con ID automático
             *
             * mapOf → convierte el objeto Note a un mapa clave-valor
             * 🔥 Solo guardamos campos, NO el id
             *
             * await() → convierte Firebase Promise a coroutine
             * → Espera el resultado SIN congelar la app
             */
            val docRef = collection.add(
                mapOf(
                    "title" to note.title,
                    "content" to note.content
                )
            ).await()

            /**
             * Retornamos el ID del documento Firestore
             * (Muy importante para poder actualizar o borrar luego)
             */
            Result.success(docRef.id)
        } catch (e: Exception) {
            // Cualquier error → devolvemos Failure
            Result.failure(e)
        }
    }
    suspend fun updateNote(note: Note): Result<Unit> {
        return try {

            /**
             * Validación básica:
             * No podemos actualizar documentos sin ID.
             */
            if (note.id.isBlank())
                return Result.failure(IllegalArgumentException("ID vacío"))

            /**
             * Usamos document(id) → accedemos al documento exacto
             * .set() → reemplaza el contenido completo
             *
             * ⚠️ Aquí:
             * Si agregas más campos en el futuro (ej. fecha),
             * debes incluirlos en el map
             */
            collection.document(note.id)
                .set(
                    mapOf(
                        "title" to note.title,
                        "content" to note.content
                    )
                )
                .await() // esperamos a que termine

            Result.success(Unit) // Operación ok
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun deleteNote(noteId: String): Result<Unit> {
        return try {
            /**
             * .delete() → elimina el documento
             */
            collection.document(noteId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun getAllNotesOnce(): Result<List<Note>> {
        return try {

            /**
             * .get() obtiene todos los documentos
             * snapshot = resultado de la consulta
             */
            val snapshot = collection.get().await()

            /**
             * Convertimos cada documento Firestore a nuestra clase Note
             * 🔥 Si un campo viene nulo → usamos "" para evitar crasheos
             */
            val notes = snapshot.documents.map { doc ->
                Note(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    content = doc.getString("content") ?: ""
                )
            }

            Result.success(notes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    fun addNotesListener(onChange: (List<Note>) -> Unit): ListenerRegistration {

        /**
         * addSnapshotListener:
         * Cada vez que la colección "notes" cambia,
         * se dispara este callback.
         */
        return collection.addSnapshotListener { snap, err ->

            // Si hubo error, salimos
            if (err != null) {
                // Aquí podrías mostrar Toast/log
                return@addSnapshotListener
            }

            /**
             * snap.documents → lista de documentos
             * map → convertimos a nuestro modelo Note
             */
            val notes = snap?.documents?.map { doc ->
                Note(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    content = doc.getString("content") ?: ""
                )
            } ?: emptyList()

            /**
             * Devolvemos la lista al caller (normalmente el ViewModel)
             */
            onChange(notes)
        }
    }
}
