# Rancho Solar (Android — `com.ranchosolar.game`)

Juego 2D de simulación de granja *idle/tycoon* para Android en **pantalla horizontal (`sensorLandscape`)**, con arte **Pixel Art 16-bit estilo cozy**, UI de madera rústica/pergamino, clima dinámico, aspersores 3×3, incubadora de mascotas, **Misiones Diarias**, **10 cultivos** y **expansiones dinámicas de terreno hasta 8×6**.

## Sistemas Implementados

1. **Misiones Diarias (Fuente principal de Soles + Reinicio Anti-Trampas 24h):**
   - Botón `MISIONES` en el HUD superior con badge numérico cuando hay recompensas listas.
   - 3 misiones aleatorias diarias (1 Fácil = `5 Soles`, 1 Media = `10 Soles`, 1 Difícil = `15 Soles`) + **Cofre Bonus** (`+15 Soles` + Coins escaladas al nivel) al completar las 3.
   - Temporizador diario de 24 horas conectado a `SafeTimeManager` (`SystemClock.elapsedRealtime()`).
2. **Catálogo Ampliado de 10 Cultivos en Tienda Rotativa (5 min):**
   - **Comunes:** Zanahoria (`20s`), Lechuga (`45s`), Fresa (`60s`, multicosecha).
   - **Raras (~50%):** Tomate (`2 min`, multicosecha), Maíz Dorado (`3 min`, peso base alto).
   - **Épicas (~20%):** Calabaza (`5 min`, `+22%` chance Gigante), Arándano (`4 min`, 3 frutos/ciclo), Mango Solar (`6 min`, multicosecha).
   - **Míticas (~5%, stock 1–2):** Fruta del Dragón (`10 min`, multicosecha), Loto Estelar (`15 min`, valor base altísimo).
3. **Expansiones Dinámicas de Terreno (Menú Mejoras):**
   - `6×4 (24)` → `7×4 (28, Nv.3)` → `7×5 (35, Nv.6)` → `8×5 (40, Nv.10)` → `8×6 (48, Nv.15)` con autoajuste automático de casillas en pantalla horizontal (`BoxWithConstraints`).
4. **Clima Dinámico, Aspersores 3×3, Incubadora de Huevos, 6 Mascotas y `SafeTimeManager`:**
   - 7 eventos climáticos sin repetición, tope de 3 mutaciones con suma controlada, aspersores sin acumulación, 3 tipos de huevos (reembolso 40% por repetida), 6 mascotas con pasiva + activa y reloj anti-trampas.
5. **Evento Feria Navideña (3 Pestañas: Minijuegos, Tienda Navideña y Mascota Festiva):**
   - Botón `FERIA` en el HUD superior con paleta festiva (rojo cálido, verde pino, dorado y copos de nieve en `Canvas`).
   - **Boletos Navideños:** `3` gratis cada 24h (controlados con `SafeTimeManager`) + compra extra con Coins (`250 Coins`).
   - **Pestaña Minijuegos (30s cada uno):** *Atrapa los Regalos* (Meta `20 pts` → **Flor de Nochebuena**), *Duendes Traviesos* (3×3, Meta `18 pts` → **Muérdago Dorado**) y *Pesca en el Hielo* (`3 aciertos seguidos` → **Pino de Cristal**, `x2` en *Nevada/Lluvia de Estrellas*), con premio de consolación en Coins.
   - **Pestaña Tienda Navideña (Coins):** **Brote de Jengibre** (Común, 30s), **Bastón de Caramelo** (Común, multicosecha, 1.5 min), **Manzana Acaramelada** (Rara, multicosecha, 3 min) y **Baya de Escarcha** (Épica, multicosecha, 5 min, `+25%` prob. *Helado/Congelado*).
   - **Pestaña Mascota Festiva:** **Huevo Navideño** (`55 Soles`, `6 min` en incubadora: `60%` Raro aleatorio, `40%` **Reno Festivo Épico**).
     - **Reno Festivo:** Pasiva `+15%` vel. a cultivos navideños y `+10%` *Helado/Congelado*; cada `90s` deja 1 **Regalo Sorpresa** tocable (`45s` de vida): `96%` Coins escaladas al nivel, `4%` `+1 Sol` con tope estricto de **5 Soles/día** reiniciado cada 24h por `SafeTimeManager`.
6. **Fase 4 — Pulido Visual Pixel Art (`res/drawable-nodpi/`) y Motor de Audio (`res/raw/`):**
   - **46 sprites Pixel Art reales** renderizados con `FilterQuality.None` mediante `PixelSpriteLoader` (terreno seco/húmedo/nevado, etapas `0–35%` semilla / `36–99%` brote / `100%` maduro, tintes de mutación + escala `x1.35` Gigante, 7 mascotas con inversión horizontal direccional y tinte cristalino para `pet_zorro`, 4 huevos, objetos e íconos HUD/Clima) con fallback anti-crashes automático.
   - **`AudioManager` centralizado:** `SoundPool` (6 streams para 8 SFX) + `MediaPlayer` en bucle (`bgm_rancho` y `bgm_navidad` al abrir la Feria Navideña), pausa/reanudación automática en `onPause`/`onResume` y controles **Música (ON/OFF)** y **SFX (ON/OFF)** persistidos en `SharedPreferences`.

## Compilación en Android Studio
Abre la carpeta del proyecto en Android Studio (JDK 17+) y ejecuta `./gradlew testDebugUnitTest` o `./gradlew assembleDebug` para compilar el APK de **Rancho Solar** (`com.ranchosolar.game`).
