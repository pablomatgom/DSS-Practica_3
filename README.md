# DSS Shop — Cliente Android (Práctica 3)

**Autor:** Pablo Maté Gómez · Desarrollo de Sistemas de Software Basados en Componentes y Servicios

Aplicación Android (Java) que actúa como cliente de la tienda web de la **Práctica 1**
(Spring Boot). Permite consultar el catálogo, comprar con un carrito privado, ver los
almacenes y la distancia al más cercano, y —solo el personal autorizado— añadir, editar y
borrar productos.

## Funcionalidades

| Pestaña | Qué hace | Quién |
|---|---|---|
| **Catálogo** | Lista de productos con su imagen, precio y stock, con un **buscador por nombre** (sin distinguir mayúsculas ni acentos). Se elige la cantidad y se añade al carrito. | Todos |
| **Carrito** | Carrito privado (se guarda en el móvil). Cambiar cantidades, quitar líneas y **comprar**. La compra pide iniciar sesión y luego una **confirmación** con las unidades y el total. | Compra: usuarios autenticados |
| **Almacenes** | Mapa con los almacenes como **pines rojos** y tu ubicación. Un botón por almacén (centra el mapa en su pin y lo elige como destino) y la distancia en línea recta hasta él. Sin destino elegido se usa el almacén más cercano. El botón **Cómo llegar** abre la aplicación de mapas del móvil, como Google Maps, con las indicaciones hasta ese almacén. | Todos |
| **Gestión** | Inicio de sesión. Añadir y editar productos, incluida la **URL de su imagen** (ADMIN y MANAGER), y borrarlos (solo ADMIN). | Personal autorizado |

Las acciones se ocultan según el rol, pero **la seguridad real está en el servidor**, que
responde `401`/`403` aunque alguien se saltara la interfaz. La app traduce esos códigos a
mensajes claros.

## Requisitos

- Android Studio reciente (el proyecto usa AGP 9, `compileSdk` 37) y JDK 17+ (el JDK que
  incluye Android Studio sirve).
- Emulador o móvil con **Android 8.0 (API 26)** o superior, con conexión a internet (el mapa
  descarga las teselas de OpenStreetMap).
- El backend de la **Práctica 1**, en su versión ampliada **v2.0.1** o posterior, que añade la API REST, los almacenes y la
  imagen del producto (JDK 17 y Maven Wrapper incluido). Está en
  <https://github.com/pablomatgom/DSS-Practica_1/releases/tag/v2.0.1>. Las versiones anteriores, como la v1.0.0, no tienen
  esos endpoints, y con ellas el mapa saldría sin almacenes.

## Instalación y ejecución

### 1. Arrancar el backend (Práctica 1)

Hace falta la versión ampliada de la Práctica 1 (release v2.0.1 o posterior). Con
`git clone https://github.com/pablomatgom/DSS-Practica_1` se obtiene la última, y su carpeta `data/` trae ya un catálogo de
ejemplo de 19 productos con foto.

```bash
cd Practica_1                 # o DSS-Practica_1 si se clonó de GitHub
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Queda escuchando en `http://localhost:8080`.

> **Mensajes de error del servidor (Spring Boot 4).** Para que el servidor incluya el campo
> `message` en sus errores, y la app pueda mostrar textos como «Stock insuficiente…», su
> `application.properties` debe contener `spring.web.error.include-message=always`. La antigua
> `server.error.include-message` ya no tiene efecto. Sin esa línea la app sigue funcionando, pero
> muestra mensajes genéricos.

> **Cambios en la Práctica 1 para esta práctica.** Además de esa propiedad, el backend se amplió con la
> entidad `Warehouse` (`GET /api/warehouses`, con tres almacenes de ejemplo que se cargan la primera vez) y el
> campo opcional `imageUrl` de `Product`, que también está en el formulario web. La base H2 se actualiza sola
> (`ddl-auto=update`), y **hay que reiniciar el servidor** para que cargue estos cambios.

Usuarios de prueba (definidos en memoria en `SecurityConfig`):

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin` | ADMIN (añadir, editar y borrar) |
| `manager` | `manager` | MANAGER (añadir y editar) |
| `user` | `user` | USER (solo comprar) |

### 2. Mapa

El mapa usa **OpenStreetMap** a través de la librería osmdroid: **no necesita API key ni
cuenta de facturación**. La app se identifica ante el servidor de teselas con su nombre de
paquete (`User-Agent`, requisito de la política de uso de OSM) y guarda las teselas en la
caché de la aplicación.

> **Por qué no Google Maps.** El guion de la práctica menciona Google Maps, pero el profesor
> indicó de forma personal que se podía usar cualquier herramienta para el mapa, como
> OpenStreetMap, y por eso se usó osmdroid, que además evita crear una clave de API.

Las indicaciones para llegar al almacén no las calcula la app. El botón **Cómo llegar** lanza un
`Intent` con la dirección `https://www.google.com/maps/dir/?api=1&destination=lat,lon`, que abre
Google Maps si está instalado, u otra aplicación o el navegador si no lo está, sin necesidad de clave.

### Catálogo desde el navegador del móvil

La tienda de la Práctica 1 también se puede abrir desde el navegador del móvil, sin la app, en
`http://<IP del PC>:8080/products`. El servidor escucha en todas las interfaces (`server.address=0.0.0.0`)
y esa página es pública, y el móvil y el PC deben estar en la misma red.

### 3. Dirección del servidor

`api/ApiClient.java` apunta a `http://10.0.2.2:8080/`, que es como el **emulador** ve el
`localhost` del PC. Si usas un **móvil físico**, cambia `BASE_URL` por la IP de tu PC en la
red local (por ejemplo `http://192.168.1.20:8080/`).

### 4. Ejecutar

Abrir el proyecto en Android Studio, **Sync Now** y pulsar ▶ (Run 'app').

> **Emulador sin internet.** Si el emulador no resuelve nombres (el mapa no carga y
> `adb shell ping google.com` falla aunque `ping 8.8.8.8` funcione), arráncalo con un DNS
> propio desde la terminal:
> ```bash
> emulator -avd <nombre_avd> -dns-server 8.8.8.8,1.1.1.1
> ```

> **Ubicación en el emulador.** Por defecto el emulador está en California. Para probar los
> almacenes (zona de Granada): `⋯ → Location`, escribir `37.18, -3.60` y **Set location**.

## Dependencias

| Librería | Versión | Uso |
|---|---|---|
| Retrofit | 2.11.0 | Cliente HTTP de la API REST |
| Retrofit converter-gson (Gson) | 2.11.0 | JSON ⇄ objetos Java |
| OkHttp (con Retrofit) | — | Interceptor que añade `Authorization: Basic` |
| RecyclerView | 1.4.0 | Listas (catálogo, carrito, gestión) |
| Material Components | 1.10.0 | Tema Material 3, diálogos, `BottomNavigationView`, Snackbar |
| Glide | 4.16.0 | Descarga y cachea las imágenes de los productos a partir de su URL |
| osmdroid | 6.1.20 | Mapa de OpenStreetMap con los almacenes (sin API key). Sustituye a Google Maps con el visto bueno del profesor |
| JUnit | 4.13.2 | Tests unitarios |

## Estructura del proyecto

```
app/src/main/
├── AndroidManifest.xml            Permisos (INTERNET, ubicación)
├── java/es/ugr/dss/dssshop/
│   ├── MainActivity.java          Contenedor: BottomNavigationView + fragments (show/hide)
│   ├── api/
│   │   ├── ProductApi.java        Interfaz Retrofit con los endpoints
│   │   └── ApiClient.java         Retrofit/OkHttp + interceptor de autenticación
│   ├── model/                     Product, CartItem, UserInfo, OrderRequest/Response, Warehouse
│   ├── cart/CartManager.java      Carrito (singleton) persistido en SharedPreferences
│   ├── session/
│   │   ├── SessionManager.java    Credenciales y roles en memoria
│   │   └── LoginHelper.java       Login contra GET /api/me
│   ├── adapter/                   ProductAdapter, CartAdapter, ManageProductAdapter
│   ├── fragment/                  Catalog, Cart, Map, Admin (→ Login / Manage)
│   └── util/                      Notifier (Snackbars), ApiErrors, MapFormat, ProductFilter (búsqueda), ProductImage (Glide), LoginDialog, ProductDialog
└── res/
    ├── layout/                    activity_ · fragment_ · item_ (filas) · dialog_ (modales)
    ├── menu/bottom_nav.xml        Las 4 pestañas
    └── drawable/ic_nav_*.xml      Iconos de la barra inferior
app/src/test/                      Tests unitarios (JUnit) + utilidades (FakeContext…)
```

Convención de nombres de layout: el prefijo indica el tipo (`fragment_`, `item_`, `dialog_`,
`activity_`) y la segunda palabra la zona (`cart`, `manage`, `product`…).

## API REST utilizada (backend de la Práctica 1)

Base: `http://<host>:8080`. Autenticación: **HTTP Basic** (cabecera `Authorization`).

| Método | Endpoint | Acceso | Descripción | Respuestas |
|---|---|---|---|---|
| `GET` | `/api/products` | Público | Lista de productos | 200 |
| `GET` | `/api/warehouses` | Público | Almacenes con su posición, para el mapa | 200 |
| `GET` | `/api/me` | Autenticado | Usuario y roles (se usa para iniciar sesión) | 200, 401 |
| `POST` | `/api/products` | ADMIN, MANAGER | Crear producto | 201, 400, 401, 403 |
| `PUT` | `/api/products/{id}` | ADMIN, MANAGER | Editar nombre, precio, stock e imagen | 200, 400, 401, 403, 404 |
| `DELETE` | `/api/products/{id}` | ADMIN | Borrar producto | 204, 401, 403, 404 |
| `POST` | `/api/orders` | Autenticado | Comprar (descuenta stock) | 201, 401, 404, 409 |

Detalles del contrato:

- **Producto:** `{"id":1,"name":"Boli","price":2.5,"stock":10,"imageUrl":"https://..."}`. En el alta no se envía `id`.
  `imageUrl` es opcional (nulo o vacío significa sin imagen) y debe ser una URL `http` o `https` de hasta 500
  caracteres, o el servidor responde `400`.
- **Almacén:** `{"id":1,"name":"Almacén Centro","city":"Granada","latitude":37.1773,"longitude":-3.5986}`.
- **`GET /api/me`:** `{"username":"admin","roles":["ADMIN"]}`.
- **`POST /api/orders`** recibe solo ids y cantidades:
  `{"items":[{"productId":1,"quantity":2}]}`. **Los precios no se envían**: el servidor
  los lee de su base de datos y calcula el total. Devuelve
  `{"username":"user","total":5.0,"items":[{"productId":1,"name":"Boli","quantity":2,"unitPrice":2.5,"subtotal":5.0}]}`.
  La operación es atómica (todo o nada) y bloquea cada producto mientras descuenta stock.
  Con stock insuficiente responde `409` y con un producto ya borrado `404`, ambos con
  `{"message":"..."}` que la app muestra al usuario.

## Tests

```bash
./gradlew testDebugUnitTest      # Windows: gradlew.bat testDebugUnitTest
```

50 tests unitarios (JUnit 4, sin emulador):

| Clase | Tests | Qué comprueba |
|---|---|---|
| `CartManagerTest` | 15 | Tope por stock (también lo ya añadido), acumulación, cantidades inválidas, quitar/vaciar, totales, lista no modificable, persistencia tras reiniciar y JSON corrupto |
| `SessionManagerTest` | 10 | Permisos por rol (ADMIN/MANAGER/USER), cabecera Basic, logout, roles inmodificables |
| `MapFormatTest` | 2 | Texto de distancia (metros y kilómetros) |
| `ModelJsonTest` | 9 | Contrato JSON: lectura de productos (con y sin imagen)/pedidos/usuario y que el pedido no envía precios |
| `ApiErrorsTest` | 5 | Lectura del `message` de Spring y valores por defecto |
| `WarehouseTest` | 3 | Contrato JSON de `api/warehouses` |
| `ProductFilterTest` | 6 | Búsqueda por nombre, sin distinguir mayúsculas ni acentos |

El informe HTML queda en `app/build/reports/tests/testDebugUnitTest/index.html`.

Las pantallas (modales, listas, mapa) y la integración con el servidor se verifican con las
pruebas manuales en el emulador, cuyos resultados están en el informe de pruebas
(`Informe_de_Pruebas.pdf`, dentro de `MateGomezPablo_DocsAndTests.zip`).

## Documentación

| Documento | Contenido |
|---|---|
| `Manual_de_Usuario.pdf` | Cómo usar la aplicación, con capturas |
| `Documentacion_Tecnica.pdf` | Arquitectura, diagramas de clases, flujo de datos, autenticación y autorización |
| `Informe_de_Pruebas.pdf` | Tests unitarios, pruebas manuales e incidencias |
| `Pruebas/Guion_Pruebas_Manuales.pdf` | Los 11 casos de prueba manual que se ejecutan en el emulador |
| `Pruebas/Resultados_Pruebas_Manuales.pdf` | Resultado de cada caso, con el entorno, los datos tras las pruebas y la evidencia |
| `Pruebas/Capturas_Pruebas_Manuales/` | Capturas de pantalla de cada caso |

Todo está en `MateGomezPablo_DocsAndTests.zip`, con los
tres primeros documentos en la raíz y el resto en la carpeta `Pruebas`.

## Limitaciones conocidas

- **Tráfico HTTP sin cifrar** (`usesCleartextTraffic=true`): válido solo para desarrollo con
  el emulador. En producción haría falta HTTPS, ya que HTTP Basic envía las credenciales en
  cada petición.
- **Credenciales de prueba en memoria** en el servidor (`{noop}`), sin cifrado de contraseña.
- **La sesión no se guarda**: al cerrar la app hay que iniciar sesión de nuevo (decisión
  deliberada para no dejar la contraseña en el móvil).
- **Los pedidos no se persisten** en el servidor: solo se descuenta el stock y se devuelve el
  recibo.
- **El carrito guarda una copia del producto** (precio y stock del momento en que se
  añadió). El servidor recalcula con los datos actuales al comprar y avisa si algo cambió.
- **Edición con “última escritura gana”**: dos personas editando el mismo producto a la vez
  se pisan.
- Los **almacenes los sirve el backend** (`GET /api/warehouses`, público). Son tres de
  ejemplo en la zona de Granada, que el servidor carga la primera vez. Si el servidor no
  responde, el mapa no muestra almacenes y avisa, y se reintenta al volver a la pestaña. No
  hay pantalla para editarlos.
- El mapa **necesita conexión** para descargar las teselas (solo se cachean las ya vistas) y
  usa los servidores públicos de OpenStreetMap, pensados para uso moderado: para una
  aplicación en producción habría que usar un proveedor de teselas propio o de pago.
- La distancia que muestra el mapa es **en línea recta**, no sigue las calles ni calcula el tiempo de
  viaje. Las indicaciones reales las da la aplicación de mapas del móvil con el botón Cómo llegar,
  y sin ninguna instalada se abre en el navegador.
- Las imágenes de ejemplo de los productos son fotos de **Wikimedia Commons**, con licencias libres, cuyos autores y
  licencias figuran en el README de la Práctica 1. La **imagen** de un producto es una URL que se escribe en Gestión, y no un archivo subido al servidor. Es
  opcional, necesita conexión para descargarse y, si falta o falla, se ve un icono de reserva. Los productos no
  tienen descripción.
