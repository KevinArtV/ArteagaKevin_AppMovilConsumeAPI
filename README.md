# 📖 Documentación — ApplicationUTN2026001

## Aplicación Móvil Android de Gestión de Transporte

Aplicación Android nativa desarrollada en **Java** que permite gestionar **conductores** y sus **viajes programados** mediante operaciones CRUD completas, consumiendo una API REST alojada en **Supabase**.

---

## 📐 Arquitectura General

La aplicación sigue un patrón de arquitectura de **3 capas** simplificado:

```
┌────────────────────────────────────────────────────┐
│                   VISTA (UI)                       │
│  MainActivity · ConductoresListActivity · Viajes   │
│         Layouts XML + Adapters personalizados      │
├────────────────────────────────────────────────────┤
│               CLIENTE HTTP (Lógica)                │
│    ApiClient.java — Clase estática centralizada    │
│        OkHttp3 + Gson (JSON ↔ Objetos Java)        │
├────────────────────────────────────────────────────┤
│            BASE DE DATOS (Supabase)                │
│  API REST PostgREST — Tablas: conductores,         │
│  viajes_programados, rutas, autobuses              │
└────────────────────────────────────────────────────┘
```

---

## 🗂 Estructura de Archivos

```
app/src/main/
├── AndroidManifest.xml              ← Permisos y Activities registradas
├── java/.../applicationutn2026_001/
│   ├── ApiClient.java               ← Cliente HTTP centralizado (CRUD completo)
│   ├── MainActivity.java            ← Pantalla principal: CRUD de Conductores
│   ├── ConductoresListActivity.java ← Lista de conductores (Master)
│   ├── ViajesActivity.java          ← Gestión de viajes por conductor (Detail)
│   ├── Conductor.java               ← Modelo de datos: Conductor
│   ├── ViajeProgramado.java         ← Modelo de datos: Viaje Programado
│   ├── Ruta.java                    ← Modelo de datos: Ruta
│   ├── Autobus.java                 ← Modelo de datos: Autobús
│   └── User.java                    ← Modelo auxiliar (sin uso activo)
└── res/layout/
    ├── activity_main.xml            ← Formulario CRUD de Conductores
    ├── activity_conductores_list.xml ← ListView de conductores
    ├── activity_viajes.xml          ← Formulario CRUD + ListView de viajes
    ├── item_conductor.xml           ← Diseño de cada fila de conductor
    └── item_viaje.xml               ← Diseño de cada fila de viaje
```

---

## 🔑 Componentes Principales

### 1. `ApiClient.java` — Cliente HTTP Centralizado

Es la clase más importante de la aplicación. Centraliza **todas** las llamadas HTTP hacia la API REST de Supabase. Utiliza dos librerías clave:

| Librería | Propósito |
|---|---|
| **OkHttp3** | Ejecutar las peticiones HTTP (GET, POST, PATCH, DELETE) |
| **Gson** | Serializar objetos Java a JSON y deserializar las respuestas JSON a objetos Java |

**Configuración de conexión:**
- `BASE_URL`: Apunta al endpoint REST de Supabase (`/rest/v1/`)
- `API_KEY`: Clave de autenticación enviada en los headers `apikey` y `Authorization: Bearer`

**Operaciones disponibles:**

| Entidad | Método | Operación HTTP | Descripción |
|---|---|---|---|
| Conductores | `getConductores()` | `GET` | Obtener todos los conductores |
| Conductores | `getConductorById(id)` | `GET` con filtro `eq.` | Obtener un conductor por su ID |
| Conductores | `createConductor(conductor)` | `POST` | Crear un nuevo conductor |
| Conductores | `updateConductor(id, conductor)` | `PATCH` | Actualizar un conductor existente |
| Conductores | `deleteConductor(id)` | `DELETE` | Eliminar un conductor |
| Viajes | `getViajesByConductor(idConductor)` | `GET` con filtro `eq.` | Obtener viajes de un conductor |
| Viajes | `createViaje(viaje)` | `POST` | Crear un nuevo viaje |
| Viajes | `updateViaje(id, viaje)` | `PATCH` | Actualizar un viaje existente |
| Viajes | `deleteViaje(id)` | `DELETE` | Eliminar un viaje |
| Rutas | `getRutas()` | `GET` | Obtener todas las rutas (para Spinners) |
| Autobuses | `getAutobuses()` | `GET` | Obtener todos los autobuses (para Spinners) |

**Detalle técnico importante:**  
Las operaciones POST y PATCH incluyen el header `Prefer: return=representation`, que indica a Supabase que devuelva el registro creado/actualizado en la respuesta, en lugar de una respuesta vacía.

#### Configuración base del cliente

```java
public class ApiClient {
    private static final String BASE_URL = "https://wmdhptmfyqkgpwvizlmx.supabase.co/rest/v1/";
    private static final String API_KEY = "###############################";
    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new Gson();
    private static final MediaType JSON = MediaType.parse("application/json");
}
```

Se declaran como `static final` porque son compartidos por todas las operaciones — no se necesita instanciar la clase.

#### GET — Obtener todos los registros

```java
public static List<Conductor> getConductores() throws Exception {
    Request request = new Request.Builder()
            .url(BASE_URL + "conductores?select=*")
            .addHeader("apikey", API_KEY)
            .addHeader("Authorization", "Bearer " + API_KEY)
            .build();
    ResponseBody body = client.newCall(request).execute().body();
    String json = body != null ? body.string() : "[]";
    return gson.fromJson(json, new TypeToken<List<Conductor>>() {}.getType());
}
```

- Se construye la URL con `?select=*` (sintaxis de PostgREST para seleccionar todas las columnas).
- Los headers `apikey` y `Authorization` autentican la petición contra Supabase.
- `Gson` deserializa el JSON de respuesta directamente a una `List<Conductor>` usando `TypeToken`.

#### GET con filtro — Obtener por ID

```java
public static Conductor getConductorById(int id) throws Exception {
    Request request = new Request.Builder()
            .url(BASE_URL + "conductores?id_conductor=eq." + id + "&select=*")
            .addHeader("apikey", API_KEY)
            .addHeader("Authorization", "Bearer " + API_KEY)
            .build();
    ResponseBody body = client.newCall(request).execute().body();
    String json = body != null ? body.string() : "[]";
    List<Conductor> list = gson.fromJson(json, new TypeToken<List<Conductor>>() {}.getType());
    return (list != null && !list.isEmpty()) ? list.get(0) : null;
}
```

- El filtro `?id_conductor=eq.{id}` es la sintaxis PostgREST equivalente a `WHERE id_conductor = id` en SQL.
- Supabase siempre devuelve un **array JSON**, incluso con un solo resultado; por eso se toma `list.get(0)`.

#### POST — Crear un registro

```java
public static Conductor createConductor(Conductor conductor) throws Exception {
    Request request = new Request.Builder()
            .url(BASE_URL + "conductores")
            .addHeader("apikey", API_KEY)
            .addHeader("Authorization", "Bearer " + API_KEY)
            .addHeader("Prefer", "return=representation")
            .addHeader("Content-Type", "application/json")
            .post(RequestBody.create(gson.toJson(conductor), JSON))
            .build();
    ResponseBody body = client.newCall(request).execute().body();
    String json = body != null ? body.string() : "[]";
    List<Conductor> list = gson.fromJson(json, new TypeToken<List<Conductor>>() {}.getType());
    return (list != null && !list.isEmpty()) ? list.get(0) : null;
}
```

- `gson.toJson(conductor)` convierte el objeto Java a una cadena JSON para enviarla en el body.
- `Prefer: return=representation` hace que Supabase devuelva el registro recién insertado (con su ID generado).

#### PATCH — Actualizar un registro

```java
public static Conductor updateConductor(int id, Conductor conductor) throws Exception {
    Request request = new Request.Builder()
            .url(BASE_URL + "conductores?id_conductor=eq." + id)
            .addHeader("apikey", API_KEY)
            .addHeader("Authorization", "Bearer " + API_KEY)
            .addHeader("Prefer", "return=representation")
            .addHeader("Content-Type", "application/json")
            .patch(RequestBody.create(gson.toJson(conductor), JSON))
            .build();
    ResponseBody body = client.newCall(request).execute().body();
    String json = body != null ? body.string() : "[]";
    List<Conductor> list = gson.fromJson(json, new TypeToken<List<Conductor>>() {}.getType());
    return (list != null && !list.isEmpty()) ? list.get(0) : null;
}
```

- Se usa `.patch()` en lugar de `.post()` — esto actualiza **solo los campos enviados** sin afectar los demás.
- El filtro en la URL (`eq.{id}`) indica cuál registro actualizar.

#### DELETE — Eliminar un registro

```java
public static void deleteConductor(int id) throws Exception {
    Request request = new Request.Builder()
            .url(BASE_URL + "conductores?id_conductor=eq." + id)
            .addHeader("apikey", API_KEY)
            .addHeader("Authorization", "Bearer " + API_KEY)
            .delete()
            .build();
    client.newCall(request).execute();
}
```

- La operación más simple: solo requiere la URL con el filtro y el método `.delete()`.
- No se procesa la respuesta porque no se necesita devolver datos.

---

### 2. `MainActivity.java` — Pantalla Principal (CRUD de Conductores)

Es la **Activity de lanzamiento** (`LAUNCHER`). Presenta un formulario con 5 campos de texto (`EditText`) para gestionar conductores:

| Campo | Variable | Descripción |
|---|---|---|
| ID | `txtId` | Identificador del conductor (para Leer/Actualizar/Eliminar) |
| Nombre | `txtNombre` | Nombre completo del conductor |
| Licencia | `txtLicencia` | Número de licencia de conducir |
| Teléfono | `txtTelefono` | Teléfono de contacto |
| Contrato | `txtContrato` | Fecha de contratación |

**Botones y funcionalidad:**

| Botón | Acción |
|---|---|
| **Crear** | Toma los datos del formulario (excepto ID, que es autoincremental) y los envía con `POST` |
| **Leer** | Busca un conductor por el ID ingresado con `GET` y llena el formulario |
| **Actualizar** | Envía los datos editados con `PATCH` usando el ID como filtro |
| **Eliminar** | Elimina el conductor del ID ingresado con `DELETE` |
| **Listar Conductores** | Navega a `ConductoresListActivity` con un `Intent` |

**Manejo de hilos:**  
Todas las operaciones de red se ejecutan en un `new Thread()` separado para no bloquear el hilo principal de la UI. Los resultados se actualizan en la interfaz usando `runOnUiThread()`.

---

### 3. `ConductoresListActivity.java` — Lista de Conductores (Master)

Muestra una **ListView** con todos los conductores registrados en la base de datos. Actúa como la vista **"Master"** del patrón Master-Detail.

**Características principales:**
- Al entrar (en `onResume`), llama a `ApiClient.getConductores()` para cargar la lista completa.
- Usa un **`BaseAdapter` personalizado** (`ConductorAdapter`) que infla el layout `item_conductor.xml` para cada fila, mostrando: nombre, licencia y teléfono.
- Al hacer **clic en un conductor**, navega a `ViajesActivity` pasando el `id_conductor` y `nombre_completo` a través del `Intent`.

---

### 4. `ViajesActivity.java` — Gestión de Viajes (Detail)

Es la vista **"Detail"** del patrón Master-Detail. Muestra y gestiona los viajes programados de un conductor específico.

**Datos recibidos por `Intent`:**
- `id_conductor` — Para filtrar los viajes del conductor seleccionado
- `nombre_completo` — Para mostrar el nombre en la cabecera

**Componentes de la interfaz:**

| Componente | Tipo | Propósito |
|---|---|---|
| Nombre del conductor | `TextView` | Identificar de quién son los viajes |
| ID Viaje | `EditText` | Mostrar el ID del viaje seleccionado (solo lectura funcional) |
| Fecha | `EditText` | Fecha del viaje |
| Hora Salida / Llegada | `EditText` | Horarios del viaje |
| Ruta | `Spinner` | Selección de ruta (cargada dinámicamente desde Supabase) |
| Autobús | `Spinner` | Selección de autobús (cargado dinámicamente desde Supabase) |
| Estado | `Spinner` | Estado del viaje: Programado, En curso, Completado, Cancelado |
| Lista de viajes | `ListView` | Muestra los viajes del conductor con un adapter personalizado |

**Flujo de trabajo:**
1. Al abrir la pantalla, se cargan los **Spinners** (rutas y autobuses) y la **lista de viajes** del conductor en paralelo.
2. Al tocar un viaje de la lista, sus datos se cargan en el formulario superior (incluyendo la selección correcta de los Spinners).
3. Los botones **Crear**, **Actualizar**, **Eliminar** y **Limpiar** permiten gestionar los viajes con CRUD completo.

---

## 📦 Modelos de Datos

Cada modelo utiliza la anotación `@SerializedName` de Gson para mapear los nombres de las columnas en la base de datos (snake_case) a los campos Java (camelCase).

### `Conductor`
```java
id_conductor     → int    idConductor        // PK, autoincremental
nombre_completo  → String nombreCompleto
licencia_conducir→ String licenciaConducir
telefono         → String telefono
fecha_contratacion→ String fechaContratacion
```

### `ViajeProgramado`
```java
id_viaje     → int    idViaje         // PK, autoincremental
id_ruta      → int    idRuta          // FK → rutas
id_autobus   → int    idAutobus       // FK → autobuses
id_conductor → int    idConductor     // FK → conductores
fecha        → String fecha
hora_salida  → String horaSalida
hora_llegada → String horaLlegada
estado_viaje → String estadoViaje     // Programado|En curso|Completado|Cancelado
```

### `Ruta`
```java
id_ruta      → int    idRuta
nombre_ruta  → String nombreRuta
origen       → String origen
destino      → String destino
// toString() → "nombreRuta (origen → destino)"
```

### `Autobus`
```java
id_autobus   → int    idAutobus
placa        → String placa
capacidad    → int    capacidad
modelo_anio  → int    modeloAnio
estado       → String estado
// toString() → "placa (Cap: capacidad)"
```

> **Nota:** Los métodos `toString()` en `Ruta` y `Autobus` son utilizados por los `Spinner` de Android para mostrar texto descriptivo al usuario.

---

## 🔄 Flujo de Navegación

```mermaid
flowchart TD
    A["🏠 MainActivity\n(Formulario CRUD Conductores)"] -->|"Botón: Listar Conductores"| B["📋 ConductoresListActivity\n(ListView de Conductores)"]
    B -->|"Click en un conductor"| C["🚌 ViajesActivity\n(CRUD Viajes del conductor)"]
    C -->|"Botón Back"| B
    B -->|"Botón Back"| A
```

**Detalle del flujo:**
1. **MainActivity** → El usuario puede crear, leer, actualizar o eliminar conductores individualmente usando el formulario.
2. **ConductoresListActivity** → El usuario ve todos los conductores y selecciona uno para ver/gestionar sus viajes.
3. **ViajesActivity** → El usuario gestiona los viajes programados del conductor seleccionado (crear, editar, eliminar viajes).

---

## 🌐 Comunicación con la API (Supabase)

La aplicación se comunica con una base de datos **PostgreSQL** alojada en **Supabase**, usando su API REST automática (**PostgREST**).

### Headers requeridos en cada petición

```
apikey: <API_KEY>
Authorization: Bearer <API_KEY>
Content-Type: application/json         ← (solo en POST/PATCH)
Prefer: return=representation          ← (solo en POST/PATCH, para recibir el objeto creado/actualizado)
```

### Formato de URLs (estilo PostgREST)

| Operación | URL |
|---|---|
| Obtener todos | `BASE_URL + "tabla?select=*"` |
| Filtrar por ID | `BASE_URL + "tabla?columna=eq.{valor}"` |
| Ordenar | `BASE_URL + "tabla?select=*&order=columna.asc"` |
| Crear (POST) | `BASE_URL + "tabla"` |
| Actualizar (PATCH) | `BASE_URL + "tabla?columna=eq.{valor}"` |
| Eliminar (DELETE) | `BASE_URL + "tabla?columna=eq.{valor}"` |

---

## 📱 AndroidManifest.xml — Configuración

```xml
<!-- Permiso de Internet (obligatorio para llamadas HTTP) -->
<uses-permission android:name="android.permission.INTERNET" />

<!-- Activities registradas -->
<activity android:name=".MainActivity"            android:exported="true">  <!-- LAUNCHER -->
<activity android:name=".ConductoresListActivity"  android:exported="false" />
<activity android:name=".ViajesActivity"           android:exported="false" />
```

---

## 📚 Dependencias (Librerías Externas)

Definidas en `app/build.gradle.kts`:

| Librería | Versión | Uso |
|---|---|---|
| `com.squareup.okhttp3:okhttp` | 4.12.0 | Cliente HTTP para realizar las peticiones REST |
| `com.google.code.gson:gson` | 2.10.1 | Serialización/deserialización de JSON a objetos Java |
| `androidx.appcompat` | (catálogo) | Compatibilidad de componentes de Android |
| `com.google.android.material` | (catálogo) | Componentes Material Design |
| `androidx.constraintlayout` | (catálogo) | Layouts con restricciones para la UI |

---

## ⚙️ Configuración de Compilación

| Parámetro | Valor |
|---|---|
| `minSdk` | 26 (Android 8.0 Oreo) |
| `targetSdk` | 36 |
| `compileSdk` | 36 |
| `Java Version` | 11 |
| `applicationId` | `com.example.applicationutn2026_001` |

---

## 🧵 Patrón de Concurrencia

La aplicación maneja las operaciones de red de la siguiente manera para evitar bloquear la interfaz de usuario:

```
Hilo principal (UI)          Hilo secundario (Red)
──────────────────          ──────────────────────
 Usuario presiona botón ──→  new Thread(() -> {
                                ApiClient.operación()
                             })
                          ←── runOnUiThread(() -> {
 Se actualiza la UI              Toast / actualizar campos
                             })
```

1. El usuario interactúa con un botón en la UI.
2. Se crea un **hilo secundario** (`new Thread`) para ejecutar la petición HTTP.
3. Al recibir la respuesta, se usa `runOnUiThread()` para actualizar la interfaz (mostrar Toast, llenar campos, refrescar listas).

> Esto cumple con la política de Android de **no ejecutar operaciones de red en el hilo principal**, evitando `NetworkOnMainThreadException`.

---

## 📊 Modelo de Base de Datos (Supabase)

```mermaid
erDiagram
    CONDUCTORES {
        int id_conductor PK
        string nombre_completo
        string licencia_conducir
        string telefono
        string fecha_contratacion
    }
    RUTAS {
        int id_ruta PK
        string nombre_ruta
        string origen
        string destino
    }
    AUTOBUSES {
        int id_autobus PK
        string placa
        int capacidad
        int modelo_anio
        string estado
    }
    VIAJES_PROGRAMADOS {
        int id_viaje PK
        int id_ruta FK
        int id_autobus FK
        int id_conductor FK
        string fecha
        string hora_salida
        string hora_llegada
        string estado_viaje
    }
    CONDUCTORES ||--o{ VIAJES_PROGRAMADOS : "tiene"
    RUTAS ||--o{ VIAJES_PROGRAMADOS : "asignada a"
    AUTOBUSES ||--o{ VIAJES_PROGRAMADOS : "usado en"
```

---

## ✅ Resumen de Funcionalidades

| Funcionalidad | Estado |
|---|---|
| CRUD completo de Conductores | ✅ |
| CRUD completo de Viajes Programados | ✅ |
| Relación Master-Detail (Conductor → Viajes) | ✅ |
| Spinners dinámicos (Rutas y Autobuses) | ✅ |
| Consumo de API REST (Supabase / PostgREST) | ✅ |
| Manejo de hilos para operaciones de red | ✅ |
| Validación básica de campos (ID vacío) | ✅ |
| Navegación entre Activities con Intent | ✅ |
