# MediCita — Sistema de Citas Médicas (Equipo 7)

Aplicación de escritorio en JavaFX para que un paciente busque especialistas,
agende citas, las administre y consulte su expediente.

## Cómo ejecutar

```bash
mvn clean javafx:run
```

Requiere JDK 21 o superior.

**Cuenta de demostración:** `lidia@gmail.com` / `medicita1` (el botón *Llenar
automáticamente* del login la escribe por ti). También existe
`said@gmail.com` / `medicita1`, o puedes crear la tuya desde *Regístrate*.

## Pruebas

```bash
mvn clean test
```

18 pruebas con JUnit 5, una por cada caso de la matriz del Plan de Pruebas v1.0.
Viven en `src/test/java/.../pruebas/`, una clase por módulo:

| Clase | Casos | Módulo |
|---|---|---|
| `Modulo1AutenticacionTest` | CasoAut1–5 | Autenticación y registro |
| `Modulo2CatalogoMedicosTest` | CasoBus1–4 | Búsqueda y catálogo |
| `Modulo3AgendamientoTest` | CasoAge1–3 | Agendamiento y notificaciones |
| `Modulo4GestionCitasTest` | CasoGes1–3 | Gestión de citas |
| `Modulo5PerfilHistorialTest` | CasoHist1–3 | Perfil e historial clínico |

Cada prueba abre **su propio archivo SQLite** en una carpeta temporal
(`@TempDir`), así que ninguna depende del orden ni ensucia a las demás, y
`medicita.db` nunca se toca. Varias cierran y reabren la base a media prueba
(`reiniciarAplicacion()`) para comprobar que el dato de verdad se persistió y no
solo quedó en memoria.

Las pruebas cubren los tres niveles del plan: **unitario** (validaciones de
correo, teléfono y contraseña), **integración y persistencia** (servicio →
repositorio → SQLite, verificando tras reiniciar) y las **reglas de la interfaz**
que son verificables sin abrir ventanas (estados, mensajes de error, orden de
los listados). La navegación entre escenas y el render de los controles JavaFX
no se automatizan aquí; ésos se validan ejecutando la aplicación.

### Diferencias entre el plan y el sistema

Tres casos de la matriz describen roles o pantallas que esta versión no tiene.
Se probó la regla equivalente en la capa donde sí existe:

- **CasoBus4** (gestión del catálogo): no hay pantalla de administrador. El
  catálogo lo siembra `ConexionBD`; la prueba actualiza un médico en la base y
  verifica que el cambio se refleje en las búsquedas y sobreviva al reinicio.
- **CasoAge3** (aprobar/rechazar por recepcionista): no existe el rol de
  recepcionista. Las transiciones de estado son las mismas —`confirmar()`
  aprueba y `cancelar()` rechaza—, y la prueba verifica ambas más la
  notificación al paciente.
- **CasoHist2** (registrar diagnóstico por el médico): no hay pantalla de
  médico. El campo `notas_medico` sí existe en la cita; la prueba lo captura,
  reinicia y comprueba que quedó ligado a esa cita y visible en el historial.

Además, el mensaje de correo inválido dice *"Ingresa un correo válido (gmail,
outlook, hotmail, yahoo o institucional)"* en lugar del texto literal del plan.
La prueba verifica que se rechace y que el mensaje hable del correo, no la
redacción exacta.

## Arquitectura

El proyecto está separado en capas: cada una solo conoce a la de abajo, así que
se puede cambiar la interfaz sin tocar las reglas del negocio, o cambiar el
almacenamiento sin tocar las pantallas.

```
com.mycompany.proyectocitasmedicas
├── App                 Punto de entrada. Solo levanta la ventana.
├── modelo/             Datos puros, sin lógica de interfaz.
│   ├── Usuario         Paciente registrado.
│   ├── Doctor          Médico, su ficha profesional y su AgendaSemanal.
│   ├── Cita            Cita, su costo y su cuenta regresiva.
│   ├── EstadoCita      PENDIENTE / CONFIRMADA / CANCELADA / ATENDIDA.
│   ├── TipoConsulta    Primera vez / Seguimiento / Urgencia, con su tarifa.
│   └── MovimientoCita  Una línea de la bitácora de una cita.
├── datos/              Acceso a SQLite.
│   ├── ConexionBD              Abre el archivo, migra el esquema y siembra.
│   ├── AccesoDatosException    Falla de SQL (no verificada).
│   ├── RepositorioUsuarios
│   ├── RepositorioDoctores
│   └── RepositorioCitas
├── servicio/           Reglas de negocio y validaciones.
│   ├── ServicioAutenticacion   Registro, login, edición de cuenta.
│   ├── ServicioCitas           Agendar, reagendar, cancelar, calificar.
│   ├── ValidacionException     Error con mensaje listo para el usuario.
│   └── Servicios               Arma la BD, los repositorios y los servicios.
├── navegacion/         Infraestructura compartida por las pantallas.
│   ├── Vista           Catálogo de pantallas y su archivo FXML.
│   ├── Navegador       Cambia de pantalla, historial, transiciones, avisos.
│   ├── Sesión          Usuario logueado + borrador de la cita en curso.
│   └── ControladorBase Base de los controladores: navegación y mensajes.
├── controlador/        Un controlador por pantalla FXML.
├── componentes/        Nodos reutilizables, usables desde FXML.
│   ├── Icono           Iconos SVG de línea, coloreables por CSS.
│   ├── Avatar          Círculo de iniciales con color derivado del nombre.
│   ├── Estrellas       Calificación, en modo lectura o selección.
│   ├── Aviso           Notificación flotante que se va sola.
│   ├── TarjetaCita
│   └── TarjetaDoctor
└── util/               Validaciones, Formatos, Diálogos y Seguridad.
```

Los recursos viven en `src/main/resources/com/mycompany/proyectocitasmedicas/`:

- `vistas/*.fxml` — una plantilla por pantalla, más `barra_inferior.fxml` que
  las demás insertan con `<fx:include>` en lugar de repetirla.
- `css/estilos.css` — hoja única. La paleta y la tipografía se declaran en
  `.root` y el resto de las reglas las reutiliza, así que puedes recolorear
  toda la app cambiando unos cuantos valores.

## Flujo de pantallas

Son 20 pantallas agrupadas en cinco bloques.

```
Acceso
  Login ─┬─► Registro
         └─► Recuperar contraseña

Principal
  Inicio ─► Notificaciones (campana con contador de avisos sin leer)

Agendado (3 pasos)
  Especialidades ─► Buscar médico ─► Ficha del médico
                                        └─► Elegir fecha y hora ─► Confirmar

Citas
  Mis citas ─► Detalle ─┬─► Reagendar (vuelve al calendario)
                        ├─► Cancelar / Confirmar
                        └─► Calificar
  Historial ─► Calificar

Cuenta
  Perfil ─┬─► Editar perfil
          ├─► Mi ficha médica
          ├─► Configuración
          ├─► Ayuda
          ├─► Acerca de
          └─► Cerrar sesión
```

La barra inferior (Inicio · Mis citas · Historial · Perfil) está en todas las
pantallas posteriores al login.

## Notificaciones

No hay servidor que empuje avisos: se derivan del estado real de las citas al
iniciar sesión y al agendar. Cada aviso lleva una clave única (por ejemplo
`RECORDATORIO:CITA-0007`) en una columna `UNIQUE`, así que insertarlo dos veces
no lo duplica.

Se generan cuatro tipos: **recordatorio** cuando la cita entra en la ventana de
anticipación que el paciente eligió, **por confirmar** mientras siga pendiente,
**por calificar** cuando una consulta se atendió sin nota, y **cancelación**
cuando el paciente cancela. Al confirmar, calificar o cancelar, los avisos que
dejan de aplicar se retiran solos.

Todo esto se puede apagar desde Configuración.

## Base de datos

Los datos se guardan en **SQLite** (`org.xerial:sqlite-jdbc`). El archivo
`medicita.db` se crea solo la primera vez, junto al `pom.xml`, y se puede abrir
con cualquier visor de SQLite. Está en `.gitignore`.

Para usar otro archivo (por ejemplo en pruebas):

```bash
mvn javafx:run -Dmedicita.db=C:/ruta/otra.db
```

| Tabla | Contenido |
|---|---|
| `usuarios` | Pacientes. Clave primaria: `correo`. |
| `doctores` | Catálogo con cédula, experiencia, tarifa y semblanza. |
| `horarios_doctor` | Hora y día de la semana que atiende cada médico. |
| `citas` | Citas, con tipo, notas del médico y calificación. |
| `movimientos_cita` | Bitácora: qué le pasó a cada cita y cuándo. |
| `ficha_medica` | Tipo de sangre, alergias, padecimientos y contacto de emergencia. |
| `notificaciones` | Avisos del paciente, con clave única para no duplicarlos. |
| `preferencias` | Qué avisos quiere recibir y con cuánta anticipación. |

**Migraciones versionadas.** `ConexionBD` guarda la versión del esquema en
`PRAGMA user_version` y aplica los pasos que falten al abrir. Subir de versión
no borra datos: las columnas nuevas se agregan con `ALTER TABLE` y los médicos
se actualizan en su lugar conservando su `id`, para no romper las citas que los
referencian. Si borras `medicita.db`, la app lo recrea desde cero.

Las fechas se guardan como texto ISO (`yyyy-MM-dd` y `HH:mm`) porque SQLite no
tiene tipo fecha; con ese formato el orden alfabético coincide con el
cronológico, así que `ORDER BY fecha, hora` funciona directamente.

Las tres citas de muestra pertenecen únicamente a `lidia@gmail.com` y se
insertan en la siembra inicial. **Una cuenta que registres tú empieza vacía.**

## Seguridad

Las contraseñas **no se guardan**: se derivan con PBKDF2-HMAC-SHA256, 120 000
iteraciones y una sal aleatoria por usuario, en el formato
`pbkdf2$iteraciones$sal$hash`. La comparación es de tiempo constante. Las
cuentas creadas antes de que existiera el hasheo siguen funcionando: se
rehashean solas la primera vez que inician sesión correctamente.

## Reglas implementadas

**Cuenta**
- Correo de un dominio permitido; teléfono de 10 dígitos; nombre solo con letras.
- Contraseña de 6+ caracteres con al menos una letra y un número, con medidor
  de seguridad en el registro.
- El correo identifica la cuenta y no se puede cambiar.
- Quien olvida su contraseña la restablece verificando el teléfono que
  registró. Si el correo no existe o el teléfono no coincide se responde lo
  mismo, para que nadie pueda usar esa pantalla para averiguar qué correos
  están dados de alta.
- La ficha médica es opcional y se puede llenar poco a poco, pero si se captura
  un contacto de emergencia deben ir nombre y teléfono juntos.

**Agenda**
- Cada médico atiende ciertos días de la semana y ciertas horas; el calendario
  deshabilita los días sin cupo y subraya los que sí lo tienen.
- No se puede agendar en el pasado ni con menos de 1 hora de anticipación.
- Un médico no puede tener dos citas activas en el mismo horario.
- Un paciente no puede tener dos citas a la misma hora, aunque sean con
  médicos distintos.
- Máximo 5 citas activas por paciente.
- El costo depende de la tarifa del médico y del tipo de consulta
  (seguimiento 0.7×, primera vez 1×, urgencia 1.5×).

**Ciclo de vida**
- Solo las citas pendientes o confirmadas se pueden reagendar o cancelar.
- Al reagendar, la cita vuelve a estado pendiente.
- Las citas cuya hora ya pasó se marcan como atendidas al iniciar sesión.
- Una consulta atendida se puede calificar de 1 a 5 estrellas, una sola vez;
  el promedio del médico sale de esas calificaciones.
- Cada cambio queda anotado en la bitácora de la cita.

Todo lo anterior se persiste: registros, citas, reagendados, cancelaciones,
confirmaciones y calificaciones sobreviven al cierre de la aplicación.
