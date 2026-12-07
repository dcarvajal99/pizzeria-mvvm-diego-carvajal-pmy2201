# PizzeriaApp — Semana 07

PMY2201 — Desarrollo de APP Móviles I — Actividad formativa "Utilizando patrones en Aplicaciones Móviles".

La `PizzeriaApp` de la semana 06 se reestructuró con el patrón **MVVM (Model-View-ViewModel)** y los principios **SOLID** y **KISS**. La app hace lo mismo que antes: resumen, registro de clientes y pedidos, carta, animaciones, menú y progreso. Lo que cambió es cómo se reparten las responsabilidades:

- **Model:** entidades, reglas de negocio y acceso a los datos detrás de interfaces de repositorio.
- **ViewModel:** uno por pantalla principal (`MainViewModel`, `RegistroViewModel` y `ConsultaViewModel`).
- **View:** Composables simples que solo dibujan el estado que reciben.

## Abrir y ejecutar

1. En Android Studio usa **File → Open** y elige la carpeta `PizzeriaApp`. Espera a que termine la sincronización de Gradle.
2. Elige un dispositivo virtual (se probó en un **Pixel 4, API 37**) y presiona **Run ▶** con la configuración `app`.
3. Desde el menú ☰ o los accesos rápidos del inicio, ve a Clientes, Productos o Pedidos.

## Arquitectura

```
          VIEW (:ui)                       VIEWMODEL (:ui)                     MODEL (:datos)
  ┌───────────────────────┐ acciones ┌────────────────────┐        ┌───────────────────────────────┐
  │ PantallaInicio        │ ───────► │ MainViewModel      │ ─────► │ RepositorioResumen  (interfaz) │
  │                       │ ◄─────── │                    │ ─────► │ RepositorioPedidos  (interfaz) │
  ├───────────────────────┤ LiveData ├────────────────────┤        │ RepositorioClientes (interfaz) │
  │ PantallaClientes      │ ───────► │ RegistroViewModel  │ ─────► │ RepositorioProductos(interfaz) │
  │ PantallaPedidos       │ ◄─────── │                    │        └───────────────┬───────────────┘
  ├───────────────────────┤          ├────────────────────┤                        │ implementan
  │ PantallaProductos     │ ───────► │ ConsultaViewModel  │ ─────►  Repositorio*Local ──► FuenteDatosLocal
  └───────────────────────┘ ◄─────── └────────────────────┘                          (la pizzería en memoria)

  :app  MainActivity + ContenedorDependencias: crea las implementaciones y las entrega a cada ViewModel
```

- La **vista** muestra el estado y avisa lo que hace la persona (escribir, registrar, filtrar). No calcula ni guarda nada.
- El **ViewModel** recibe la acción, le pide los datos o el cambio a los repositorios y publica un estado nuevo en su `LiveData`. Solo conoce las **interfaces** de los repositorios.
- El **modelo** aplica las reglas y guarda los datos. Los repositorios exponen `Flow`: cuando una pantalla registra algo, las demás lo ven solas. Por ejemplo, al registrar un cliente en Clientes, el resumen del inicio cambia sin que nadie se lo avise.

## Paso 1: análisis de la estructura anterior

| En la semana 06 | Problema | En la semana 07 |
|---|---|---|
| Un solo `PizzeriaViewModel` para las cuatro pantallas | Una clase con la lógica de todo; cualquier cambio la tocaba | Tres ViewModels, uno por pantalla principal |
| Un solo `RepositorioPizzeria`: carga, resumen, clientes y pedidos | Varias responsabilidades en una clase concreta | `FuenteDatosLocal` (guarda) y un repositorio por entidad, cada uno con su interfaz |
| `FormularioCliente` guardaba el texto con `rememberSaveable` y validaba | Estado y lógica dentro de un Composable | El `RegistroViewModel` guarda el formulario y los errores; la vista solo los dibuja |
| `FormularioPedido` guardaba el cliente, el producto y la cantidad elegidos | Ídem | Lo guarda el `RegistroViewModel`, que también limita la cantidad a 1–100 |
| El ViewModel creaba su repositorio en el constructor por defecto | Dependencia fija y difícil de probar | `ContenedorDependencias` crea las implementaciones; cada ViewModel las recibe por el constructor |

## Componentes

| Capa | Archivo | Responsabilidad |
|---|---|---|
| **Model** | `datos/modelo/*` | Entidades (`Cliente`, `Producto`, `Pedido`) con sus reglas: precios, impuestos, descuentos y promociones. `Resumen.kt` define la regla del resumen |
| | `datos/logica/*` | La pizzería (registro de clientes, carta y pedidos), el inventario y los datos de ejemplo |
| | `datos/fuente/FuenteDatosLocal.kt` | Guarda la pizzería en memoria (la lista local hace de base de datos). Un `Mutex` evita dos cambios a la vez y un `StateFlow` publica los datos tras cada cambio |
| | `datos/repositorio/Repositorio*.kt` | Una interfaz por entidad y su implementación local. Son intermediarios entre la fuente de datos y los ViewModels |
| **ViewModel** | `ui/inicio/MainViewModel.kt` | Inicio: carga inicial por etapas, resumen, último pedido y "Actualizar resumen" |
| | `ui/registro/RegistroViewModel.kt` | Formularios de cliente y de pedido: lo escrito, los errores, lo elegido, el registro y los avisos |
| | `ui/consulta/ConsultaViewModel.kt` | Productos: la carta agrupada por categoría y el filtro |
| **View** | `ui/inicio/PantallaInicio.kt`, `ui/registro/PantallasRegistro.kt` y `Formularios.kt`, `ui/consulta/PantallaProductos.kt` | Dibujan el estado de su ViewModel |
| | `ui/principal/PantallaPrincipal.kt`, `MenuPrincipal.kt` | Estructura común: barra, menú, navegación con Fade In/Out, carga y avisos. Es el único Composable que conoce los ViewModels |
| | `ui/comun/*` | Piezas compartidas: tarjetas, animaciones, indicadores de progreso y secciones |
| **App** | `app/ContenedorDependencias.kt`, `PizzeriaApplication.kt`, `MainActivity.kt` | Raíz de composición: decide qué implementación hay detrás de cada interfaz y crea los ViewModels con `viewModels { fábrica }` |

## Paso 2: modelo

- **Una responsabilidad por clase (SRP).** `FuenteDatosLocal` solo guarda y entrega los datos. Cada repositorio maneja una sola entidad: clientes, productos, pedidos o el resumen. Las entidades solo tienen reglas de negocio.
- Los repositorios validan con `:utilidades` (correo, celular, nombre), rechazan duplicados y numeran los pedidos. Devuelven un `Resultado` (`Exito` o `Error`) en vez de lanzar excepciones.
- El modelo es Kotlin puro: no depende de Android ni de la interfaz, y se prueba sin emulador.
- La fuente simula 450 ms de latencia por lectura para que el progreso se vea; en las pruebas vale cero o se usa tiempo virtual.

## Paso 3: ViewModels

| ViewModel | Recibe (interfaces) | Publica (`LiveData`) | Acciones |
|---|---|---|---|
| `MainViewModel` | `RepositorioResumen`, `RepositorioPedidos` | `EstadoInicio`: resumen, último pedido, progreso, mensaje | `cargarDatosIniciales`, `actualizarResumen` |
| `RegistroViewModel` | `RepositorioClientes`, `RepositorioProductos`, `RepositorioPedidos` | `EstadoRegistro`: clientes, carta, pedidos, formularios, errores, progreso, mensaje | `cambiarCampo`, `registrarCliente`, `elegirCliente`, `elegirProducto`, `cambiarCantidad`, `registrarPedido` |
| `ConsultaViewModel` | `RepositorioProductos` | `EstadoConsulta`: categorías, filtro, grupos de productos | `filtrar` |

- Ningún ViewModel tiene reglas de negocio ni referencias a la interfaz: no importa Composables, `Context` ni vistas. Las reglas (formato del correo, duplicados, rango de cantidad) las aplica el modelo. El ViewModel solo ubica cada error bajo su campo y arma los avisos.
- Cada ViewModel implementa una interfaz de acciones (`AccionesInicio`, `AccionesRegistro`, `AccionesConsulta`). La vista depende de esa interfaz y no del ViewModel concreto.
- Los avisos se descartan cuando la vista confirma que los mostró, así no se repiten al rotar. El estado sobrevive a la rotación porque vive en el ViewModel.

## Paso 4: vistas (KISS)

- Cada pantalla recibe un estado y una interfaz de acciones: `PantallaInicio(estado, ocupado, acciones, alIrA)`. No tiene `remember` de datos, ni validaciones, ni cálculos.
- La lógica que antes estaba en los formularios (validar y recordar lo escrito o elegido) pasó al `RegistroViewModel`.
- Lo que queda en la vista es solo de presentación: la sección visible (`rememberSaveable`), las animaciones, el foco del teclado y el texto del resumen.

## Paso 5: SOLID y KISS

| Principio | Dónde se aplica |
|---|---|
| **S** — Responsabilidad única | Fuente de datos, repositorios, ViewModels y pantallas tienen una tarea cada uno (tabla *Componentes*) |
| **O** — Abierto/cerrado | Para guardar en una base de datos real basta otra implementación de las interfaces en `ContenedorDependencias`; ni los ViewModels ni las vistas cambian |
| **L** — Sustitución de Liskov | Las implementaciones locales y los repositorios falsos de las pruebas se usan indistintamente detrás de la misma interfaz |
| **I** — Segregación de interfaces | Interfaces pequeñas: `ConsultaViewModel` solo conoce `RepositorioProductos`. Cada pantalla tiene su propia interfaz de acciones |
| **D** — Inversión de dependencias | Los ViewModels dependen de interfaces y reciben las implementaciones por el constructor. Solo `ContenedorDependencias` conoce las clases concretas |
| **KISS** | Inyección de dependencias manual (sin Hilt ni Dagger), `LiveData` como en las semanas anteriores, una lista en memoria como fuente, un `data class` de estado por pantalla y nada de capas extra (por ejemplo, casos de uso) que esta app no necesita |

## Paso 6: pruebas y validación

- **Pruebas unitarias (46):** `./gradlew test`
  - `:utilidades` (8): validaciones, formato y `Resultado`.
  - `:datos` (15): lógica de negocio de las semanas 1 a 4 (6), y fuente de datos y repositorios (9). Por ejemplo, un cliente registrado aparece en los flujos de clientes y del resumen; se rechazan datos inválidos y duplicados; la latencia se mide en tiempo virtual.
  - `:ui`, ViewModels con repositorios falsos (18): `MainViewModelTest` (6), `RegistroViewModelTest` (9) y `ConsultaViewModelTest` (3). Revisan los estados, el progreso, los errores por campo, los avisos, los límites de la cantidad y el filtro.
  - `:ui`, integración Model ↔ ViewModel (5), `IntegracionMvvmTest`: los tres ViewModels con la fuente y los repositorios reales, conectados como en la app. Comprueba que un cliente o pedido registrado en `RegistroViewModel` aparece en el inicio del `MainViewModel`, y que un duplicado no cambia ninguna pantalla.
- **Pruebas instrumentadas (19)**, en el emulador: `./gradlew connectedDebugAndroidTest`
  - `VistasYEstadosTest` (7): cada vista recibe estados de ejemplo y acciones que solo se anotan. Comprueba que dibuja exactamente su estado y que entrega cada acción a su ViewModel; por ejemplo, el formulario muestra el error que trae el estado y no valida por su cuenta. Incluye el progreso y los fundidos.
  - `PantallaPrincipalTest` (12): la app real de punta a punta (View ↔ ViewModel ↔ Model). Cubre el menú, la navegación con Fade In/Out, el botón Atrás, los registros que actualizan el inicio, el cliente nuevo elegido en Pedidos, el filtro de la carta que sobrevive a la rotación y la validación del correo.
  - Cada prueba parte con los datos de ejemplo (`ReglaDatosDeEjemplo` reinicia el contenedor antes de abrir la actividad).
- Se ejecutó la app en un **Pixel 4 (API 37)**: carga, registro con errores y con datos válidos, inicio actualizado, pedido, carta y filtro. Las capturas son de esa revisión.

## Decisiones

- **Nombres de los ViewModels:** los que pide el enunciado. `RegistroViewModel` atiende las pantallas Clientes y Pedidos (sus formularios y listados) y `ConsultaViewModel`, la carta.
- **La validación** es una regla del modelo (`validarDatosCliente` en `:utilidades`), y el repositorio la vuelve a aplicar al guardar. El ViewModel la usa solo para mostrar cada error bajo su campo antes de enviar.
- **La navegación** entre secciones es estado de la interfaz: queda en la vista con `rememberSaveable`.
- **Sin librerías de inyección:** con cuatro repositorios, un contenedor manual es más simple y se lee completo en un archivo (KISS).
- **Caso de negocio:** se mantiene la pizzería de las semanas anteriores (Cliente, Producto y Pedido).
- **SDK mínimo API 23**, igual que en las semanas anteriores.

## Capturas

Están en la carpeta `capturas/` del ZIP.

| Archivo | Muestra |
|---|---|
| `01_estructura_mvvm_modelo_y_app.png` | Android Studio: módulo `datos` (Model) con `fuente`, `logica`, `modelo` y `repositorio`, y módulo `app` con el contenedor de dependencias |
| `01b_estructura_mvvm_vistas_y_viewmodels.png` | Android Studio: módulo `ui` con un paquete por pantalla (`inicio`, `registro`, `consulta`), cada uno con su ViewModel y su vista |
| `02_carga_inicial_main_viewmodel.png` | Carga inicial publicada por el `MainViewModel` |
| `03_inicio_main_viewmodel.png` | Inicio con el resumen del `MainViewModel` |
| `04_clientes_errores_registro_viewmodel.png` | Errores de cada campo, publicados por el `RegistroViewModel` |
| `05_cliente_registrado_registro_viewmodel.png` | Cliente registrado: formulario limpio, lista actualizada y aviso |
| `06_inicio_actualizado_tras_registro.png` | El inicio refleja solo el cliente nuevo (3 clientes, último Pedro Soto): el `MainViewModel` observa el repositorio |
| `07_registrando_pedido_registro_viewmodel.png` | Pedido con el cliente recién registrado ya elegido y el aviso "Registrando pedido..." |
| `08_pedido_registrado_registro_viewmodel.png` | Pedido #4 al inicio de la lista, con su aviso |
| `09_productos_consulta_viewmodel.png` | Carta agrupada por categoría, desde el `ConsultaViewModel` |
| `10_productos_filtrados_consulta_viewmodel.png` | Carta filtrada por "Pizzas" |
