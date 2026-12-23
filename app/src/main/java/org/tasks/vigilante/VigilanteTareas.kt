package org.tasks.vigilante

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Base64
import androidx.core.app.NotificationCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.tasks.R
import org.tasks.data.dao.CaldavDao
import org.tasks.data.entity.CaldavAccount
import org.tasks.jobs.WorkManager
import org.tasks.security.KeyStoreEncryption
import org.tasks.sync.SyncSource
import timber.log.Timber
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Vigilante de Tareas: pregunta al servidor CalDAV cada minuto si hay cambios desde el
 * ultimo token conocido y, cuando los hay, dispara la sincronizacion normal.
 *
 * Asi lo que Instinct escribe en el servidor baja al telefono en menos de un minuto, en vez
 * de esperar a la sincronizacion periodica de fondo.
 */
@AndroidEntryPoint
class VigilanteTareas : Service() {

    @Inject lateinit var caldavDao: CaldavDao
    @Inject lateinit var encryption: KeyStoreEncryption
    @Inject lateinit var workManager: WorkManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var bucle: Job? = null
    private var ultimoAviso: String = ""

    override fun onCreate() {
        super.onCreate()
        crearCanal()
        startForeground(ID_NOTIFICACION, construirNotificacion("Buscando cambios cada minuto"))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (bucle?.isActive != true) {
            bucle = scope.launch {
                while (isActive) {
                    revisar()
                    delay(INTERVALO)
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        bucle?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private suspend fun revisar() {
        try {
            val cuentas = caldavDao.getAccounts(CaldavAccount.TYPE_CALDAV)
            for (cuenta in cuentas) {
                val raiz = raiz(cuenta.url) ?: continue
                val clave = encryption.decrypt(cuenta.password) ?: continue
                val preferencias = getSharedPreferences(PREFERENCIAS, MODE_PRIVATE)
                val llave = "token_${cuenta.id}"
                val token = preferencias.getLong(llave, 0L)
                val respuesta = preguntar("$raiz/cambios?token=$token", cuenta.username ?: "", clave)
                if (respuesta == null) {
                    Timber.w("Vigilante: el servidor no respondio para la cuenta ${cuenta.id}")
                    continue
                }
                val (hayCambios, tokenNuevo) = respuesta
                if (tokenNuevo != token) {
                    preferencias.edit().putLong(llave, tokenNuevo).apply()
                }
                if (hayCambios) {
                    Timber.i("Vigilante: hay cambios (token $token -> $tokenNuevo), sincronizando")
                    workManager.sync(SyncSource.BACKGROUND)
                    ultimoAviso = "Bajada a las " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    actualizarNotificacion(ultimoAviso)
                }
            }
        } catch (e: Exception) {
            Timber.w(e, "Vigilante: fallo al preguntar por cambios")
        }
    }

    private fun preguntar(url: String, usuario: String, clave: String): Pair<Boolean, Long>? {
        var conexion: HttpURLConnection? = null
        return try {
            conexion = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIEMPO_LIMITE
                readTimeout = TIEMPO_LIMITE
                setRequestProperty(
                    "Authorization",
                    "Basic " + Base64.encodeToString("$usuario:$clave".toByteArray(), Base64.NO_WRAP)
                )
                setRequestProperty("Accept", "application/json")
            }
            if (conexion.responseCode != 200) {
                Timber.w("Vigilante: respuesta ${conexion.responseCode} de $url")
                return null
            }
            val texto = conexion.inputStream.bufferedReader().use { it.readText() }
            val objeto = JSONObject(texto)
            objeto.optBoolean("cambios") to objeto.optLong("token")
        } catch (e: Exception) {
            Timber.w(e, "Vigilante: error de red")
            null
        } finally {
            conexion?.disconnect()
        }
    }

    /** https://host/calendars/usuario/lista/ -> https://host */
    private fun raiz(url: String?): String? {
        val limpia = url?.trim()?.trimEnd('/') ?: return null
        val inicio = limpia.indexOf("://")
        if (inicio < 0) return null
        val barra = limpia.indexOf('/', inicio + 3)
        return if (barra < 0) limpia else limpia.substring(0, barra)
    }

    private fun crearCanal() {
        val gestor = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (gestor.getNotificationChannel(CANAL) == null) {
            gestor.createNotificationChannel(
                NotificationChannel(CANAL, "Tareas al minuto", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Aviso fijo mientras se buscan cambios en el servidor cada minuto"
                    setShowBadge(false)
                }
            )
        }
    }

    private fun construirNotificacion(texto: String): Notification {
        val abrir = Intent().apply {
            setClassName(this@VigilanteTareas, "com.todoroo.astrid.activity.MainActivity")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendiente = PendingIntent.getActivity(
            this,
            0,
            abrir,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(R.drawable.ic_check_white_24dp)
            .setContentTitle("Tareas")
            .setContentText(texto)
            .setContentIntent(pendiente)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun actualizarNotificacion(texto: String) {
        val gestor = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        gestor.notify(ID_NOTIFICACION, construirNotificacion(texto))
    }

    companion object {
        private const val CANAL = "vigilante_tareas"
        private const val ID_NOTIFICACION = 4310
        private const val INTERVALO = 60_000L
        private const val TIEMPO_LIMITE = 15_000
        private const val PREFERENCIAS = "vigilante_tareas"

        fun arrancar(context: Context) {
            try {
                context.startForegroundService(Intent(context, VigilanteTareas::class.java))
            } catch (e: Exception) {
                Timber.w(e, "Vigilante: no se pudo arrancar el servicio")
            }
        }
    }
}
