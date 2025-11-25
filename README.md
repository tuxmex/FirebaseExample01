# 📱 Aplicación de Notas con Firebase Firestore

## 🎯 Descripción del Proyecto

Esta es una aplicación Android moderna que permite a los usuarios **crear, leer, actualizar y eliminar notas** (operaciones CRUD) utilizando **Firebase Firestore** como base de datos en la nube. La aplicación está construida con **Jetpack Compose** para la interfaz de usuario y sigue el patrón de arquitectura **MVVM** (Model-View-ViewModel).

### 🌟 Características Principales

- ✅ Crear notas con título y contenido
- ✅ Editar notas existentes en tiempo real
- ✅ Eliminar notas
- ✅ Sincronización automática con Firebase
- ✅ Actualizaciones en tiempo real (si cambias algo desde otro dispositivo, se refleja instantáneamente)
- ✅ Interfaz moderna con Material Design 3

---

## 🏗️ Arquitectura del Proyecto

Este proyecto implementa el patrón **MVVM** (Model-View-ViewModel), que es como organizar una cocina profesional:

```
┌─────────────────────────────────────────────────────┐
│                    VIEW (UI)                        │
│              MainActivity.kt                        │
│         (Jetpack Compose - Pantallas)              │
│                                                     │
│  "El mesero que toma pedidos del cliente"          │
└────────────────┬────────────────────────────────────┘
                 │
                 ↓
┌─────────────────────────────────────────────────────┐
│                  VIEWMODEL                          │
│             NotesViewModel.kt                       │
│        (Lógica de negocio y estados)               │
│                                                     │
│  "El chef que coordina todo en la cocina"          │
└────────────────┬────────────────────────────────────┘
                 │
                 ↓
┌─────────────────────────────────────────────────────┐
│                 REPOSITORY                          │
│             NoteRepository.kt                       │
│       (Comunicación con Firebase)                  │
│                                                     │
│  "El despensero que trae ingredientes"             │
└────────────────┬────────────────────────────────────┘
                 │
                 ↓
┌─────────────────────────────────────────────────────┐
│                    MODEL                            │
│                  Note.kt                            │
│            (Estructura de datos)                    │
│                                                     │
│  "La receta que define qué es un platillo"         │
└─────────────────────────────────────────────────────┘
                 │
                 ↓
          ┌──────────────┐
          │   Firebase   │
          │  Firestore   │
          │   (Nube)     │
          └──────────────┘
```

### ¿Por qué MVVM?

**Ventajas de esta arquitectura:**

1. **Separación de responsabilidades**: Cada capa tiene un trabajo específico
2. **Testeable**: Puedes probar cada parte de forma independiente
3. **Mantenible**: Si cambias Firebase por MongoDB, solo modificas el Repository
4. **Escalable**: Es fácil agregar nuevas funcionalidades

---

## 📋 Requisitos Previos

Antes de comenzar, asegúrate de tener instalado:

- **Android Studio** (versión Ladybug | 2024.2.1 o superior)
- **JDK 11** o superior
- **Cuenta de Google** (para acceder a Firebase Console)
- **Conocimientos básicos de**:
  - Kotlin
  - Jetpack Compose
  - Coroutines
  - Conceptos de bases de datos

---

## 🔥 Configuración de Firebase

### Paso 1: Crear un Proyecto en Firebase

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Haz clic en **"Agregar proyecto"**
3. Dale un nombre a tu proyecto (ej: `NotasApp`)
4. (Opcional) Activa Google Analytics
5. Espera a que se cree el proyecto

### Paso 2: Registrar tu App Android

1. En el panel de Firebase, haz clic en el ícono de Android
2. Ingresa el **nombre del paquete**: `mx.edu.utng.arg.firebaseexample`
   - ⚠️ **Importante**: Debe coincidir exactamente con el `applicationId` en tu `build.gradle.kts`
3. (Opcional) Ingresa un apodo para la app
4. Haz clic en **"Registrar app"**

### Paso 3: Descargar el archivo de configuración

1. Descarga el archivo `google-services.json`
2. Colócalo en la carpeta `app/` de tu proyecto Android
   ```
   tu-proyecto/
   ├── app/
   │   ├── google-services.json  ← Aquí va el archivo
   │   ├── build.gradle.kts
   │   └── src/
   ```

### Paso 4: Habilitar Firestore

1. En Firebase Console, ve a **"Build"** → **"Firestore Database"**
2. Haz clic en **"Crear base de datos"**
3. Selecciona **"Iniciar en modo de prueba"** (para desarrollo)
   - ⚠️ **Nota de seguridad**: En producción, debes configurar reglas de seguridad adecuadas
4. Selecciona una ubicación (ej: `us-central1`)
5. Haz clic en **"Habilitar"**

### Paso 5: Configurar Reglas de Seguridad (Temporal para desarrollo)

En la pestaña **"Reglas"** de Firestore, coloca:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;  // ⚠️ Solo para desarrollo
    }
  }
}
```

**⚠️ Advertencia**: Esta regla permite que cualquiera lea y escriba en tu base de datos. Es **solo para desarrollo**. En producción, implementa autenticación y reglas apropiadas.

---

## 📁 Estructura del Proyecto

```
app/src/main/java/mx/edu/utng/arg/firebaseexample/
│
├── 📦 data/                          # Capa de datos
│   ├── Note.kt                       # Modelo de datos
│   └── NoteRepository.kt             # Acceso a Firebase
│
├── 🎨 ui/                            # Capa de presentación
│   └── NotesViewModel.kt             # Lógica de la pantalla
│
├── 🏠 MainActivity.kt                # Actividad principal
└── 📱 App.kt                         # Clase Application
```

---

## 🚀 Paso a Paso de la Implementación

### PASO 1: Configurar las Dependencias

#### 1.1 Archivo `libs.versions.toml`

Este archivo centraliza todas las versiones de las bibliotecas:

```toml
[versions]
activityCompose = "1.12.0"
agp = "8.12.3"
composeBom = "2025.11.01"
coreKtx = "1.17.0"
firebaseBom = "34.6.0"
kotlin = "2.2.21"
kotlinxCoroutinesAndroid = "1.10.2"
lifecycleRuntimeKtx = "2.10.0"
lifecycleViewmodelCompose = "2.10.0"
googleServices = "4.4.4"

[libraries]
# Compose
activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activityCompose" }
compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
material3 = { module = "androidx.compose.material3:material3" }

# Firebase
firebase-bom = { module = "com.google.firebase:firebase-bom", version.ref = "firebaseBom" }
firebase-firestore-ktx = { module = "com.google.firebase:firebase-firestore" }
firebase-analytics = { module = "com.google.firebase:firebase-analytics" }

# Coroutines
kotlinx-coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "kotlinxCoroutinesAndroid" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

**📚 Explicación**: 
- `versions`: Define números de versión reutilizables
- `libraries`: Referencias a las bibliotecas con sus versiones
- `plugins`: Plugins de Gradle necesarios

#### 1.2 Archivo `build.gradle.kts` (nivel de proyecto)

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.google.services) apply false
}
```

**📚 Explicación**: 
- `apply false`: Los plugins se declaran pero no se aplican aquí
- Se aplicarán en el módulo `app`

#### 1.3 Archivo `build.gradle.kts` (módulo app)

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services)  // ← Procesa google-services.json
}

dependencies {
    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore.ktx)
    implementation(libs.firebase.analytics)
    
    // Compose
    implementation(libs.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.material3)
    
    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
}
```

**📚 Explicación**:
- `firebase-bom`: Bill of Materials, asegura compatibilidad entre librerías Firebase
- `firebase-firestore-ktx`: Extensiones de Kotlin para Firestore
- `kotlinx-coroutines-android`: Para operaciones asíncronas

---

### PASO 2: Crear el Modelo de Datos

**Archivo: `data/Note.kt`**

```kotlin
package mx.edu.utng.arg.firebaseexample.data

data class Note(
    var id: String = "",        // Generado por Firestore
    var title: String = "",     // Título de la nota
    var content: String = ""    // Contenido de la nota
)
```

**📚 Conceptos importantes**:

1. **¿Qué es una `data class`?**
   - Una clase especial de Kotlin diseñada para almacenar datos
   - Kotlin genera automáticamente: `equals()`, `hashCode()`, `toString()`, `copy()`

2. **¿Por qué `var` y no `val`?**
   - Necesitamos modificar el `id` después de crear la nota
   - Firestore asigna el ID cuando guardamos el documento

3. **Valores por defecto**
   - `= ""`: Permite crear un objeto vacío: `Note()`
   - Útil cuando el usuario aún no ha escrito nada

**🔍 Ejemplo práctico**:
```kotlin
// Crear una nota nueva
val nota1 = Note(title = "Compras", content = "Leche, Pan, Huevos")

// Firestore le asigna un ID
nota1.id = "abc123xyz"

// Copiar una nota modificando solo el título
val nota2 = nota1.copy(title = "Lista del súper")
```

---

### PASO 3: Crear el Repository (Acceso a Datos)

**Archivo: `data/NoteRepository.kt`**

Este es el "intermediario" entre tu app y Firebase.

#### 3.1 Configuración inicial

```kotlin
class NoteRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("notes")
}
```

**📚 Explicación**:
- `FirebaseFirestore.getInstance()`: Obtiene la instancia única de Firestore (patrón Singleton)
- `collection("notes")`: Apunta a la colección llamada "notes" en Firestore
  - Piensa en una colección como una "tabla" en SQL

#### 3.2 Agregar una nota

```kotlin
suspend fun addNote(note: Note): Result<String> {
    return try {
        val docRef = collection.add(
            mapOf(
                "title" to note.title,
                "content" to note.content
            )
        ).await()
        
        Result.success(docRef.id)  // Retornamos el ID generado
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

**📚 Conceptos importantes**:

1. **`suspend fun`**: 
   - Función que puede pausarse y reanudarse
   - Debe ejecutarse dentro de una coroutine
   - No congela la UI mientras espera respuesta de Firebase

2. **`.add()`**:
   - Crea un nuevo documento con ID automático
   - Firebase genera un ID único (ej: "a3GHTYUBK")

3. **`mapOf()`**:
   - Convierte el objeto a pares clave-valor
   - Firestore guarda JSON

4. **`.await()`**:
   - Convierte una Promise de Firebase a coroutine de Kotlin
   - Espera el resultado sin bloquear el hilo principal

5. **`Result<T>`**:
   - Contenedor que puede tener éxito o fallar
   - Evita usar excepciones para control de flujo

**🔍 Flujo de ejecución**:
```
Usuario presiona "Guardar"
    ↓
ViewModel llama addNote()
    ↓
Repository convierte Note a Map
    ↓
Firebase guarda el documento
    ↓
Firebase devuelve el ID generado
    ↓
Repository retorna Result.success(id)
    ↓
ViewModel actualiza la lista
    ↓
UI se refresca automáticamente
```

#### 3.3 Actualizar una nota

```kotlin
suspend fun updateNote(note: Note): Result<Unit> {
    return try {
        if (note.id.isBlank())
            return Result.failure(IllegalArgumentException("ID vacío"))
        
        collection.document(note.id)
            .set(mapOf(
                "title" to note.title,
                "content" to note.content
            ))
            .await()
        
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

**📚 Explicación**:
- `.document(id)`: Apunta a un documento específico
- `.set()`: Reemplaza el contenido completo del documento
- Validamos que el ID no esté vacío (no podemos actualizar sin ID)

#### 3.4 Eliminar una nota

```kotlin
suspend fun deleteNote(noteId: String): Result<Unit> {
    return try {
        collection.document(noteId)
            .delete()
            .await()
        
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

**📚 Explicación**:
- `.delete()`: Elimina el documento de Firestore
- Es una operación irreversible
- El listener automáticamente notificará el cambio

#### 3.5 Obtener todas las notas (una vez)

```kotlin
suspend fun getAllNotesOnce(): Result<List<Note>> {
    return try {
        val snapshot = collection.get().await()
        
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
```

**📚 Explicación**:
- `.get()`: Obtiene todos los documentos de la colección
- `snapshot.documents`: Lista de documentos obtenidos
- `.map{}`: Convierte cada documento Firestore a objeto `Note`
- `?: ""`: Operador Elvis, si viene `null` usa string vacío

#### 3.6 Listener en tiempo real (¡La magia de Firebase!)

```kotlin
fun addNotesListener(onChange: (List<Note>) -> Unit): ListenerRegistration {
    return collection.addSnapshotListener { snap, err ->
        if (err != null) return@addSnapshotListener
        
        val notes = snap?.documents?.map { doc ->
            Note(
                id = doc.id,
                title = doc.getString("title") ?: "",
                content = doc.getString("content") ?: ""
            )
        } ?: emptyList()
        
        onChange(notes)  // Notificamos los cambios
    }
}
```

**📚 Conceptos importantes**:

1. **`addSnapshotListener`**:
   - Se ejecuta cada vez que hay cambios en la colección
   - ¡Automático! No necesitas recargar

2. **`onChange: (List<Note>) -> Unit`**:
   - Es una función callback
   - El Repository llama a esta función cuando hay cambios

3. **`ListenerRegistration`**:
   - Referencia al listener
   - Permite cancelarlo cuando ya no se necesita (importante para evitar memory leaks)

**🔍 Ejemplo del flujo**:
```
App se inicia
    ↓
ViewModel crea listener
    ↓
Usuario A agrega una nota desde su celular
    ↓
Firestore detecta el cambio
    ↓
Listener se dispara automáticamente
    ↓
Repository convierte documentos a List<Note>
    ↓
Llama a onChange() con la lista actualizada
    ↓
ViewModel actualiza el StateFlow
    ↓
Compose repinta la UI
    ↓
Usuario B ve la nueva nota ¡SIN recargar la app!
```

---

### PASO 4: Crear el ViewModel (Lógica de Negocio)

**Archivo: `ui/NotesViewModel.kt`**

El ViewModel es el "cerebro" de la pantalla.

```kotlin
class NotesViewModel : ViewModel() {
    private val repo = NoteRepository()
    
    // Estado privado modificable
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    
    // Estado público de solo lectura
    val notes: StateFlow<List<Note>> = _notes
    
    private var listener: ListenerRegistration? = null
    
    init {
        // Activamos el listener al crear el ViewModel
        listener = repo.addNotesListener { list ->
            _notes.value = list
        }
    }
    
    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            repo.addNote(Note(title = title, content = content))
        }
    }
    
    fun updateNote(note: Note) {
        viewModelScope.launch {
            repo.updateNote(note)
        }
    }
    
    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repo.deleteNote(noteId)
        }
    }
    
    override fun onCleared() {
        listener?.remove()  // Limpiamos el listener
        super.onCleared()
    }
}
```

**📚 Conceptos importantes**:

#### 4.1 StateFlow vs MutableStateFlow

```kotlin
private val _notes = MutableStateFlow<List<Note>>(emptyList())  // Privado
val notes: StateFlow<List<Note>> = _notes                        // Público
```

**¿Por qué dos variables?**

- **Principio de encapsulamiento**: La UI no debe modificar datos directamente
- **_notes** (privado): Solo el ViewModel puede modificarlo
- **notes** (público): La UI solo puede leerlo

**Analogía**: 
- `_notes` es como la cocina (solo el chef entra)
- `notes` es como la ventana de la cocina (los meseros ven los platillos listos)

#### 4.2 viewModelScope

```kotlin
viewModelScope.launch {
    // Código asíncrono aquí
}
```

**¿Qué es?**
- Un scope de coroutines vinculado al ciclo de vida del ViewModel
- Si el ViewModel se destruye, las coroutines se cancelan automáticamente
- Previene memory leaks

**Sin viewModelScope** (❌ Mal):
```kotlin
fun addNote(title: String, content: String) {
    repo.addNote(Note(title = title, content = content))  // ❌ Error: suspending function
}
```

**Con viewModelScope** (✅ Bien):
```kotlin
fun addNote(title: String, content: String) {
    viewModelScope.launch {
        repo.addNote(Note(title = title, content = content))  // ✅ Funciona
    }
}
```

#### 4.3 onCleared()

```kotlin
override fun onCleared() {
    listener?.remove()
    super.onCleared()
}
```

**¿Por qué es importante?**
- Se ejecuta cuando el ViewModel se destruye
- Debemos remover el listener de Firebase
- Si no lo hacemos → memory leak (fuga de memoria)

**Analogía**: Es como apagar las luces al salir de una habitación.

---

### PASO 5: Crear la UI con Jetpack Compose

**Archivo: `MainActivity.kt`**

#### 5.1 MainActivity (Punto de entrada)

```kotlin
class MainActivity : ComponentActivity() {
    private val vm: NotesViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                NotesScreen(vm = vm)
            }
        }
    }
}
```

**📚 Explicación**:
- `by viewModels()`: Delegado que crea y mantiene el ViewModel
- `setContent{}`: Define la UI con Compose (sin XML)
- `MaterialTheme`: Aplica estilos de Material Design 3

#### 5.2 Pantalla Principal

```kotlin
@Composable
fun NotesScreen(vm: NotesViewModel) {
    val notes by vm.notes.collectAsState()
    
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Notas (Firestore)")
        
        // Campo de título
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Campo de contenido
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Contenido") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Botón agregar
        Button(onClick = {
            if (title.isNotBlank()) {
                vm.addNote(title, content)
                title = ""
                content = ""
            }
        }) {
            Text("Agregar nota")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(text = "Lista de notas:")
        
        // Lista de notas
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(notes) { note ->
                NoteItem(
                    note = note,
                    onDelete = { vm.deleteNote(note.id) },
                    onUpdate = { updated -> vm.updateNote(updated) }
                )
            }
        }
    }
}
```

**📚 Conceptos importantes**:

#### 5.2.1 collectAsState()

```kotlin
val notes by vm.notes.collectAsState()
```

**¿Qué hace?**
- Convierte un `StateFlow` a un `State` de Compose
- Compose se suscribe automáticamente
- Cuando `_notes.value` cambia → Compose recompone la UI

**Flujo de reactividad**:
```
Firebase notifica cambio
    ↓
Repository actualiza _notes.value
    ↓
StateFlow emite nuevo valor
    ↓
collectAsState() detecta el cambio
    ↓
Compose recompone NotesScreen
    ↓
La UI muestra las notas actualizadas
```

#### 5.2.2 remember y mutableStateOf

```kotlin
var title by remember { mutableStateOf("") }
```

**¿Qué es?**
- `mutableStateOf("")`: Estado reactivo con valor inicial vacío
- `remember`: Preserva el estado durante recomposiciones
- `by`: Delegado que permite usar `title` directamente

**Sin `remember`** (❌ Mal):
```kotlin
var title = ""  // ❌ Se pierde en cada recomposición
```

**Con `remember`** (✅ Bien):
```kotlin
var title by remember { mutableStateOf("") }  // ✅ Se mantiene
```

#### 5.2.3 LazyColumn vs Column

**LazyColumn**:
- Carga elementos bajo demanda (lazy loading)
- Eficiente para listas grandes
- Similar a RecyclerView

**Column**:
- Carga todos los elementos de inmediato
- Ineficiente para muchos elementos

**Analogía**: 
- `Column` es como poner todas las fotos en una pared
- `LazyColumn` es como un álbum de fotos donde solo ves las páginas abiertas

#### 5.3 Item de Nota (Composable individual)

```kotlin
@Composable
fun NoteItem(
    note: Note,
    onDelete: () -> Unit,
    onUpdate: (Note) -> Unit
) {
    var editableTitle by remember { mutableStateOf(note.title) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            OutlinedTextField(
                value = editableTitle,
                onValueChange = { editableTitle = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row {
                Button(onClick = {
                    onUpdate(note.copy(title = editableTitle))
                }) {
                    Text("Guardar")
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Button(onClick = onDelete) {
                    Text("Eliminar")
                }
            }
        }
    }
}
```

**📚 Explicación**:
- Cada nota tiene su propio estado local (`editableTitle`)
- `note.copy()`: Crea una copia con el título modificado
- `onUpdate` y `onDelete`: Callbacks que se ejecutan en el ViewModel

---

### PASO 6: Configurar la Aplicación

**Archivo: `App.kt`**

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
```

**📚 Explicación**:
- Se ejecuta **una sola vez** al iniciar la app
- Inicializa Firebase antes que cualquier Activity
- Usa la configuración de `google-services.json`

#### Registrar en AndroidManifest.xml

```xml
<application
    android:name=".App"
    ...>
```

**⚠️ Importante**: Si no registras la clase `App`, Firebase no se inicializará.

---

### PASO 7: Permisos y Configuración Final

**Archivo: `AndroidManifest.xml`**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    
    <!-- Permiso para internet -->
    <uses-permission android:name="android.permission.INTERNET" />
    
    <application
        android:name=".App"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:theme="@style/Theme.FirebaseExample">
        
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**📚 Explicación**:
- `INTERNET`: Necesario para conectarse a Firebase
- `android:name=".App"`: Vincula la clase Application personalizada
- `android:exported="true"`: Permite que el launcher abra la app

---

## 🎮 Cómo Ejecutar el Proyecto

### Opción 1: Emulador

1. Abre Android Studio
2. Ve a **Tools** → **Device Manager**
3. Crea un dispositivo virtual (recomendado: Pixel 6 con API 34)
4. Haz clic en el botón **Run** (▶️)
5. Espera a que la app se instale y abra

### Opción 2: Dispositivo Físico

1. Activa **Opciones de desarrollador** en tu Android:
   - Ve a **Ajustes** → **Acerca del teléfono**
   - Toca 7 veces sobre **Número de compilación**
2. Activa **Depuración USB**
3. Conecta el teléfono a la computadora
4. Autoriza la depuración en el teléfono
5. Selecciona tu dispositivo en Android Studio
6. Haz clic en **Run**

---

## 🧪 Probando la Aplicación

### Prueba 1: Crear una nota

1. Escribe un título: "Mi primera nota"
2. Escribe contenido: "Esta es una prueba"
3. Presiona **"Agregar nota"**
4. ✅ Debería aparecer en la lista inmediatamente

### Prueba 2: Editar una nota

1. Modifica el título en el campo de texto de una nota
2. Presiona **"Guardar"**
3. ✅ Los cambios se guardan en Firebase

### Prueba 3: Eliminar una nota

1. Presiona el botón **"Eliminar"** en una nota
2. ✅ La nota desaparece de la lista

### Prueba 4: Sincronización en tiempo real

1. Abre Firebase Console en tu navegador
2. Ve a **Firestore Database**
3. Agrega un documento manualmente:
   ```
   Colección: notes
   Campos:
     - title: "Nota desde Firebase"
     - content: "Prueba de sincronización"
   ```
4. ✅ La nota debería aparecer en la app **sin recargar**

### Prueba 5: Multidispositivo (Avanzado)

1. Instala la app en dos dispositivos
2. Crea una nota en el dispositivo A
3. ✅ El dispositivo B debería ver la nota automáticamente

---

## 📚 Conceptos Clave para Alumnos

### 1. ¿Qué es una Coroutine?

**Definición simple**: Una forma de ejecutar código sin congelar la app.

**Analogía**: 
Imagina que estás cocinando:
- **Sin coroutines**: Pones arroz a hervir y te quedas parado mirando la olla 30 minutos (app congelada)
- **Con coroutines**: Pones arroz a hervir y mientras preparas la ensalada (app sigue funcionando)

**Ejemplo en código**:
```kotlin
// ❌ Sin coroutines (bloquea la UI)
fun getDataWrong() {
    val data = fetchFromInternet()  // Espera 5 segundos congelando la app
    updateUI(data)
}

// ✅ Con coroutines (no bloquea)
fun getDataCorrect() {
    viewModelScope.launch {
        val data = fetchFromInternet()  // Espera sin congelar
        updateUI(data)
    }
}
```

### 2. ¿Qué es StateFlow?

**Definición**: Un contenedor de datos observable que notifica cambios.

**Analogía**: 
- Es como un canal de YouTube
- Cada vez que subes un video (cambias el valor)
- Tus suscriptores (la UI) reciben notificación

**Ejemplo**:
```kotlin
// ViewModel
private val _counter = MutableStateFlow(0)
val counter: StateFlow<Int> = _counter

fun increment() {
    _counter.value++  // Emite el nuevo valor
}

// UI (Compose)
val count by vm.counter.collectAsState()
Text("Contador: $count")  // Se actualiza automáticamente
```

### 3. ¿Por qué MVVM?

**Ventajas**:

| Sin MVVM | Con MVVM |
|----------|----------|
| Todo el código en MainActivity | Código organizado en capas |
| Difícil de testear | Fácil de testear cada parte |
| Difícil de mantener | Fácil de mantener y escalar |
| Firebase acoplado a la UI | Firebase desacoplado |

**Ejemplo del problema sin MVVM**:
```kotlin
// ❌ MainActivity hace todo (mal)
class MainActivity : AppCompatActivity() {
    override fun onCreate(...) {
        val db = FirebaseFirestore.getInstance()  // ❌ Firebase en UI
        
        button.setOnClickListener {
            db.collection("notes").add(...)  // ❌ Operaciones en UI
                .addOnSuccessListener { ... }
        }
    }
}
```

**Con MVVM**:
```kotlin
// ✅ MainActivity solo maneja UI
class MainActivity : ComponentActivity() {
    private val vm: NotesViewModel by viewModels()
    
    override fun onCreate(...) {
        setContent {
            Button(onClick = { vm.addNote(...) })  // ✅ Delega al ViewModel
        }
    }
}

// ✅ ViewModel maneja lógica
class NotesViewModel : ViewModel() {
    fun addNote(...) {
        viewModelScope.launch {
            repo.addNote(...)  // ✅ Delega al Repository
        }
    }
}

// ✅ Repository maneja datos
class NoteRepository {
    suspend fun addNote(...) {
        db.collection("notes").add(...)  // ✅ Solo aquí se toca Firebase
    }
}
```

### 4. ¿Qué es Jetpack Compose?

**Definición**: Una forma moderna de crear interfaces en Android usando código Kotlin (sin XML).

**Diferencias con el enfoque tradicional**:

| XML (Antiguo) | Compose (Moderno) |
|---------------|-------------------|
| `<TextView>` en XML | `Text()` en Kotlin |
| `findViewById()` | No necesario |
| Dos lenguajes (XML + Kotlin) | Solo Kotlin |
| Imperativo | Declarativo |

**Imperativo vs Declarativo**:

```kotlin
// Imperativo (antiguo): Dices CÓMO hacerlo paso a paso
val textView = findViewById<TextView>(R.id.text)
textView.text = "Hola"
textView.textSize = 16f
textView.setTextColor(Color.BLUE)

// Declarativo (Compose): Describes QUÉ quieres
Text(
    text = "Hola",
    fontSize = 16.sp,
    color = Color.Blue
)
```

---

## 🔍 Depuración y Solución de Problemas

### Problema 1: "google-services.json not found"

**Causa**: El archivo no está en la ubicación correcta.

**Solución**:
1. Verifica que esté en `app/google-services.json`
2. Sincroniza Gradle: **File** → **Sync Project with Gradle Files**

### Problema 2: "FirebaseApp is not initialized"

**Causa**: No registraste la clase `App` en el Manifest.

**Solución**:
```xml
<application android:name=".App" ...>
```

### Problema 3: Las notas no se actualizan en tiempo real

**Causa**: El listener no se activó correctamente.

**Verificación**:
```kotlin
// Asegúrate de que esto esté en el init del ViewModel
init {
    listener = repo.addNotesListener { list ->
        _notes.value = list
    }
}
```

### Problema 4: "Permission denied" en Firestore

**Causa**: Las reglas de seguridad están muy restrictivas.

**Solución temporal** (solo desarrollo):
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

### Problema 5: La app se congela al guardar

**Causa**: Olvidaste usar `suspend` o `viewModelScope.launch`.

**Solución**:
```kotlin
// ❌ Mal
fun addNote(...) {
    repo.addNote(...)  // Error: suspending function
}

// ✅ Bien
fun addNote(...) {
    viewModelScope.launch {
        repo.addNote(...)
    }
}
```

---

## 🚀 Mejoras Futuras (Ejercicios para Alumnos)

### Ejercicio 1: Agregar campo de fecha
- Agrega un campo `timestamp` a la clase `Note`
- Muestra la fecha de creación en cada nota
- Ordena las notas por fecha

### Ejercicio 2: Búsqueda de notas
- Agrega un campo de búsqueda
- Filtra las notas por título en tiempo real

### Ejercicio 3: Categorías
- Agrega un campo `category` (ej: "Trabajo", "Personal")
- Permite filtrar por categoría

### Ejercicio 4: Autenticación
- Implementa Firebase Authentication
- Cada usuario solo ve sus propias notas

### Ejercicio 5: Modo offline
- Habilita persistencia de Firestore
- La app funciona sin internet

**Pista para modo offline**:
```kotlin
val settings = FirebaseFirestoreSettings.Builder()
    .setPersistenceEnabled(true)
    .build()
db.firestoreSettings = settings
```

### Ejercicio 6: Imágenes en notas
- Usa Firebase Storage
- Permite adjuntar imágenes a las notas

### Ejercicio 7: Compartir notas
- Agrega un botón "Compartir"
- Usa `Intent.ACTION_SEND` para compartir texto

---

## 📖 Recursos Adicionales

### Documentación Oficial

- [Firebase Firestore](https://firebase.google.com/docs/firestore)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [MVVM Architecture](https://developer.android.com/topic/architecture)

### Videos Recomendados

- [Firebase Firestore Tutorial](https://www.youtube.com/watch?v=v_hR4K4auoQ)
- [Jetpack Compose Crash Course](https://www.youtube.com/watch?v=6_wK_Ud8--0)
- [Kotlin Coroutines Tutorial](https://www.youtube.com/watch?v=ShNhJ3wMpvQ)

### Cursos Gratuitos

- [Google Codelabs - Compose](https://developer.android.com/courses/jetpack-compose/course)
- [Firebase Codelab](https://firebase.google.com/codelabs)

---

## ❓ Preguntas Frecuentes

### ¿Cuánto cuesta Firebase?

Firebase tiene un plan gratuito (Spark Plan) que incluye:
- 50,000 lecturas/día
- 20,000 escrituras/día
- 20,000 eliminaciones/día
- 1 GB de almacenamiento

Para la mayoría de proyectos universitarios, el plan gratuito es suficiente.

### ¿Puedo usar otra base de datos?

Sí, gracias a MVVM. Solo modifica el `NoteRepository`:
- MongoDB Atlas
- Room (SQLite local)
- REST API con Retrofit
- Supabase

### ¿Es seguro el modo de prueba de Firestore?

❌ **NO** para producción. Solo para desarrollo.

En producción, implementa:
- Autenticación de usuarios
- Reglas de seguridad basadas en usuario
- Validación de datos

### ¿Qué es mejor: LiveData o StateFlow?

**StateFlow** es más moderno y flexible:
- Funciona con coroutines
- Compatible con Compose
- Menos código boilerplate

**LiveData** aún es válido:
- Integración automática con ciclo de vida
- Más simple para casos básicos

---

## 🎓 Conclusión

Has aprendido a:

✅ Configurar Firebase en un proyecto Android  
✅ Implementar arquitectura MVVM  
✅ Usar Jetpack Compose para UI moderna  
✅ Manejar operaciones asíncronas con Coroutines  
✅ Sincronizar datos en tiempo real con Firestore  
✅ Seguir buenas prácticas de desarrollo Android  

### Próximos pasos recomendados:

1. **Completa los ejercicios** propuestos
2. **Agrega autenticación** para usuarios
3. **Implementa pruebas unitarias** para el Repository
4. **Optimiza el rendimiento** con índices en Firestore
5. **Publica la app** en Google Play Store

---

## 👨‍💻 Autor

**Profesor**: Tacho  
**Institución**: Universidad Tecnológica del Norte de Guanajuato (UTNG)  
**Materia**: Desarrollo de Aplicaciones Móviles  

---

## 📄 Licencia

Este proyecto es material educativo de libre uso para fines académicos.

---

## 🙏 Agradecimientos

- Firebase team por la excelente documentación
- Android Developers por Jetpack Compose
- Comunidad de Kotlin por las mejores prácticas
- Alumnos de UTNG por su retroalimentación

---

**¡Feliz codificación! 🚀📱**
