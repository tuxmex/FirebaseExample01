package mx.edu.utng.arg.firebaseexample

// ComponentActivity: Contenedor de Compose, es la "pantalla" principal Android
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

// Permite obtener un ViewModel sin crearlo manualmente
import androidx.activity.viewModels

// Componentes Jetpack Compose
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Importamos nuestro ViewModel
import mx.edu.utng.arg.firebaseexample.ui.NotesViewModel


/**
 * MAINACTIVITY
 *
 * 📱 Es la "puerta de entrada" de la aplicación.
 * Aquí se muestra la pantalla inicial con Jetpack Compose.
 *
 * Tiene 2 funciones principales:
 * 1️⃣ Crear la UI con setContent {}
 * 2️⃣ Mantener el ViewModel vivo mientras la Activity lo esté
 */
class MainActivity : ComponentActivity() {

    /**
     * Creamos el ViewModel usando 'by viewModels()'
     * 🔥 IMPORTANTE:
     * Android crea el ViewModel y lo conserva para que no se pierda
     * cuando el usuario rota la pantalla o minimiza la app.
     */
    private val vm: NotesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /**
         * setContent{}
         * 👉 Define toda la interfaz usando Jetpack Compose.
         * No hay XML, toda la UI son funciones.
         */
        setContent {
            MaterialTheme {
                NotesScreen(vm = vm)
            }
        }
    }
}
@Composable
fun NotesScreen(vm: NotesViewModel) {

    /**
     * StateFlow del ViewModel → Compose
     *
     * collectAsState():
     * - Escucha automáticamente cambios
     * - Si Firebase manda nuevas notas → UI se repinta
     *
     * Es la magia de reactividad en Compose 🔥
     */
    val notes by vm.notes.collectAsState()

    /**
     * remember → Guardamos valores locales mientras se escribe
     * mutableStateOf → tipo de dato reactivo
     *
     * Si el usuario cambia el texto → la UI se repinta
     */
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    // Layout vertical
    Column(
        modifier = Modifier
            .fillMaxSize()      // Ocupa toda la pantalla
            .padding(16.dp)     // Margen
    ) {

        Text(text = "Notas (Firestore)")

        Spacer(modifier = Modifier.height(8.dp))

        /**
         * Campo titulo:
         * value → lo que se ve
         * onValueChange → qué pasa cuando el usuario escribe
         */
        OutlinedTextField(
            value = title,
            onValueChange = { title = it }, // Se guarda el nuevo valor
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        /**
         * Campo contenido (cuerpo de la nota)
         */
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Contenido") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))


        /**
         * Botón AGREGAR
         *
         * ✓ Validamos que el título no esté vacío
         * ✓ Enviamos a Firebase mediante el ViewModel
         */
        Button(
            onClick = {
                if (title.isNotBlank()) {
                    vm.addNote(title, content)
                    // Limpiamos campos para UX
                    title = ""
                    content = ""
                }
            }
        ) {
            Text("Agregar nota")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Lista de notas:")

        Spacer(modifier = Modifier.height(8.dp))

        /**
         * LazyColumn → lista optimizada
         * Solo dibuja los elementos visibles en pantalla
         *
         * items(lista) → crea un elemento por cada nota
         */
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(notes) { note ->
                /**
                 * NoteItem es un Composable dedicado
                 * Permite editar y borrar desde UI
                 */
                NoteItem(
                    note = note,
                    onDelete = { vm.deleteNote(note.id) }, // Eliminamos por ID
                    onUpdate = { updated ->
                        vm.updateNote(updated)              // Enviamos nota modificada
                    }
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteItem(
    note: mx.edu.utng.arg.firebaseexample.data.Note,
    onDelete: () -> Unit,
    onUpdate: (mx.edu.utng.arg.firebaseexample.data.Note) -> Unit
) {

    /**
     * Guardamos copia local modificable
     * NO tocamos el Note original directamente
     */
    var editableTitle by remember { mutableStateOf(note.title) }

    // Solo para futuras expansiones (no se usa ahora)
    var expanded by remember { mutableStateOf(false) }

    /**
     * Card → Tarjeta visual
     */
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {

        Column(modifier = Modifier.padding(12.dp)) {

            /**
             * Editable
             *
             * Cuando cambia editableTitle
             * Compose repinta el componente
             */
            OutlinedTextField(
                value = editableTitle,
                onValueChange = { editableTitle = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row {

                /**
                 * Botón GUARDAR
                 * - Copiamos el objeto note
                 * - Solo cambiamos el título
                 * - Enviamos versión actualizada al ViewModel
                 */
                Button(onClick = {
                    onUpdate(
                        note.copy(title = editableTitle)
                    )
                }) {
                    Text("Guardar")
                }

                Spacer(modifier = Modifier.width(8.dp))

                /**
                 * Botón ELIMINAR
                 * - Ejecuta callback proporcionado desde NotesScreen
                 */
                Button(onClick = onDelete) {
                    Text("Eliminar")
                }
            }
        }
    }
}
