package mx.edu.utng.arg.firebaseexample

// Application es la clase base de una app Android.
// Existe solo una instancia durante TODO el ciclo de la app.
import android.app.Application

// FirebaseApp — Clase que permite inicializar Firebase en la aplicación.
import com.google.firebase.FirebaseApp

/**
 * 🔥 Clase App
 *
 * Android permite definir una clase que representa a la aplicación completa.
 * Esta clase se ejecuta ANTES de cualquier pantalla.
 *
 * Aquí aprovechas para inicializar Firebase, bases de datos, logs, etc.
 *
 * 👉 Imagina que tu app es un coche 🚗.
 * Esta clase es como encender el motor cuando metes la llave,
 * antes de poder mover el volante (Activities).
 */
class App : Application() {

    /**
     * onCreate()
     *
     * Este método se ejecuta 1 sola vez,
     * en cuanto Android levanta la aplicación por primera vez.
     *
     * 🎯 Ideal para:
     * - Inicializar Firebase
     * - Inicializar control de errores (Crashlytics)
     * - Configurar base de datos Room
     * - Configurar inyección de dependencias
     */
    override fun onCreate() {
        super.onCreate()

        /**
         * FirebaseApp.initializeApp(this)
         *
         * 🔥 Le dice a Firebase:
         * “Oye, esta es mi app, carga tu configuración”
         *
         * Usa los datos de google-services.json
         * (que viene de Firebase Console)
         *
         * 👍 Si el archivo está bien, no es obligatorio,
         * pero se recomienda para evitar problemas.
         */
        FirebaseApp.initializeApp(this)
    }
}
