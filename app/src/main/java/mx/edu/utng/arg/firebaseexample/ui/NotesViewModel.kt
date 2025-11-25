package mx.edu.utng.arg.firebaseexample.ui

// Importamos las clases necesarias
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Importamos nuestras clases internas del proyecto
import mx.edu.utng.arg.firebaseexample.data.Note
import mx.edu.utng.arg.firebaseexample.data.NoteRepository

/**
 * NotesViewModel
 *
 * Esta clase actúa como "puente" entre la Vista (pantallas Compose)
 * y los datos almacenados en Firebase.
 *
 * 🔥 Resumen:
 * - Se encarga de pedir datos al repositorio.
 * - Expone los datos a la interfaz de usuario.
 * - Controla la lógica (agregar, actualizar y eliminar).
 *
 * Este patrón se llama MVVM:
 * M  → Model (datos)
 * V  → View (UI Jetpack Compose)
 * VM → ViewModel (lógica)
 */
class NotesViewModel : ViewModel() {

    /**
     * Creamos una instancia del repositorio.
     * Este repositorio es el responsable de comunicarse con Firestore,
     * es decir, es quien realmente lee y escribe en la base de datos.
     *
     * ⚠️ Importante:
     * El ViewModel NO debe saber cómo funciona Firebase internamente,
     * solo debe decir: "agrega esta nota", "borra esta nota".
     */
    private val repo = NoteRepository()

    /**
     * StateFlow es una forma “moderna” de manejar estados reactivos
     * similar a LiveData pero más flexible.
     *
     * 🔹 MutableStateFlow → Variable interna modificable
     * 🔹 StateFlow → versión pública que el UI puede observar, pero no modificar.
     *
     * De esta forma evitamos que la UI cambie los datos directamente.
     */
    private val _notes = MutableStateFlow<List<Note>>(emptyList())

    /**
     * Exponemos la versión pública de la lista de notas.
     * Esta lista será observada por la pantalla Compose.
     *
     * Cada vez que se actualizan datos,
     * el StateFlow emite los nuevos valores y el UI se refresca automáticamente.
     */
    val notes: StateFlow<List<Note>> = _notes

    /**
     * Firestore permite escuchar cambios en tiempo real.
     * ListenerRegistration sirve para guardar la referencia del listener
     * y poder cancelarlo cuando ya no se necesite.
     */
    private var listener: ListenerRegistration? = null

    /**
     * El bloque init se ejecuta al momento de crear el ViewModel.
     * Aquí activamos el listener en tiempo real de Firebase.
     *
     * 🔥 ¿Qué significa?
     * Si alguien agrega, edita o elimina una nota desde:
     *  - otro teléfono
     *  - otra instancia de la app
     *  - Firebase console
     *
     * Automáticamente, nuestro StateFlow se actualiza y la UI cambia sola.
     */
    init {
        // Nos suscribimos al "stream" de Firestore:
        listener = repo.addNotesListener { list ->
            _notes.value = list // Actualizamos el estado → UI se refresca
        }
    }

    /**
     * Método público para insertar una nota nueva.
     *
     * ❗IMPORTANTE:
     * viewModelScope.launch --> ejecuta una corrutina.
     *
     * ¿Qué es una corrutina?
     * Es una forma de ejecutar tareas SIN bloquear la interfaz.
     * Así, aunque la conexión sea lenta,
     * el usuario puede seguir usando la app sin que se congele.
     */
    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val res = repo.addNote(
                Note(
                    title = title,
                    content = content
                )
            )
            // opcional: podríamos manejar errores si res indica fallo
        }
    }

    /**
     * Método para ediciones.
     *
     * Recibe un objeto Note completo.
     *
     * 🔥 Aquí la app ya tiene el ID del documento de Firestore,
     * porque lo asignó el repositorio al crear la nota.
     */
    fun updateNote(note: Note) {
        viewModelScope.launch {
            repo.updateNote(note)
        }
    }

    /**
     * Método para borrar una nota.
     *
     * Recibe el ID del documento a eliminar.
     *
     * Así no necesitamos traer toda la nota completa.
     */
    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repo.deleteNote(noteId)
        }
    }

    /**
     * onCleared() se ejecuta cuando el ViewModel se destruye.
     *
     * ⚠️ Si no eliminamos el listener,
     * Firebase seguiría escuchando cambios,
     * generando fugas de memoria (memory leaks).
     *
     * Por eso siempre se debe remover.
     */
    override fun onCleared() {
        listener?.remove()
        super.onCleared()
    }
}
