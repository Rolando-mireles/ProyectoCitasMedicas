# MediCita — Sistema de Citas Médicas (Equipo 7)

Aplicación de escritorio en JavaFX para que un paciente busque médicos, agende
citas y las administre.

## Cómo ejecutar

```bash
mvn clean javafx:run
```

Requiere JDK 21 o superior. Cuenta de prueba: `lidia@gmail.com` / `123456`
(también existe `said@gmail.com` / `123456`), o crea una desde **Crear cuenta**.

## Arquitectura

El proyecto está separado en capas: cada una solo conoce a la de abajo, así que
se puede cambiar la interfaz sin tocar las reglas del negocio, o cambiar el
almacenamiento sin tocar las pantallas.

```
com.mycompany.proyectocitasmedicas
├── App                 Punto de entrada. Solo levanta la ventana.
├── modelo/             Datos puros, sin lógica de interfaz.
│   ├── Usuario         Paciente registrado.
│   ├── Doctor          Médico y sus horarios de atención.
│   ├── Cita            Cita de un paciente con un médico.
│   └── EstadoCita      PENDIENTE / CONFIRMADA / CANCELADA / ATENDIDA.
├── datos/              Almacenamiento (hoy en memoria, mañana una BD).
│   ├── RepositorioUsuarios
│   ├── RepositorioDoctores
│   └── RepositorioCitas
├── servicio/           Reglas de negocio y validaciones.
│   ├── ServicioAutenticacion   Registro e inicio de sesión.
│   ├── ServicioCitas           Agendar, reagendar, cancelar, disponibilidad.
│   ├── ValidacionException     Error con mensaje listo para el usuario.
│   └── Servicios               Arma repositorios y servicios en un solo lugar.
├── navegacion/         Infraestructura compartida por todas las pantallas.
│   ├── Vista           Catálogo de pantallas y su archivo FXML.
│   ├── Navegador       Cambia de pantalla y mantiene el historial.
│   ├── Sesión          Usuario logueado + borrador de la cita en curso.
│   └── ControladorBase Base de los controladores: barra inferior, mensajes.
├── controlador/        Un controlador por pantalla FXML.
├── componentes/        Nodos reutilizables (TarjetaCita, TarjetaDoctor).
└── util/               Validaciones, Formatos de fecha/hora y Diálogos.
```

Los recursos viven en `src/main/resources/com/mycompany/proyectocitasmedicas/`:

- `vistas/*.fxml` — una plantilla por pantalla.
- `css/estilos.css` — hoja de estilos única. La paleta se declara en `.root`,
  el resto de las reglas la reutiliza.

## Flujo de pantallas

```
Login ──► Inicio ──┬─► Buscar médico ─► Seleccionar fecha ─► Confirmar cita ─┐
  ▲                │                                                         │
  │                ├─► Mis citas ◄───────────────────────────────────────────┘
  │                │        │
  │                │        └─► Detalle de cita ─┬─► Reagendar (vuelve al calendario)
  │                │                             └─► Cancelar / Confirmar
  │                └─► Perfil ─► Cerrar sesión ──┘
  └── Registro
```

La barra inferior (Inicio · Mis citas · Perfil) está disponible en todas las
pantallas posteriores al login.

## Reglas implementadas

- El correo debe ser de un dominio permitido; el teléfono, 10 dígitos.
- La contraseña necesita al menos 6 caracteres y debe coincidir con su
  confirmación.
- No se puede agendar en una fecha u hora que ya pasó.
- Un médico no puede tener dos citas activas en el mismo horario; los horarios
  ocupados no aparecen en el calendario.
- Solo las citas pendientes o confirmadas se pueden reagendar o cancelar.
- Al reagendar, la cita vuelve a estado pendiente.
