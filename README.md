<p align="center">
  <!-- Sustituye la ruta por la imagen PNG/SVG exportada del logotipo (recurso vectorial original en app/src/main/res/drawable/ic_logo_game_deal_hunter.xml) -->
  <!-- <img src="docs/ic_logo_game_deal_hunter.png" alt="Logo de Game Deal Hunter" width="220" /> -->
  <strong>Logotipo del proyecto:</strong> ![Logo](screenshots/logo.png)
</p>

# Game Deal Hunter

Aplicación Android para explorar ofertas de videojuegos en tiempo real, comparar precios entre tiendas digitales y gestionar una lista de deseos local por usuario.

---

## Descripción general

**Game Deal Hunter** es una aplicación Android nativa escrita en Kotlin con una interfaz oscura inspirada en la paleta de colores de Steam.

Encontrar el mejor descuento para un videojuego suele requerir consultar múltiples tiendas digitales por separado y recordar qué títulos interesan a cada jugador. Esta aplicación resuelve ese problema centralizando las ofertas públicas de la API de **CheapShark**, mostrando cada juego una única vez en el catálogo con su precio más bajo detectado, permitiendo comparar todas las tiendas que lo venden junto con su precio mínimo histórico y ofreciendo una lista de seguimiento local (**"Mis objetivos"**) independiente por perfil de usuario y accesible sin conexión a internet.

---

## Funcionalidades principales

- **Gestión de acceso por perfiles locales (`LoginActivity`)**:
  - Inicio de sesión mediante nombre de usuario consultando la base de datos local Room.
  - Validación de campo vacío con aviso mediante `Snackbar`.
  - Si el usuario no existe, muestra un `AlertDialog` para confirmar la creación del nuevo perfil, lo registra en Room y accede directamente al panel principal.
- **Dashboard del usuario (`DashboardActivity`)**:
  - Saludo personalizado con el nombre del perfil activo.
  - Contador actualizado automáticamente (en `onResume`) con el número exacto de juegos guardados en la lista de deseos de ese usuario.
  - Acceso directo al catálogo de ofertas, a la lista de objetivos y cierre de sesión.
- **Catálogo de ofertas con paginación y títulos únicos (`CatalogoActivity`)**:
  - Descarga paginada de ofertas desde CheapShark (`/deals`) en bloques de 30 resultados que se cargan de forma incremental al hacer scroll hasta el final del listado.
  - Deduplicación por título: cada videojuego se muestra una sola vez en la lista conservando siempre la oferta más barata disponible.
  - Barra de búsqueda superior para filtrar ofertas por título (mediante el botón *Buscar* o la acción de búsqueda del teclado).
  - Tarjetas con carátula (cargada con Coil), título, porcentaje de descuento, precio original tachado y precio rebajado en euros (`€`).
  - Manejo de errores de red: si no hay conexión o falla la API, muestra una pantalla de estado con botón **Reintentar** para evitar cierres forzosos.
- **Lista de deseos local — "Mis objetivos" (`WishlistActivity`)**:
  - Consulta exclusiva a la base de datos local Room filtrada por el usuario activo (funciona sin conexión a internet).
  - Búsqueda y filtrado en tiempo real a medida que el usuario escribe.
  - Estado visual vacío (*"No hay juegos en tu punto de mira"*) cuando la lista no tiene elementos.
  - **Swipe to Delete**: eliminación de juegos deslizando la tarjeta lateralmente (`ItemTouchHelper`), acompañada de un `Snackbar` con opción **Deshacer** para restaurar el juego.
- **Detalle del videojuego por pestañas (`DetalleActivity`)**:
  - Navegación horizontal mediante `TabLayout` y `ViewPager2` dividida en tres secciones:
    1. **General (`GeneralFragment`)**: portada, título y precio mínimo histórico registrado en la API (`/games?id=...`).
    2. **Ofertas (`OfertasFragment`)**: listado de tiendas que venden el juego con sus nombres mapeados desde `/stores`, precio original tachado, precio rebajado y porcentaje de descuento.
    3. **Gestión (`GestionFragment`)**: comprueba en Room si el juego está guardado para el perfil activo y muestra un botón dinámico (*Añadir al punto de mira* / *Eliminar del punto de mira*) que actualiza la base de datos y la interfaz al instante.

---

## Capturas de pantalla

### 1. Acceso y Panel principal

![Login](screenshots/Screenshot_login.png)

![Dashboard](screenshots/Screenshot_dashboard.png)


### 2. Catálogo de ofertas y Lista de objetivos (Wishlist)

![Catalogo](screenshots/Screenshot_catalogo.png)

![WhisList](screenshots/Screenshot_misObjetivos.png)

### 3. Detalle del videojuego (ViewPager2 + TabLayout)

![Detalle General](screenshots/Screenshot_detalle_general.png)

![Detalle Ofertas](screenshots/Screenshot_detalle_ofertas.png)

![Detalle Gestion](screenshots/Screenshot_detalle_gestion.png)



---

## Stack tecnológico y Arquitectura

### Arquitectura
El proyecto sigue el patrón **MVVM (Model - View - ViewModel)**:
- **Vistas (`Activity` y `Fragment`)**: construidas con layouts **XML** y **ViewBinding**, encargadas únicamente de renderizar la interfaz y observar los `LiveData` expuestos por los ViewModels.
- **ViewModels (`viewmodel/`)**: contienen la lógica de presentación y coordinan las operaciones asíncronas mediante **Corrutinas** (`viewModelScope`), consumiendo directamente los DAOs de Room y el cliente Retrofit.
- **Capa de datos (`data/`)**:
  - `data/local/`: base de datos **Room** (`AppDatabase`, `UsuarioDao`, `WishlistDao`) con dos tablas (`tabla_usuarios` y `tabla_wishlist`, esta última con índice único compuesto por `usuario` y `gameId`).
  - `data/remote/`: interfaz `ApiCheapShark` y singleton `ClienteRetrofit` con interceptor OkHttp para añadir la cabecera `User-Agent`.
  - `data/model/`: modelos de red (`Deal`, `GameDetailResponse`, `GameInfo`, `CheapestPriceEver`, `DealItemDetail`, `Store`) y entidades Room (`Usuario`, `JuegoWishlist`).
- **Adaptadores (`adapter/`)**: adaptadores de `RecyclerView` (`CatalogoAdapter`, `WishlistAdapter`, `OfertasAdapter`) y `FragmentStateAdapter` para `ViewPager2` (`DetalleAdapter`).

### Stack y librerías configuradas en Gradle
| Categoría | Tecnología / Librería | Versión |
|---|---|---|
| Lenguaje | Kotlin (JVM Target Java 11) | `2.0.21` |
| Build & Plugins | Android Gradle Plugin (AGP) / KSP | `9.5.3` / `2.3.6` |
| SDK | `minSdk 24` (Android 7.0) · `compileSdk 37` · `targetSdk 37` | — |
| Interfaz de usuario | Android Views (XML) + ViewBinding, Material Components | `1.10.0` |
| Componentes UI | AppCompat, ConstraintLayout, RecyclerView, ViewPager2, Activity KTX, Core KTX | `1.6.1`, `2.1.4`, `1.4.0`, `1.1.0`, `1.13.0`, `1.10.1` |
| Arquitectura y Asincronía | AndroidX Lifecycle (`lifecycle-viewmodel-ktx`, `lifecycle-livedata-ktx`) + Corrutinas | `2.8.5` |
| Red y API | Retrofit + Converter Gson + OkHttp (API pública CheapShark v1.0) | `2.9.0` |
| Persistencia local | Room (`room-runtime`, `room-ktx`, `room-compiler` con KSP) | `2.8.5` |
| Imágenes | Coil | `2.6.0` |
| Testing | JUnit, AndroidX JUnit, Espresso Core | `4.13.2`, `1.1.5`, `3.5.1` |

### Permisos declarados (`AndroidManifest.xml`)
- `android.permission.INTERNET`: necesario para consultar los endpoints de la API de CheapShark y descargar las carátulas de los videojuegos.

---

## Instalación y configuración

### Requisitos previos
- **Android Studio** con soporte para AGP `9.5.3` y Android SDK 37.
- **JDK 11** o superior.
- Emulador Android o dispositivo físico con **Android 7.0 (API 24)** o superior y conexión a internet para consultar el catálogo.

### Pasos para ejecutar el proyecto
1. Clona el repositorio en tu equipo:
   ```bash
   git clone <URL_DEL_REPOSITORIO>
   cd TrackerWishList
   ```
2. Abre la carpeta del proyecto en **Android Studio** (*File > Open*).
3. Espera a que Android Studio genere/actualice automáticamente `local.properties` con la ruta a tu Android SDK (`sdk.dir`) y sincronice las dependencias de Gradle.
4. Selecciona un emulador o dispositivo físico y pulsa **Run (`app`)**, o compila desde la terminal:
   ```bash
   ./gradlew :app:assembleDebug
   ```

### Configuración de API Keys y `local.properties`
Este proyecto **no requiere ninguna API Key ni variables privadas en `local.properties` o `BuildConfig`**, ya que consume la API pública de CheapShark (`https://www.cheapshark.com/api/1.0/`). La única cabecera necesaria (`User-Agent`) ya está configurada en el interceptor de `app/src/main/java/com/ramon/trackerwishlist/data/remote/ClienteRetrofit.kt`.

---

## Licencia

Todos los derechos reservados.
