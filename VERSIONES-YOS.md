# Versiones principales de YOS

## YOS Xtream Android 2.36 y LG 3.28 — acceso YOS antes del proveedor

- La app muestra primero el acceso YOS antes de revelar la configuración Xtream o M3U. El token de Android se conserva cifrado con Android Keystore; webOS usa su almacenamiento local para el token, nunca para la contraseña YOS.
- La suscripción se verifica con YOS Membership y puede durar hasta 30 días; al vencerse, el servidor impide llegar al catálogo o a la configuración del proveedor.
- Si una persona olvida sus datos, puede solicitar cambio de usuario o contraseña. La app nunca permite definir una clave nueva: la solicitud se revisa y resuelve solamente desde el panel del administrador YOS.
- El backend registra solicitudes pendientes y puede avisar a `suazasti@gmail.com` cuando se configuren `RESEND_API_KEY` y `MAIL_FROM`; sin esas claves, las solicitudes siguen visibles en el panel y no se envían correos falsos.
- Android `versionCode 41`, `versionName 2.36`: `YOS-2.36-XTREAM-ANDROID-APK`. LG `version 3.28.0`: `YOS-3.28-LG-webOS-IPK` y `YOS-3.28-LG-Instalador-Windows`. Requiere publicar la API HTTPS y colocar su URL en `membership-config.js` antes de compilar una edición operativa.

## YOS Xtream Android 2.35 y LG 3.27 — navegación y catálogo adaptables

- El selector **Xtream / Lista M3U** responde también a las flechas izquierda y derecha, además de OK/Enter. Esto evita depender del puntero en TV Box Claro, XqPro, controles con mini teclado y Magic Remote.
- Un televisor estrena la app en vista Grande; el celular se conserva equilibrado. El usuario puede cambiarlo desde **Vista** sin alterar su cuenta.
- La fecha de vencimiento entregada por una cuenta Xtream ahora muestra fecha y días restantes. Durante los últimos siete días aparece resaltada y, si está vencida, se señala claramente. Las listas M3U no muestran vencimiento porque ese dato no existe en el formato.
- Android amplía el búfer de estabilidad para Wi-Fi variable y conserva inicio rápido; webOS admite listas M3U de hasta 25 MB, procesadas por partes para no bloquear el control remoto.
- Android `versionCode 40`, `versionName 2.35`: `YOS-2.35-XTREAM-ANDROID-APK`. LG `version 3.27.0`: `YOS-3.27-LG-webOS-IPK` y `YOS-3.27-LG-Instalador-Windows`.

## YOS Xtream Android 2.34 y LG 3.26 — reproducción más estable

- Android conserva hasta 90 segundos de búfer, adapta la carga ante cortes cortos y reintenta automáticamente hasta tres veces los errores transitorios de red. Los canales en vivo vuelven al punto en directo al reconectar.
- En webOS, el reproductor prepara la señal antes de iniciar y recupera hasta dos veces una transmisión que permanezca detenida. Si el servidor sigue sin responder, muestra el botón de reintento.
- Android `versionCode 39`, `versionName 2.34`: `YOS-2.34-XTREAM-ANDROID-APK`. LG `version 3.26.0`: `YOS-3.26-LG-webOS-IPK` y `YOS-3.26-LG-Instalador-Windows`.

## YOS Xtream Android 2.33 y LG 3.25 — experiencia de sala adaptable

- Se agrega **Vista**: Compacta, Equilibrada o Grande. El tamaño elegido se guarda en el dispositivo para corregir TV Box con escalado irregular y televisores LG de 55 a 65 pulgadas.
- Android TV ahora traduce de forma uniforme las flechas D-pad físicas a la navegación de YOS. Los cambios entre tarjetas, pestañas y el selector Xtream/M3U mantienen foco visible.
- Android `versionCode 38`, `versionName 2.33`: `YOS-2.33-XTREAM-ANDROID-APK`. LG `version 3.25.0`: `YOS-3.25-LG-webOS-IPK` y `YOS-3.25-LG-Instalador-Windows`.

## YOS Xtream Android 2.32 y LG 3.24 — apariencias adaptables

- Se agregan tres paletas propias —YOS clásico, Océano y Ámbar— con selector grande y manejable con control remoto. La preferencia se guarda localmente en Android y webOS.
- Las paletas cambian acentos de navegación, controles y foco sin cambiar logos ni almacenar datos de la cuenta. YOS conserva su comportamiento de inicio de sesión y no introduce actualizaciones obligatorias.
- Android `versionCode 37`, `versionName 2.32`: `YOS-2.32-XTREAM-ANDROID-APK` para celular y Android TV Box. LG `version 3.24.0`: `YOS-3.24-LG-webOS-IPK` y `YOS-3.24-LG-Instalador-Windows`.

## YOS Xtream Android 2.31 y LG 3.23 — sesión persistente y reconexión

- Android mantiene usuario, contraseña y M3U cifrados con Android Keystore al salir, minimizar o apagar el dispositivo; la sesión solo se borra al pulsar **CERRAR SESIÓN**.
- Al volver a la app, reconecta automáticamente. Si se recupera la red o vuelve a primer plano, intenta reconectar de nuevo sin pedir que se escriban los datos otra vez. webOS mantiene su política de no guardar credenciales.
- Android `versionCode 36`, `versionName 2.31`: `YOS-2.31-XTREAM-ANDROID-APK` para celular y Android TV Box. LG `version 3.23.0`: `YOS-3.23-LG-webOS-IPK` y `YOS-3.23-LG-Instalador-Windows`.

## YOS Xtream Android 2.30 y LG 3.22 — carga M3U sin bloquear la interfaz

- Android descarga y organiza la lista M3U en segundo plano; permite cancelar la carga al cambiar de pantalla y evita dejar la interfaz congelada mientras espera al servidor.
- En webOS, el análisis de listas M3U cede tiempo al control remoto y a la interfaz durante el procesamiento. Se conserva el límite de 10 MB del servicio LG para proteger la memoria del televisor; Android conserva su límite de 50 MB y 20.000 elementos.
- Android `versionCode 35`, `versionName 2.30`: artefacto `YOS-2.30-XTREAM-ANDROID-APK` para celular y Android TV Box. LG `version 3.22.0`: artefactos `YOS-3.22-LG-webOS-IPK` y `YOS-3.22-LG-Instalador-Windows`.

## YOS Xtream Android 2.29 — interfaz premium para TV Box

- Se unifican los estilos del modo TV Box con márgenes seguros, tarjeta de acceso equilibrada, selector de fuente, campos y botones ordenados y mejor contraste.
- La navegación mantiene el foco visible y el diseño ajustable a TV Box de baja y alta resolución. Los estilos del celular quedan separados.
- Android `versionCode 34`, `versionName 2.29`: artefacto `YOS-2.29-XTREAM-ANDROID-APK`.

## YOS Xtream Android 2.28 — selector Xtream/M3U compatible con control remoto

- En TV Box, el foco inicial queda marcado en el selector de fuente; las flechas izquierda/derecha cambian entre Xtream y Lista M3U, y OK/Enter activa la opción enfocada.
- Al cambiar de modo, el foco permanece visible en el selector para que los controles D-pad y mini teclado no pierdan el contexto. En celular se conserva el cambio táctil.
- Android `versionCode 33`, `versionName 2.28`: artefacto `YOS-2.28-XTREAM-ANDROID-APK` para celular y TV Box.

## YOS-Xuper Android 1.6 — menor espera al inicio

- La pantalla de carga de marca deja de bloquear la vista por hasta 25 segundos y se retira como máximo a los 7 segundos si el catálogo de inicio tarda en aparecer.
- Se conserva el logo YOS y la firma de la serie 1.x para actualizar la instalación 1.5 sin borrar sus datos.
- Android `versionCode 43518`, `versionName 4.34.15`; artefacto `YOS-Xuper-1.6-Android.apk` para celular y TV Box.
- El backend YOS Membership se amplió con activación de 30 días en el primer inicio, auditoría, cambios de usuario/clave, expiración y suspensión. El APK Xuper aún requiere conectar la API publicada por HTTPS para aplicar el acceso en el reproductor.

## YOS Membership API 0.2.0 — activación y control administrativo

- La duración de un plan inicia en el primer ingreso válido; el API deja de crear planes con el reloj de 30 días corriendo desde el momento en que el administrador genera la cuenta.
- El panel permite crear cuentas, cambiar usuario y contraseña, editar vencimiento, suspender, ver sesiones activas y revisar accesos correctos/fallidos.
- Implementación en `membership-api`; necesita PostgreSQL y dominio HTTPS antes de conectar las aplicaciones.

## YOS Membership API 0.1.0 — base de cuentas y vigencia

- Se incorpora un servicio backend separado para cuentas YOS, sesiones revocables, consulta de vencimiento y solicitudes de renovación pendientes.
- Las contraseñas YOS se guardan como hash scrypt. Confirmar una renovación suma días solo después de la validación administrativa.
- Es una versión independiente del APK/IPK: los clientes aún no consultan esta API. Requiere configurar PostgreSQL y un dominio HTTPS antes de desplegarla; no se publica una vigencia local ficticia.

## YOS Membership UI 0.2.0 — acceso a Xtream o M3U

- Se añadió una vista de demostración para ingreso YOS, estado del plan, fecha/días de vigencia, renovación pendiente y paso separado hacia Xtream/M3U.
- Se adapta a celular y escritorio/TV; el botón de ejemplo usa información ficticia. No conecta todavía los APK/IPK ni envía datos reales.
- Artefacto de vista: `membership-api/client/index.html`.

## YOS Xtream Android 2.23 — ocultar controles de audio al terminar

- La barra superior del reproductor sigue el temporizador de controles de Media3 y desaparece junto con ellos tras 4 segundos sin interacción.
- Al cerrar el selector de audio, calidad o subtítulos, el reproductor oculta inmediatamente los controles; al tocar la pantalla o usar el control remoto vuelven a mostrarse.
- Android `versionCode 28`, `versionName 2.23`: artefacto `YOS-2.23-XTREAM-ANDROID-APK` para celular y TV Box.

## YOS Xtream Android 2.24 — perfiles en columna

- Las acciones de perfiles guardados se presentan una debajo de otra en celular y TV Box, con botones accesibles sin distribuirlos en dos columnas.
- Conserva el auto ocultado de controles del reproductor introducido en 2.23.
- Android `versionCode 29`, `versionName 2.24`: artefacto `YOS-2.24-XTREAM-ANDROID-APK` para celular y TV Box.

## YOS Xtream Android 2.25 — inicio ordenado y sesión persistente

- Usuario y contraseña aparecen en campos separados, cada etiqueta encima de su campo. Se elimina de la pantalla el bloque “Acceso rápido” de perfiles guardados.
- “Mantener sesión” viene activado por defecto en Android. La cuenta se guarda cifrada con Android Keystore y la app intenta reconectar al abrirse; cerrar sesión borra los datos guardados. Funciona en celular y TV Box Android.
- Android `versionCode 30`, `versionName 2.25`: artefacto `YOS-2.25-XTREAM-ANDROID-APK`.

## YOS Xtream Android 2.26 — listas M3U grandes

- El descargador Android acepta listas de hasta 50 MB y las interpreta por líneas durante la descarga, evitando guardar otra copia de texto completa en memoria.
- Para mantener ágil el catálogo, limita la lista a 20.000 elementos reproducibles. Android `versionCode 31`, `versionName 2.26`: `YOS-2.26-XTREAM-ANDROID-APK`.

## YOS Xtream Android 2.27 — interfaz proporcionada para TV Box

- Los tamaños del modo remoto se adaptan al ancho de pantalla y densidad CSS de la TV Box, evitando botones gigantes y paneles que dominan la pantalla en modelos de resolución baja.
- El catálogo usa una cuadrícula fluida de tarjetas y la navegación superior mantiene desplazamiento horizontal sin apretar el resto de la interfaz. Los estilos de celular permanecen separados.
- Android `versionCode 32`, `versionName 2.27`: `YOS-2.27-XTREAM-ANDROID-APK` para celular y TV Box.

| **2.28** | Celular Android y Android TV Box | `YOS-2.28-XTREAM-ANDROID-APK` | Selector de fuente operable con D-pad/OK y foco inicial visible |

## YOS Xtream LG 3.19 — perfiles más claros en TV

- El panel de perfiles presenta sus acciones en una columna y con botones grandes para evitar el orden cruzado y facilitar la selección con Magic Remote. Usuario y contraseña siguen apilados dentro del formulario de conexión.
- Conserva el ocultado automático del reproductor introducido en 3.18.
- Artefactos: `YOS-3.19-LG-webOS-IPK` y `YOS-3.19-LG-Instalador-Windows`.

## YOS Xtream LG 3.20 — campos de conexión ordenados

- Usuario y contraseña quedan en columna y se elimina el bloque “Acceso rápido”. Conserva el reproductor auto ocultable.
- webOS no guarda credenciales; esta mejora de sesión automática aplica a Android.
- Artefactos: `YOS-3.20-LG-webOS-IPK` y `YOS-3.20-LG-Instalador-Windows`.

## YOS Xtream LG 3.21 — selector M3U visible y controles grandes

- Se corrige el empaquetado webOS: el constructor ahora reconoce la referencia versionada a `tv.css` e incluye `tv-lg.css`, que antes podía quedar fuera del IPK. Se renuevan las referencias de recursos para evitar que la TV use archivos en caché.
- Se agrandan la tarjeta de conexión, el selector Xtream/M3U y la navegación lateral para una LG de 65 pulgadas. El cambio de fuente también responde a OK/Enter del control y muestra cuál modo quedó seleccionado.
- Artefactos: `YOS-3.21-LG-webOS-IPK` y `YOS-3.21-LG-Instalador-Windows`.

## YOS Xtream LG 3.18 — ocultar controles del reproductor

- La barra de cabecera y acciones del reproductor webOS se oculta después de 4 segundos sin interacción; movimiento, clic o teclas del Magic Remote la muestran otra vez.
- Los cambios de pista de audio o subtítulos también ocultan esa barra para dejar despejada la imagen; los controles nativos del video conservan su comportamiento webOS.
- Artefactos: `YOS-3.18-LG-webOS-IPK` y `YOS-3.18-LG-Instalador-Windows`.

## YOS Xtream Android 2.22 y LG 3.17 — agregar lista M3U directa

- La pantalla de conexión ofrece dos modos: Xtream o Lista M3U. En modo M3U se pega el enlace completo; la app lo descarga por sus puentes nativos de Android/webOS y organiza el contenido por secciones.
- Android puede recordar el enlace usando almacenamiento cifrado. webOS mantiene su política de no guardar credenciales ni enlaces sensibles en el televisor.
- Los controles de selección tienen foco amplio para Magic Remote. No se precarga una lista de terceros; el usuario ingresa una fuente autorizada.
- Android `versionCode 27`, `versionName 2.22`: `YOS-2.22-XTREAM-ANDROID-APK`. LG `version 3.17.0`: `YOS-3.17-LG-webOS-IPK` y `YOS-3.17-LG-Instalador-Windows`.

Estas son las tres ediciones principales que vamos a mantener y actualizar por separado:

| Edición | Dispositivo | Instalador en GitHub Actions | Proyecto |
|---|---|---|---|
| **1.1** | Celular Android | `YOS-1.1-CELULAR-APK` | YOS Streaming, listas M3U |
| **2.32** | Celular Android y Android TV Box | `YOS-2.32-XTREAM-ANDROID-APK` | YOS Xtream Android, paletas propias adaptables para móvil y TV |
| **2.31** | Celular Android y Android TV Box | `YOS-2.31-XTREAM-ANDROID-APK` | YOS Xtream Android, sesión cifrada persistente y reconexión automática |
| **2.30** | Celular Android y Android TV Box | `YOS-2.30-XTREAM-ANDROID-APK` | YOS Xtream Android, carga de listas en segundo plano |
| **2.29** | Celular Android y Android TV Box | `YOS-2.29-XTREAM-ANDROID-APK` | YOS Xtream Android, interfaz premium adaptable a TV Box |
| **2.28** | Celular Android y Android TV Box | `YOS-2.28-XTREAM-ANDROID-APK` | YOS Xtream Android, selector manejable con control remoto |
| **2.27** | Celular Android y Android TV Box | `YOS-2.27-XTREAM-ANDROID-APK` | YOS Xtream Android |
| **3.24** | Televisor LG webOS | `YOS-3.24-LG-webOS-IPK` | YOS Xtream para webOS, paletas propias adaptables y selección por control Magic |
| **3.23** | Televisor LG webOS | `YOS-3.23-LG-webOS-IPK` | YOS Xtream para webOS, nueva base de reconexión compatible con la política local de no guardar credenciales |
| **3.22** | Televisor LG webOS | `YOS-3.22-LG-webOS-IPK` | YOS Xtream para webOS, procesamiento M3U gradual para mantener ágil la interfaz |
| **3.21** | Televisor LG webOS | `YOS-3.21-LG-webOS-IPK` | YOS Xtream para webOS, selector M3U reparado y controles grandes para LG de 65 pulgadas |
| **3.15** | Televisor LG webOS | `YOS-3.15-LG-webOS-IPK` | YOS Xtream para webOS |

## Regla de numeración

Cada edición avanza por separado: celular **1.1 → 1.2 → 1.3**, Xtream Android **2.1 → 2.2 → 2.3 → 2.4 → 2.5 → 2.6 → 2.7 → 2.8 → 2.9 → 2.10 → 2.11 → 2.12 → 2.13 → 2.14 → 2.15 → 2.16 → 2.17 → 2.18 → 2.19 → 2.20 → 2.21 → 2.22 → 2.23 → 2.24 → 2.25 → 2.26 → 2.27 → 2.28 → 2.29 → 2.30 → 2.31 → 2.32** y LG webOS **3.1 → 3.2 → 3.3 → 3.4 → 3.5 → 3.6 → 3.7 → 3.8 → 3.9 → 3.10 → 3.11 → 3.12 → 3.13 → 3.14 → 3.15 → 3.16 → 3.17 → 3.18 → 3.19 → 3.20 → 3.21 → 3.22 → 3.23 → 3.24**. Cuando un cambio afecte varias ediciones, incrementaremos la serie de cada una de ellas. Así cada instalador y sus notas de cambios indicarán qué versión recibió la mejora.

## YOS Xtream LG 3.16 — controles grandes para Magic Remote

- Se ampliaron controles, filtros, búsqueda y foco para televisión LG de pantalla grande y navegación desde el sofá.
- Se conservan el paquete webOS `.ipk` y el instalador guiado para Windows.
- Artefactos: `YOS-3.16-LG-webOS-IPK` y `YOS-3.16-LG-Instalador-Windows`.

## YOS Xtream Android 2.19 — celular y TV Box

- Separa la interfaz táctil compacta de celular del modo de control remoto de Android TV/TV Box; tener perfiles de cuenta guardados ya no agranda la interfaz del teléfono.
- Detecta Android TV por Leanback, modo televisión o ausencia de pantalla táctil.
- Mantiene navegación con flechas, OK y CH en TV Box, sin activar el diseño remoto en celulares por usar teclado o controles externos.
- Android `versionCode 24`, `versionName 2.19`. Artefacto: `YOS-2.19-XTREAM-ANDROID-APK`.

## YOS Xtream Android 2.18 — ocultar subtítulos al cambiar pista

- Al escoger Audio o Calidad de video se apaga la pista de subtítulos activa; al abrir Subtítulos se pueden elegir de nuevo, incluido Ninguno.
- Android `versionCode 23`, `versionName 2.18`. Artefacto: `YOS-2.18-XTREAM-ANDROID-APK`.

## YOS Xtream Android 2.17 y LG 3.15 — búsqueda por número de canal

- La búsqueda de TV en vivo acepta el número que entrega el proveedor (`num`, `channel_number`, `number` o `lcn`); si no existe, usa la posición del canal dentro de su categoría. También muestra el número junto a la categoría.
- La búsqueda por texto conserva la búsqueda global progresiva: pinta coincidencias mientras revisa categorías y limita las consultas simultáneas. La carga de secciones y categorías continúa separada, con páginas y caché existentes.
- Android `versionCode 22`, `versionName 2.17`. Artefacto: `YOS-2.17-XTREAM-ANDROID-APK`. LG `version 3.15.0`. Artefactos: `YOS-3.15-LG-webOS-IPK` y `YOS-3.15-LG-Instalador-Windows`.

## YOS Xtream Android 2.16 y LG 3.14 — acceso directo a Buscar

- Se añadió junto al campo una acción grande **BUSCAR CANALES**; al seleccionarla con Magic Remote, el foco pasa al buscador y la sección activa determina si se buscan canales, películas, series o favoritos.
- El botón cambia su texto según la sección abierta y conserva la búsqueda por texto existente; Favoritos sigue a un solo clic en la cabecera.
- Android `versionCode 21`, `versionName 2.16`. Artefacto: `YOS-2.16-XTREAM-ANDROID-APK`. LG `version 3.14.0`. Artefactos: `YOS-3.14-LG-webOS-IPK` y `YOS-3.14-LG-Instalador-Windows`.

## YOS Xtream Android 2.15 y LG 3.13 — icono, búsqueda y canales a mano

- El paquete webOS lleva iconos YOS regenerados desde el logo de alta resolución para que se distingan mejor en el menú del televisor.
- La búsqueda usa una lupa SVG nítida y una etiqueta más clara; Favoritos tiene un botón destacado junto al buscador, además de conservar su pestaña y las estrellas por contenido.
- Al volver a TV en vivo, películas o series, la app restaura la última categoría usada. Si ya está en caché, muestra sus primeros 36 resultados sin volver a descargarla.
- La búsqueda de todo el catálogo va mostrando coincidencias mientras revisa categorías; las llamadas siguen limitadas a dos simultáneas para cuidar la compatibilidad con proveedores.
- Android `versionCode 20`, `versionName 2.15`. Artefacto: `YOS-2.15-XTREAM-ANDROID-APK`. LG `version 3.13.0`. Artefactos: `YOS-3.13-LG-webOS-IPK` y `YOS-3.13-LG-Instalador-Windows`.

## YOS Xtream Android 2.14 y LG 3.12 — salida y reapertura del reproductor

- La app ya no envía toda una categoría al reproductor. Mantiene una cola de hasta 51 elementos alrededor del canal seleccionado para evitar pasar miles de filas y URLs en un Intent.
- Android evita abrir reproductores duplicados mientras se inicia uno y restablece la navegación/foco al regresar incluso si el reproductor se cierra sin datos de progreso.
- Se conserva el cambio de canal dentro de la ventana de la cola; la cola completa vuelve a generarse al abrir otro canal.
- Android `versionCode 19`, `versionName 2.14`. Artefacto: `YOS-2.14-XTREAM-ANDROID-APK`. LG `version 3.12.0`. Artefacto: `YOS-3.12-LG-webOS-IPK`.

## YOS Xtream Android 2.13 y LG 3.6 — categorías más rápidas

- Se recuerda localmente la última categoría usada por proveedor (solo sección e identificador; no se almacenan enlaces de reproducción ni contraseñas) y se precarga como máximo una categoría en tiempo inactivo tras iniciar sesión.
- El catálogo muestra 36 elementos primero y añade grupos conforme se desplaza; los controles remotos conservan el botón **Cargar más**.
- Las tarjetas nuevas se anexan al catálogo sin reconstruir las anteriores; carátulas siguen en carga diferida y baja prioridad.
- Al cargar una categoría se informa el tiempo de respuesta del servidor para ayudar a distinguir demoras del proveedor.
- Android `versionCode 18`, `versionName 2.13`. Artefacto: `YOS-2.13-XTREAM-ANDROID-APK`. LG `version 3.6.0`. Artefacto: `YOS-3.6-LG-webOS-IPK`.

## YOS Xtream Android 2.12 y LG 3.5 — inicio renovado

- Inicio ahora es una portada propia con el logo YOS, accesos a TV, deportes, películas, series y favoritos, más el panel «Visto recientemente».
- Tras iniciar sesión no descarga automáticamente las categorías de TV en vivo. El catálogo se consulta cuando se elige una sección; esto evita trabajo de red innecesario y acelera la entrada.
- El logo superior regresa a Inicio; al tocar la búsqueda desde Inicio se abre la última sección consultada para que los resultados aparezcan en su contexto.
- Android `versionCode 17`, `versionName 2.12`. Artefacto: `YOS-2.12-XTREAM-ANDROID-APK`. LG `version 3.5.0`. Artefacto: `YOS-3.5-LG-webOS-IPK`.

## YOS Home LG 1.0 — panel de accesos para webOS

- Pantalla independiente con atajos a YOS Streaming y YOS Xtream.
- Permite añadir y quitar accesos por ID de aplicaciones webOS; se guardan localmente en el TV.
- Tarjetas grandes y foco visible para el control Magic.
- Es un panel dentro de una app: webOS no permite reemplazar el launcher del sistema ni cambiar la acción del botón Home.
- Artefactos de Actions: `YOS-Home-1.0-LG-webOS-IPK` y `YOS-Home-1.0-LG-Instalador-Windows`.

## YOS Xtream 2.11 y YOS Xtream LG 3.4 — M3U también en webOS

- La edición LG ahora puede descargar listas M3U autorizadas mediante un servicio nativo webOS; el texto se entrega en fragmentos temporales para evitar respuestas Luna demasiado grandes.
- La descarga tiene límite de 10 MB, vence de la memoria temporal en dos minutos y solo permite redirecciones al mismo host; nunca escribe la URL con credenciales en los registros.
- Se corrige el argumento de «recordar cuenta» entre la interfaz compartida y el puente LG.
- Android y LG comparten el flujo de respaldo M3U, búsqueda y filtros; las opciones de Xtream API que no están en M3U siguen dependiendo del proveedor.
- Android `versionCode 16`, `versionName 2.11`. Artefacto: `YOS-2.11-XTREAM-ANDROID-APK`. LG `version 3.4.0`. Artefacto: `YOS-3.4-LG-webOS-IPK`.

## YOS Xtream LG 3.3 — reanudar y recuperar reproducción

- Guarda el progreso de películas y episodios durante la reproducción para que «Visto recientemente» permita continuar en el televisor.
- Al abrir un elemento con progreso, el reproductor webOS busca continuar desde esa posición; el control «Reintentar» permite volver a intentar una señal que falló.
- Actualiza el historial sin mover el foco del Magic Remote mientras el reproductor está abierto.
- Implementado sobre la base YOS; no utiliza los servidores del APK externo que se revisó.

YOS Play sigue siendo un proyecto Android adicional y no forma parte de esta lista de tres instaladores.

## Cómo descargar

Abre la ejecución más reciente que terminó correctamente en [GitHub Actions](https://github.com/suazasti-pixel/YOS-STREAMING-ANDROID/actions). Descarga el artefacto con el nombre de la edición correspondiente y extrae el APK o IPK del ZIP.

## YOS Xtream 2.4 — celular y TV Box

- Nuevo panel de accesos a TV en vivo, películas, series y favoritos; se conserva el logotipo YOS.
- Búsqueda global del tipo de contenido elegido. Recorre categorías con dos solicitudes simultáneas, muestra el avance y tolera categorías que fallen.
- Historial local separado por cuenta para retomar películas y episodios desde la posición guardada; no persiste las URL con credenciales.
- Ficha de película con sinopsis y metadatos de `get_vod_info` cuando el proveedor los ofrece. Si la consulta falla, sigue disponible el botón para reproducir.
- Accesos e historial se adaptan a pantallas táctiles y aumentan de tamaño cuando Android detecta TV Box.
- Android `versionCode 9`, `versionName 2.4`. Artifact de Actions: `YOS-2.4-XTREAM-ANDROID-APK`.

## YOS Xtream 2.5 — series, control remoto y protección parental

- Selector de temporada en series. Cada episodio muestra su avance local o marca **Visto** al alcanzar al menos el 90% de reproducción.
- En TV Box, las flechas se mueven primero dentro de la lista o panel que tiene el foco, reduciendo saltos a controles lejanos. CH+/CH− siguen pasando por los elementos de la lista y por la cola del reproductor.
- Menú en el reproductor para elegir pistas de audio y subtítulos si la señal las incluye.
- Control parental local con PIN de 4 a 8 dígitos. Oculta categorías cuyos nombres indiquen contenido adulto, y permite desbloquearlas solo durante la sesión. La detección depende del nombre asignado por el proveedor.
- La guía muestra la hora de inicio de los programas si el proveedor incluye ese dato.
- Android `versionCode 10`, `versionName 2.5`. Artifact de Actions: `YOS-2.5-XTREAM-ANDROID-APK`.

## YOS Xtream 2.6 — navegación clara para TV Box

- Atrás desde el catálogo lleva el foco a la pestaña actual sin cerrar la sesión. Desde ahí se puede ir con las flechas a Películas, Series o Favoritos; Atrás otra vez sale de la app.
- Al volver del reproductor se recupera el foco de la tarjeta que se estaba reproduciendo, y el botón del reproductor indica **CATÁLOGO**.
- En TV Box, la barra de secciones permanece visible al desplazarse. El modo de control remoto también se activa al detectar flechas en equipos que no informan correctamente el perfil Android TV.
- Atrás en el reproductor vuelve al catálogo; CH+/CH− y los botones de página/anterior/siguiente conservan el cambio de canal.
- Android `versionCode 11`, `versionName 2.6`. Artifact de Actions: `YOS-2.6-XTREAM-ANDROID-APK`.

## YOS Xtream 2.7 — deportes, guía y diagnóstico

- Nueva vista **Deportes** que reúne canales de las categorías deportivas reconocibles del proveedor; se puede filtrar a una categoría deportiva o buscar dentro del conjunto. Cada categoría carga con concurrencia limitada y aprovecha la caché existente.
- La guía solicita hasta ocho entradas de programación, muestra horarios siguientes cuando el proveedor los ofrece y mantiene el canal reproducible si no hay datos EPG.
- Botón de búsqueda por voz en Android con idioma español de Colombia cuando el dispositivo tenga un servicio de reconocimiento de voz.
- Diagnóstico de conexión comprueba autenticación y tiempo de respuesta de categorías, e indica HTTP/HTTPS. No mide ni promete la disponibilidad de cada stream.
- El reproductor permite seleccionar calidad/resolución si la señal ofrece más de una pista de video; conserva selección de audio y subtítulos.
- Android `versionCode 12`, `versionName 2.7`. Artifact de Actions: `YOS-2.7-XTREAM-ANDROID-APK`.

## YOS Xtream 2.8 — carga más ágil de canales y catálogo

- Se cancelan solicitudes de catálogo que quedaron obsoletas al cambiar de sección, categoría, búsqueda o favoritos; así dejan de ocupar los tres espacios de red usados por la app.
- Se mantienen en caché hasta cinco categorías recientes con un límite aproximado de 18.000 elementos, para volver a verlas sin pedirlas otra vez al proveedor.
- El catálogo crea sus tarjetas en un fragmento y las inserta en un solo paso. Las carátulas siguen cargándose de forma diferida y ahora se marcan como de baja prioridad.
- Android `versionCode 13`, `versionName 2.8`. Artifact de Actions: `YOS-2.8-XTREAM-ANDROID-APK`.

## YOS Xtream 2.9 — búsqueda compatible con proveedores sin categorías

- Si el proveedor devuelve HTTP 404 al solicitar las categorías de una sección, la app intenta cargar el catálogo completo de esa sección. Si funciona, reconstruye las categorías con los datos recibidos y filtra en el dispositivo.
- La búsqueda por texto y voz consulta el catálogo local de respaldo; también permite volver a una categoría sin repetir la solicitud de red.
- El respaldo queda en memoria solo para la sesión/cuenta actual y se borra al cerrar sesión o cambiar de cuenta. Si el proveedor rechaza tanto las categorías como el catálogo completo, el mensaje muestra ambos errores.
- Android `versionCode 14`, `versionName 2.9`. Artifact de Actions: `YOS-2.9-XTREAM-ANDROID-APK`.

## YOS Xtream 2.10 — compatibilidad de respaldo M3U

- Si una consulta de API Xtream devuelve HTTP 404, la app intenta descargar una URL `get.php` M3U y organiza los elementos por `group-title` para TV en vivo, películas y series.
- Búsqueda por texto/voz, categorías, favoritos locales y reproducción usan los enlaces directos de la lista. La ficha, EPG, temporadas y vencimiento dependen de API Xtream y no están disponibles en modo M3U.
- El enlace M3U recordado se conserva dentro del almacenamiento cifrado Android. No se guardan los enlaces directos de reproducción en favoritos o historial.
- Android `versionCode 15`, `versionName 2.10`. Artifact de Actions: `YOS-2.10-XTREAM-ANDROID-APK`.

## YOS Streaming LG 1.2 — IPTV-org Mundial y catálogo ágil

- Se preinstala en las fuentes guardadas el enlace IPTV-org Mundial (`index.m3u`) para abrirlo desde **Listas**; la lista ligera local de 100 canales sigue siendo el inicio rápido.
- El análisis M3U se procesa en bloques y actualiza el estado mientras trabaja, manteniendo responsiva la interfaz del televisor. La caché usa la política HTTP del servidor y conserva hasta dos listas recientes durante cinco minutos.
- El instalador Windows fija el IPK de YOS 1.2.0 para no escoger por error otro paquete `.ipk` de la carpeta Descargas.
- Artifact: `YOS-1.2-LG-Instalador-Windows` o `YOS-1.2-LG-webOS-IPK`.

## YOS Streaming LG 1.3 — interfaz ampliada y lista inicial garantizada

- Amplía textos, controles, tarjetas y paneles para verlos desde el sofá en LG webOS.
- Una migración única añade las fuentes predefinidas y abre la selección ligera de 100 canales, preservando las demás listas y favoritos.
- El paquete webOS incluye la M3U ligera como recurso local embebido, evitando fallos de carga por origen `file://`.
- Artifact: `YOS-1.3-LG-Instalador-Windows` o `YOS-1.3-LG-webOS-IPK`.


## YOS Streaming LG 1.4 — IPTV-org Mundial integrada

- Incluye dentro del paquete una instantánea local del M3U completo de IPTV-org (11.399 entradas, descargado el 3 de noviembre de 2026).
- La lista mundial queda preinstalada en **Listas** y se puede abrir sin volver a descargar el M3U. La reproducción de cada emisión sigue requiriendo Internet y depende del estado del canal.
- Conserva como inicio rápido la selección ligera YOS de 100 canales; así la app no necesita analizar el catálogo mundial para mostrar canales al abrir.
- Actualiza el identificador de caché y usa una migración de fuentes de 1.4 para preservar listas existentes, agregar las predefinidas y abrir la lista ligera una vez.
- Artifact: `YOS-1.4-LG-Instalador-Windows` o `YOS-1.4-LG-webOS-IPK`.


## YOS Streaming LG 1.5 — interfaz legible a distancia

- Aumenta nuevamente tamaño de navegación, filtros, controles, opciones de listas, tarjetas y canales para uso desde el sofá.
- Fuerza el perfil de TV en el paquete webOS y carga su hoja de estilos al final para que el tamaño no dependa del User-Agent ni del orden de estilos base.
- Mantiene la instantánea IPTV-org integrada y la lista ligera de 100 canales como inicio rápido.
- Artifact: `YOS-1.5-LG-Instalador-Windows` o `YOS-1.5-LG-webOS-IPK`.


## YOS Streaming LG 1.6 — optimizada para LG 65″ 2020

- Amplía otro nivel la escala del logo, las secciones, filtros, botones, tarjetas de canales y controles de listas para lectura a distancia en televisor grande.
- Mantiene el modo TV aplicado directamente al paquete webOS, la lista completa IPTV-org integrada y el inicio rápido con la selección ligera de 100 canales.
- Artifact: `YOS-1.6-LG-Instalador-Windows` o `YOS-1.6-LG-webOS-IPK`.


## YOS Streaming LG 1.7 — lista mundial visible y control Magic

- La lista IPTV-org Mundial se muestra primero en **Listas** y queda como lista activa al actualizar; se conserva YOS 100 como alternativa ligera.
- La lista mundial se sirve desde el M3U integrado en el IPK y no necesita una descarga inicial desde Internet.
- Corrige el foco del control remoto dentro de diálogos: las flechas recorren controles visibles del diálogo, con indicador de foco persistente; las flechas arriba/abajo recorren canales.
- El paquete webOS activa el perfil TV y enfoca **TV en vivo** al iniciar.
- Artifact: `YOS-1.7-LG-Instalador-Windows` o `YOS-1.7-LG-webOS-IPK`.


## YOS Streaming LG 1.8 — IPTV-org como única lista inicial

- Integra la instantánea de `https://iptv-org.github.io/iptv/index.m3u` en el paquete webOS y la abre al iniciar; no requiere descargar el M3U por red.
- Elimina YOS 100 como lista predeterminada. Las listas personales guardadas se conservan.
- Sustituye la barra lateral fija por una barra superior horizontal; el contenido reserva su espacio y evita superposiciones.
- Mantiene la navegación del Magic Remote con foco visible y las flechas entre controles.
- Artifact: `YOS-1.8-LG-Instalador-Windows` o `YOS-1.8-LG-webOS-IPK`.
