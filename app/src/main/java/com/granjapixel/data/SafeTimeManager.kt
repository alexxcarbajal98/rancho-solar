package com.granjapixel.data

import android.content.Context
import android.os.SystemClock

/**
 * Proveedor de reloj inyectable para facilitar pruebas unitarias deterministas en JVM.
 */
interface ClockProvider {
    fun elapsedRealtimeMs(): Long
    fun wallClockTimeMs(): Long
}

/**
 * Implementación Android real usando SystemClock.elapsedRealtime() (monotónico)
 * y System.currentTimeMillis() (reloj de pared solo para fallback tras reinicio/detección de retroceso).
 */
object AndroidClockProvider : ClockProvider {
    override fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()
    override fun wallClockTimeMs(): Long = System.currentTimeMillis()
}

/**
 * Resultado del cálculo seguro de tiempo offline transcurrido.
 */
data class SafeTimeDeltaResult(
    val deltaMs: Long,
    val clockTampered: Boolean,
    val usedRebootFallback: Boolean,
    val warningMessage: String? = null
) {
    val deltaSeconds: Float get() = (deltaMs.coerceAtLeast(0L) / 1000f)
}

/**
 * Gestor de tiempo seguro anti-trampas para progreso offline y temporizadores del juego.
 *
 * Reglas:
 * 1. Guarda [lastElapsedRealtime] y [lastWallClockTime] en SharedPreferences en onPause/onStop.
 * 2. Si el reloj de pared fue atrasado (currentWall < lastWall), ignora el progreso offline (delta = 0)
 *    y emite el aviso discreto al jugador.
 * 3. Si el dispositivo no se reinició (currentElapsed >= lastElapsed), calcula el delta ÚNICAMENTE
 *    con elapsedRealtime (inmune a adelantos manuales de fecha/hora).
 * 4. Si el dispositivo se reinició (currentElapsed < lastElapsed), usa wallClock con tope máximo de 8 horas.
 */
class SafeTimeManager(
    context: Context,
    private val clock: ClockProvider = AndroidClockProvider
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun currentElapsedRealtimeMs(): Long = clock.elapsedRealtimeMs()

    fun currentWallClockTimeMs(): Long = clock.wallClockTimeMs()

    /**
     * Guarda la marca actual de ambos relojes (llamar en onPause, onStop y autoguardados).
     */
    fun saveCheckpoint(
        elapsedRealtimeMs: Long = clock.elapsedRealtimeMs(),
        wallClockTimeMs: Long = clock.wallClockTimeMs()
    ) {
        prefs.edit()
            .putLong(KEY_LAST_ELAPSED_REALTIME, elapsedRealtimeMs)
            .putLong(KEY_LAST_WALL_CLOCK_TIME, wallClockTimeMs)
            .apply()
    }

    /**
     * Calcula el tiempo offline seguro desde el último checkpoint guardado y actualiza el checkpoint actual.
     */
    fun consumeOfflineDelta(): SafeTimeDeltaResult {
        val lastElapsed = prefs.getLong(KEY_LAST_ELAPSED_REALTIME, -1L)
        val lastWall = prefs.getLong(KEY_LAST_WALL_CLOCK_TIME, -1L)

        val nowElapsed = clock.elapsedRealtimeMs()
        val nowWall = clock.wallClockTimeMs()

        val result = computeSafeDelta(
            lastElapsedRealtimeMs = lastElapsed,
            lastWallClockTimeMs = lastWall,
            currentElapsedRealtimeMs = nowElapsed,
            currentWallClockTimeMs = nowWall
        )

        saveCheckpoint(elapsedRealtimeMs = nowElapsed, wallClockTimeMs = nowWall)
        return result
    }

    companion object {
        private const val PREFS_NAME = "granja_pixel_safe_time_v1"
        private const val KEY_LAST_ELAPSED_REALTIME = "last_elapsed_realtime"
        private const val KEY_LAST_WALL_CLOCK_TIME = "last_wall_clock_time"

        const val REBOOT_MAX_OFFLINE_MS: Long = 8L * 60L * 60L * 1000L // 8 horas exactas
        const val CLOCK_TAMPER_WARNING: String =
            "Se detectó un cambio en la hora del dispositivo. El progreso offline se reanudará automáticamente."

        /**
         * Lógica pura y determinista del cálculo anti-trampas, reutilizable desde pruebas unitarias.
         */
        fun computeSafeDelta(
            lastElapsedRealtimeMs: Long,
            lastWallClockTimeMs: Long,
            currentElapsedRealtimeMs: Long,
            currentWallClockTimeMs: Long
        ): SafeTimeDeltaResult {
            // Primera ejecución o sin checkpoint previo
            if (lastElapsedRealtimeMs < 0L || lastWallClockTimeMs < 0L) {
                return SafeTimeDeltaResult(
                    deltaMs = 0L,
                    clockTampered = false,
                    usedRebootFallback = false
                )
            }

            // 1. Detección de retroceso manual del reloj del dispositivo
            if (currentWallClockTimeMs < lastWallClockTimeMs) {
                return SafeTimeDeltaResult(
                    deltaMs = 0L,
                    clockTampered = true,
                    usedRebootFallback = false,
                    warningMessage = CLOCK_TAMPER_WARNING
                )
            }

            // 2. Dispositivo NO reiniciado: usar ÚNICAMENTE elapsedRealtime() (inmune a adelantos manuales)
            if (currentElapsedRealtimeMs >= lastElapsedRealtimeMs) {
                val monotonicDelta = (currentElapsedRealtimeMs - lastElapsedRealtimeMs)
                    .coerceAtLeast(0L)
                return SafeTimeDeltaResult(
                    deltaMs = monotonicDelta,
                    clockTampered = false,
                    usedRebootFallback = false
                )
            }

            // 3. Dispositivo reiniciado (currentElapsed < lastElapsed): fallback a wallClock con tope de 8h
            val wallDelta = (currentWallClockTimeMs - lastWallClockTimeMs)
                .coerceIn(0L, REBOOT_MAX_OFFLINE_MS)
            return SafeTimeDeltaResult(
                deltaMs = wallDelta,
                clockTampered = false,
                usedRebootFallback = true
            )
        }
    }
}
