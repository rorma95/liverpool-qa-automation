# Automatización QA: flujo de compra en liverpool.com.mx

Prueba técnica de QA Automation. Automatiza con **Selenium + Java + Cucumber** el flujo que pide el examen: con una sesión iniciada, navegar a seis productos (botas, mocasines, perfumes, laptop Lenovo, pantalla Sony y Xbox), agregarlos a la bolsa e ir a **Comprar ahora**.

> **Alcance de seguridad:** las pruebas se detienen al llegar al checkout. Nunca se paga, no se capturan datos de pago y no se genera ningún pedido.

**Video con la explicación de la solución:** Se encuentran tres videos en la siguiente carpeta de Google Drive: https://drive.google.com/drive/folders/1j2sBcCPbf4u1fV8WVAvmfgiNBq5ca1WT

## Contenido

1. [Qué se automatizó y qué se planeó](#1-qué-se-automatizó-y-qué-se-planeó)
2. [Tecnologías](#2-tecnologías)
3. [Cómo funciona la sesión (OTP)](#3-cómo-funciona-la-sesión-otp)
4. [Cómo ejecutar](#4-cómo-ejecutar)
5. [Casos automatizados](#5-casos-automatizados)
6. [Diseño de pruebas completo: funcionales, negativos y edge cases](#6-diseño-de-pruebas-completo-funcionales-negativos-y-edge-cases)
7. [Riesgos y mitigaciones](#7-riesgos-y-mitigaciones)
8. [Supuestos y limitaciones](#8-supuestos-y-limitaciones)
9. [Diseño del código](#9-diseño-del-código)

---

## 1. Qué se automatizó y qué se planeó

El examen pide casos funcionales, casos negativos, edge cases y riesgos. Se hizo así:

- **Se planearon 50 casos** (15 funcionales, 13 negativos y 22 edge cases), cada uno con prioridad, pasos y resultado esperado. Están completos en la [sección 6](#6-diseño-de-pruebas-completo-funcionales-negativos-y-edge-cases).
- **Se automatizaron 5 escenarios** (CP-01 a CP-05) que cubren lo más básico y más importante: el flujo completo hasta el checkout, la consistencia de la bolsa, un negativo sin sesión, un negativo sin talla y un edge con productos con y sin selector de talla.
- **Los casos restantes están diseñados, pero no automatizados.** El motivo es el tiempo del examen y que las pruebas corren contra el sitio real, con datos que cambian. Cada uno se puede agregar como un escenario nuevo en los `.feature` reutilizando las mismas páginas y pasos.

Estados que se usan en las tablas:

| Estado | Significado |
|---|---|
| **Automatizado** | Un escenario lo valida con una aserción real. |
| **Parcial** | Un escenario lo recorre, pero no valida todo el resultado esperado (la nota dice qué falta). |
| **Planeado** | Diseñado y documentado, sin automatizar. |

Resumen de cobertura:

| Tipo | Casos planeados | Automatizado | Parcial | Planeado |
|---|---|---|---|---|
| Funcionales | 15 | 8 | 6 | 1 |
| Negativos | 13 | 2 | 0 | 11 |
| Edge cases | 22 | 2 | 7 | 13 |
| **Total** | **50** | **12** | **13** | **25** |

---

## 2. Tecnologías

| Herramienta | Uso |
|---|---|
| Java 21 | Lenguaje |
| Gradle | Compilación y ejecución (el toolchain descarga el JDK 21 si no está instalado) |
| Selenium 4.27.0 | Automatización del navegador (Chrome) |
| WebDriverManager 5.9.2 | Descarga el chromedriver que corresponde a tu Chrome |
| Cucumber 7.20.1 (JUnit) | Escenarios en Gherkin (pasos en inglés) |
| PicoContainer | Comparte datos entre las clases de pasos de un mismo escenario |
| JUnit 5 | Solo sus aserciones (`Assertions`) |

---

## 3. Cómo funciona la sesión (OTP)

Liverpool pide un código OTP al iniciar sesión, así que **automatizar el login no es viable** (riesgo R02). La solución:

1. Existe un perfil de Chrome dedicado a la suite (por defecto `C:\liverpool-qa-profile`).
2. Se inicia sesión **una sola vez a mano** en ese perfil con `gradle prepararSesion`.
3. Las pruebas abren Chrome con ese perfil y entran ya con la sesión activa.
4. Los escenarios con la etiqueta `@guest` abren Chrome en incógnito, sin sesión.

El perfil guarda cookies de sesión: está fuera del repositorio y nunca se versiona. El repositorio no contiene credenciales.

---

## 4. Cómo ejecutar

### Requisitos

- Chrome instalado.
- JDK 21 (si no lo tienes, Gradle lo descarga con el toolchain).
- Gradle 9 o el wrapper del repositorio (`gradlew`).
- Una cuenta propia de Liverpool y acceso al celular o correo donde llega el OTP.
- Conexión a internet (WebDriverManager descarga el chromedriver la primera vez).

### Primera vez: guardar la sesión

```
gradle prepararSesion
```

Se abre Chrome en liverpool.com.mx. Inicia sesión a mano (correo, contraseña y OTP). Tienes 2 minutos; después Chrome se cierra y la sesión queda guardada en el perfil. Repite este paso si la sesión expira.

### Ejecutar las pruebas

```
gradle test                                          # todos los escenarios
gradle test "-Dcucumber.filter.tags=@cp01"           # un escenario
gradle test "-Dcucumber.filter.tags=@negative"       # todos los negativos
gradle test "-Dcucumber.filter.tags=@cp02 or @cp03"  # varios
gradle test "-Dcucumber.execution.dry-run=true"      # solo revisa que cada paso tenga definición
```

En PowerShell las opciones `-D` van entre comillas, como arriba. Etiquetas disponibles: `@cp01` a `@cp05`, `@e2e`, `@negative`, `@edge`, `@guest`.

Si no usas Windows, indica dónde guardar el perfil de Chrome (en los dos comandos):

```
gradle prepararSesion "-Dqa.profile=/home/usuario/liverpool-perfil"
gradle test "-Dqa.profile=/home/usuario/liverpool-perfil"
```

### Dónde quedan los resultados

| Qué | Dónde |
|---|---|
| Reporte de Gradle | `build/reports/tests/test/index.html` |
| Reporte de Cucumber | `build/cucumber-reports/reporte.html` y `reporte.json` |
| Captura de un escenario que falla | `build/screenshots/<escenario>.png` (también adjunta en el reporte de Cucumber) |
| Diagnóstico de un fallo | En la consola y en el reporte de Cucumber: URL, título y errores de la consola del navegador |

El diagnóstico sirve para distinguir un error del sitio (por ejemplo 503 o 500) de un error de la prueba.

---

## 5. Casos automatizados

| ID | Tipo | Etiquetas | Qué valida |
|---|---|---|---|
| CP-01 | Funcional (E2E) | `@cp01 @e2e` | Con sesión: vacía la bolsa, agrega el segundo producto de Botas y el primero de Mocasines, Perfumes, Lenovo, Sony y Xbox, abre la bolsa y verifica que haya 6 productos y que sean exactamente los agregados (por id). Pulsa Comprar y verifica que llega al checkout. |
| CP-02 | Funcional | `@cp02` | Con sesión: agrega el segundo producto de Botas y el primero de Mocasines. La bolsa muestra exactamente esos 2 productos, Subtotal − Descuento es igual, al centavo, a la suma de (precio × cantidad) de las líneas y el botón Comprar está disponible. |
| CP-03 | Negativo | `@cp03 @negative @guest` | Sin sesión (incógnito): agrega botas, abre la bolsa y pulsa Comprar. Debe aparecer el formulario de inicio de sesión, no el checkout. |
| CP-04 | Negativo | `@cp04 @negative` | Con sesión: abre unas botas y pulsa Agregar sin elegir talla. No debe aparecer el aviso "Agregaste…" y la bolsa debe seguir con 0 productos. |
| CP-05 | Edge | `@cp05 @edge` | Con sesión: agrega un producto sin selector de talla (Xbox, que puede mostrar el modal de garantía) y uno con talla (botas). La bolsa tiene exactamente esos 2. |

Cómo se llega a cada producto:

| Producto | Ruta |
|---|---|
| Botas | Categorías → Hombre → Botas |
| Mocasines | Categorías → Hombre → Mocasines de Hombre |
| Perfumes | Categorías → Belleza → Perfumes Hombre |
| Laptop Lenovo, pantalla Sony, Xbox | Buscador ("Computadora Lenovo", "Pantalla Sony", "Xbox Series S") |

No se fija ningún producto específico: se toma una posición del listado (el primer producto o el segundo, según el paso; se define en cada línea del `.feature`), porque el catálogo cambia todos los días.

---

## 6. Diseño de pruebas completo: funcionales, negativos y edge cases

Prioridad: **P1** crítico (smoke), **P2** importante, **P3** deseable. Todas las pruebas se detienen en el checkout.

### 6.1 Casos funcionales

| ID | Prio | Caso | Resultado esperado | Estado |
|---|---|---|---|---|
| F01 | P1 | Navegar a Botas: Categorías → Hombre → Botas | URL y título correctos; listado con 1 o más productos | **Automatizado** (CP-01 a CP-05): valida que el listado tenga productos |
| F02 | P1 | Navegar a Mocasines: Hombre → Mocasines de Hombre | Igual que F01 | **Automatizado** (CP-01, CP-02) |
| F03 | P1 | Navegar a Perfumes: Belleza → Perfumes Hombre | Listado cargado con productos | **Automatizado** (CP-01) |
| F04 | P1 | Navegar a Computadora Lenovo por el buscador | Resultados cuyo nombre o marca contiene "Lenovo" | **Parcial** (CP-01): busca y agrega, no valida la marca |
| F05 | P1 | Navegar a Pantalla Sony por el buscador | Resultados con marca Sony | **Parcial** (CP-01): igual que F04 |
| F06 | P1 | Navegar a Xbox por el buscador | Resultados relacionados con Xbox | **Parcial** (CP-01, CP-05): igual que F04 |
| F07 | P1 | Abrir el detalle de un producto | Se muestran nombre, precio, imagen y botón de agregar | **Parcial** (todos): valida la URL del detalle y el botón Agregar, no el resto |
| F08 | P1 | Agregar zapatos con talla | Confirmación visible; contador de bolsa +1 | **Automatizado** (CP-01, CP-02, CP-05): se valida que el producto aparezca en la bolsa |
| F09 | P1 | Agregar perfume | Contador +1 | **Automatizado** (CP-01): se valida en la bolsa |
| F10 | P1 | Agregar electrónicos (Lenovo, Sony y Xbox) | Contador acumulado correcto | **Automatizado** (CP-01): se valida en la bolsa |
| F11 | P1 | Contenido de la bolsa con los 6 productos | 6 líneas; nombres y precios coinciden con el detalle; cantidad = 1 | **Parcial** (CP-01, CP-02): valida cantidad de líneas e ids exactos, no compara nombre ni precio con el detalle |
| F12 | P2 | Subtotal correcto | Suma de precios = subtotal mostrado, al centavo | **Automatizado** (CP-02): Subtotal − Descuento = suma de las líneas |
| F13 | P1 | Ir a comprar ahora | Llega al checkout; sesión conservada; 6 productos visibles | **Parcial** (CP-01): valida que se llegue al checkout, no revisa su contenido |
| F14 | P1 | E2E completo | Flujo completo sin intervención manual | **Automatizado** (CP-01) |
| F15 | P2 | Eliminar un producto de la bolsa | Quedan 5 líneas; subtotal y contador se actualizan | **Planeado**: la eliminación solo se usa para vaciar la bolsa antes de cada escenario |

### 6.2 Casos negativos

| ID | Prio | Caso | Resultado esperado | Estado |
|---|---|---|---|---|
| N01 | P1 | Agregar zapatos sin elegir talla | Se bloquea y muestra mensaje de talla requerida; bolsa sin cambios | **Automatizado** (CP-04): valida que no aparece el aviso de agregado y que la bolsa queda en 0, no lee el texto del mensaje |
| N02 | P1 | Ir a comprar con la bolsa vacía | Botón deshabilitado o mensaje de bolsa vacía; no llega al checkout | **Planeado** |
| N03 | P2 | Búsqueda sin resultados (`zzzzqqq123`) | Mensaje de "sin resultados"; sin errores en la página | **Planeado** |
| N04 | P2 | Producto o talla agotada | Talla deshabilitada o mensaje de agotado; no se agrega | **Planeado**: depende de datos que no se pueden controlar |
| N05 | P2 | Cantidad inválida: 0 | Se rechaza o se elimina la línea de forma controlada | **Planeado** |
| N06 | P2 | Cantidad inválida: negativa o texto (`-1`, `abc`) | No acepta el valor; sin error 500 | **Planeado** |
| N07 | P2 | Cantidad mayor al máximo permitido | Mensaje de límite; la cantidad no excede el máximo | **Planeado** |
| N08 | P2 | Sin sesión: agregar y comprar | Solicita login o permite flujo de invitado, de forma consistente | **Automatizado** (CP-03): como invitado agrega un producto, abre la bolsa y al pulsar Comprar aparece el formulario de login |
| N09 | P3 | Sesión expirada a mitad del flujo | Redirige a login sin perder la bolsa o con aviso claro | **Planeado** |
| N10 | P3 | URL de producto inexistente | Página 404 controlada con navegación de regreso | **Planeado** |
| N11 | P3 | URL de categoría inexistente | 404 o redirección controlada | **Planeado** |
| N12 | P2 | Entradas hostiles en el buscador (`<script>alert(1)</script>`, `' OR 1=1 --`, emojis) | No se ejecuta script; la página no se rompe; el texto aparece escapado | **Planeado** |
| N13 | P3 | Búsqueda vacía | No navega a una página rota; sin error | **Planeado** |

### 6.3 Edge cases

**Producto y precio**

| ID | Prio | Caso | Resultado esperado | Estado |
|---|---|---|---|---|
| E01 | P1 | Consistencia de precio entre listado, detalle y bolsa | El precio final es consistente; si hay promoción, el precio tachado y el vigente son coherentes | **Parcial** (CP-02): compara el resumen de la bolsa contra sus líneas, no contra el listado ni el detalle |
| E02 | P2 | Producto con precio "desde" o rango (variantes) | El precio en la bolsa corresponde a la variante elegida | **Planeado** |
| E03 | P2 | Variante que cambia precio o stock (color, almacenamiento) | Se agrega la variante seleccionada, no la predeterminada | **Planeado** |
| E04 | P3 | Precio o stock cambia entre la bolsa y el checkout | El checkout muestra el precio vigente y advierte del cambio | **Planeado**: no es controlable desde la prueba |
| E05 | P2 | El primer resultado es un accesorio, juego o patrocinado (Xbox) | No se toma un accesorio como si fuera la consola | **Parcial** (CP-01, CP-05): busca "Xbox Series S" y toma el primer resultado (CP-01) o el segundo (CP-05), sin validar que sea una consola |
| E06 | P2 | Producto de marketplace (vendedor externo) | Se agrega; la bolsa separa el vendedor y los envíos | **Planeado** |

**Bolsa**

| ID | Prio | Caso | Resultado esperado | Estado |
|---|---|---|---|---|
| E07 | P1 | Agregar el mismo producto dos veces | Incrementa la cantidad en la misma línea (o comportamiento documentado) | **Planeado** |
| E08 | P2 | Doble clic rápido en Agregar | Se agrega una sola vez o la cantidad es coherente con los clics aceptados | **Planeado** |
| E09 | P2 | Persistencia al refrescar la página | La bolsa conserva los productos | **Parcial** (CP-01, CP-02): la bolsa se abre con una carga nueva de la página y conserva los productos; no hay un caso dedicado a refrescar |
| E10 | P2 | Persistencia al cerrar sesión y volver a entrar | La bolsa del usuario se conserva | **Planeado** |
| E11 | P3 | Bolsa en dos pestañas | Los cambios de una pestaña se reflejan al recargar la otra | **Planeado** |
| E12 | P1 | Bolsa con residuos de ejecuciones anteriores | Se vacía al inicio; la prueba no depende de estado anterior | **Automatizado** (CP-01, CP-02, CP-04, CP-05): el paso `the bag is empty` la vacía antes de cada escenario |
| E13 | P3 | Límite máximo de productos distintos en la bolsa | Mensaje de límite o comportamiento documentado | **Planeado** |

**Interrupciones del flujo (propias del sitio)**

| ID | Prio | Caso | Resultado esperado | Estado |
|---|---|---|---|---|
| E14 | P1 | Un banner o popup intercepta el clic | El framework lo detecta y lo cierra sin fallar | **Parcial**: `click` detecta el clic interceptado, cierra avisos (Aceptar, Entendido, Cerrar) y reintenta; ninguna prueba fuerza el popup |
| E15 | P2 | Modal de garantía extendida en electrónicos | Se rechaza y el producto queda en la bolsa | **Automatizado** (CP-01, CP-05): el modal se cierra con "No, gracias" y el producto aparece en la bolsa |
| E16 | P2 | Solicitud de código postal o ubicación | Se resuelve con un CP fijo y el flujo continúa | **Planeado**: en la exploración manual del flujo no apareció |
| E17 | P2 | Producto no entregable en el código postal | Mensaje claro; no permite continuar sin resolver | **Planeado** |
| E18 | P2 | Carga diferida y scroll en listados | Se hace scroll hasta que el elemento sea visible antes de interactuar | **Parcial**: cada clic centra el elemento con scroll antes de hacerlo, sin caso dedicado |
| E19 | P2 | Re-render del DOM (`StaleElementReferenceException`) | La espera explícita y el re-localizado lo absorben sin pruebas inestables | **Parcial**: todas las esperas ignoran ese error y reintentan, sin caso dedicado |

**Navegación y dispositivo**

| ID | Prio | Caso | Resultado esperado | Estado |
|---|---|---|---|---|
| E20 | P3 | Botón "atrás" desde la bolsa y el checkout | Se conserva el estado de la bolsa; sin errores | **Planeado** |
| E21 | P3 | Viewport móvil | El menú hamburguesa permite llegar a las mismas categorías | **Planeado** |
| E22 | P3 | Idioma, moneda y formato de precios | El parseo de `$1,299.00` funciona | **Parcial** (CP-02): `Parseo.precio` se usa para sumar las líneas, sin prueba unitaria propia |

---

## 7. Riesgos y mitigaciones

| ID | Riesgo | Impacto | Prob. | Mitigación y estado |
|---|---|---|---|---|
| R01 | Antibot o captcha bloquea Selenium | Alto | Alta | No se observó captcha. Se usa un perfil real de Chrome y esperas explícitas. En una ejecución completa el sitio respondió 503 y 500 (causa no confirmada); el diagnóstico de fallos lo hace visible. |
| R02 | Login con OTP o captcha | Alto | Media | **Confirmado.** No se automatiza el login: la sesión se guarda una vez en un perfil de Chrome (`gradle prepararSesion`). |
| R03 | Localizadores inestables (clases generadas, pruebas A/B) | Alto | Alta | Se prefieren `data-testid`, `aria-label` y texto. Todos los localizadores viven en los Page Objects. |
| R04 | El catálogo, el stock y los precios cambian a diario | Medio | Alta | No se fija ningún SKU: se toma una posición del listado (el primero o el segundo, según el paso). |
| R05 | Estado compartido: una sola bolsa por usuario | Medio | Alta | La bolsa se vacía al iniciar cada escenario y no se ejecuta en paralelo. |
| R06 | Ejecutar contra producción genera pedidos reales | Alto | Baja | Las pruebas se detienen en el checkout. No se ingresan datos de pago. |
| R07 | Credenciales expuestas en el repositorio | Alto | Media | No hay credenciales en el código. La sesión vive en un perfil local fuera del repositorio. |
| R08 | Popups y modales intermitentes causan fallos | Medio | Alta | `click` cierra avisos que tapan el elemento y reintenta; el modal de garantía se maneja al agregar. |
| R09 | Iframes o contenido de terceros en el checkout | Medio | Media | No se interactúa con el checkout: la prueba termina al llegar. Riesgo documentado para casos futuros. |
| R10 | Términos de uso sobre la automatización | Medio | Baja | Tráfico mínimo: un navegador por escenario, sin paralelismo, con fines de evaluación. |
| R11 | Tiempo limitado del examen | Medio | Alta | Se priorizó el flujo pedido y un caso representativo por tipo; el resto está planeado en este README. |
| R12 | El menú de categorías abre con el mouse y a veces no reacciona | Medio | Media | Observado durante la implementación. `hoverUntilVisible` reintenta sacando y metiendo el mouse; el clic en el submenú es por JavaScript para no depender de dónde quede el cursor. |
| R13 | El sitio responde con errores 503 o 500 | Alto | Media | Observado durante una ejecución completa (causa no confirmada). La navegación al listado se reintenta una vez y cada fallo guarda captura y diagnóstico. Conviene ejecutar con el sitio estable. |

---

## 8. Supuestos y limitaciones

- **El entorno es producción.** Los datos (productos, precios, stock) son reales y cambian; por eso no se fijan productos.
- **La sesión es una precondición.** Si el perfil no tiene sesión activa, el paso `the user session should be active` falla con un mensaje que indica ejecutar `gradle prepararSesion`.
- **Usuario dedicado.** Se supone una cuenta de pruebas cuya bolsa se puede vaciar; cada escenario con sesión empieza vaciándola.
- **Perfil por defecto en Windows** (`C:\liverpool-qa-profile`); en otros sistemas se indica con `-Dqa.profile`.
- **Solo Chrome de escritorio.** No se cubren otros navegadores ni la versión móvil.
- **Inestabilidad del sitio.** Si el sitio devuelve 503 o 500, los escenarios fallan por causas ajenas al código; el diagnóstico adjunto lo muestra.
- **No se encontró solicitud de código postal** durante la exploración manual del flujo, por lo que no se automatizó.
- **Las aserciones son las esenciales.** Los casos marcados como Parcial en la sección 6 indican qué falta validar.

---

## 9. Diseño del código

```
src/test
├── java
│   ├── pages            Page Objects
│   │   ├── BasePage.java        Única clase que usa Selenium (esperas, clics, hover, navegador)
│   │   ├── Header.java          Menú de categorías, buscador y estado de la sesión
│   │   ├── PaginaPrincipal.java
│   │   ├── ListadoProductos.java
│   │   ├── DetalleProducto.java
│   │   ├── PaginaBolsa.java
│   │   ├── LineaBolsa.java      Una línea de la bolsa (id, nombre, precio, cantidad)
│   │   ├── PaginaCheckout.java
│   │   └── PaginaLogin.java
│   ├── steps            Pasos de Cucumber y hooks
│   │   ├── SessionSteps.java    Sesión y login
│   │   ├── CatalogSteps.java    Navegar, abrir y agregar productos
│   │   ├── BagSteps.java        Bolsa y checkout
│   │   ├── Contexto.java        Memoria de un escenario (ids de los productos agregados)
│   │   └── Hooks.java           Abre y cierra el navegador; captura y diagnóstico si falla
│   ├── utils
│   │   ├── Parseo.java          "$1,299.00" → 1299.00 y URL de producto → id
│   │   └── PrepararSesion.java  Guarda la sesión una vez, a mano
│   └── runner/TestRunner.java   Arranca Cucumber
└── resources
    ├── 01_compra.feature        CP-01, CP-02
    ├── 02_negativos.feature     CP-03, CP-04
    └── 03_edge.feature          CP-05
```

Decisiones principales:

- **BDD con Cucumber.** Los escenarios se leen como el flujo de negocio y los pasos se reutilizan entre escenarios.
- **Page Object Model con `BasePage`.** Solo `BasePage` llama a Selenium. Las páginas heredan sus acciones y guardan los localizadores; las aserciones están en los pasos, nunca en las páginas.
- **Esperas explícitas.** Dos tiempos: 10 segundos para elementos que deben aparecer y 3 para elementos opcionales (modal de garantía, selector de talla). No hay pausas fijas en las pruebas.
- **Independencia de escenarios.** Cada escenario abre su propio navegador (`Hooks`), vacía la bolsa y guarda sus datos en su propio `Contexto`.
- **Bolsa verificada por id.** Cada producto agregado guarda su id (tomado de la URL del detalle) y la bolsa debe contener exactamente esos ids.
- **Evidencia al fallar.** Captura de pantalla, URL, título y errores de la consola del navegador.
