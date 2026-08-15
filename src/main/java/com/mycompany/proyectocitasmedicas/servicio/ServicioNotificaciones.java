package com.mycompany.proyectocitasmedicas.servicio;

import com.mycompany.proyectocitasmedicas.datos.RepositorioNotificaciones;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.Notificacion;
import com.mycompany.proyectocitasmedicas.modelo.Preferencias;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.util.Formatos;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Genera y administra los avisos del paciente.
 *
 * <p>No hay servidor que empuje notificaciones: se derivan del estado real de
 * las citas cada vez que el paciente entra o refresca. La clave unica de cada
 * aviso evita que se repita.</p>
 */
public class ServicioNotificaciones {

    private final RepositorioNotificaciones repositorio;

    public ServicioNotificaciones(RepositorioNotificaciones repositorio) {
        this.repositorio = repositorio;
    }

    public List<Notificacion> listar(Usuario paciente) {
        return repositorio.listar(paciente);
    }

    public int contarSinLeer(Usuario paciente) {
        return repositorio.contarSinLeer(paciente);
    }

    public void marcarLeida(Notificacion aviso) {
        repositorio.marcarLeida(aviso.getId());
        aviso.marcarLeida();
    }

    public void marcarTodasLeidas(Usuario paciente) {
        repositorio.marcarTodasLeidas(paciente);
    }

    public void borrarTodas(Usuario paciente) {
        repositorio.borrarTodas(paciente);
    }

    /** Aviso de bienvenida, una sola vez por cuenta. */
    public void darLaBienvenida(Usuario paciente) {
        repositorio.crearSiEsNueva(paciente, Notificacion.Tipo.BIENVENIDA,
                "Bienvenido a MediCita",
                "Completa tu ficha medica desde tu perfil para que el consultorio te atienda mejor.",
                null, "BIENVENIDA:" + paciente.getCorreo().toLowerCase());
    }

    /**
     * Revisa las citas del paciente y crea los avisos que correspondan segun
     * sus preferencias.
     *
     * @return cuantos avisos nuevos se generaron
     */
    public int generar(Usuario paciente, List<Cita> citas, Preferencias preferencias) {
        int nuevos = 0;
        for (Cita cita : citas) {
            if (cita.getEstado().esActiva() && cita.esFutura()) {
                nuevos += generarParaCitaProxima(paciente, cita, preferencias);
            } else if (cita.getEstado() == EstadoCita.ATENDIDA && !cita.estaCalificada()
                    && preferencias.isAvisarPorCalificar()) {
                nuevos += crear(paciente, Notificacion.Tipo.POR_CALIFICAR,
                        "Califica tu consulta",
                        "¿Como te fue con " + cita.getDoctor().getNombre() + " el "
                                + Formatos.fechaLarga(cita.getFecha()) + "? Tu opinion ayuda a otros pacientes.",
                        cita.getFolio(), "POR_CALIFICAR:" + cita.getFolio());
            }
        }
        return nuevos;
    }

    private int generarParaCitaProxima(Usuario paciente, Cita cita, Preferencias preferencias) {
        int nuevos = 0;

        // Recordatorio: solo cuando la cita ya entro en la ventana elegida.
        if (preferencias.isRecordatoriosActivos()) {
            long horasQueFaltan = Duration.between(LocalDateTime.now(), cita.getFechaHora()).toHours();
            if (horasQueFaltan <= preferencias.getHorasAnticipacion()) {
                nuevos += crear(paciente, Notificacion.Tipo.RECORDATORIO,
                        "Tu cita se acerca",
                        "Tienes cita con " + cita.getDoctor().getNombre() + " "
                                + cita.getCuentaRegresiva() + ", en " + cita.getDoctor().getConsultorio() + ".",
                        cita.getFolio(), "RECORDATORIO:" + cita.getFolio());
            }
        }

        if (cita.getEstado() == EstadoCita.PENDIENTE && preferencias.isAvisarPorConfirmar()) {
            nuevos += crear(paciente, Notificacion.Tipo.POR_CONFIRMAR,
                    "Confirma tu asistencia",
                    "Tu cita del " + Formatos.fechaLarga(cita.getFecha()) + " con "
                            + cita.getDoctor().getNombre() + " sigue pendiente de confirmacion.",
                    cita.getFolio(), "POR_CONFIRMAR:" + cita.getFolio());
        }
        return nuevos;
    }

    /** Avisa que una cita quedo cancelada y retira los avisos que ya no aplican. */
    public void avisarCancelacion(Usuario paciente, Cita cita) {
        repositorio.borrarPorClave(paciente, "RECORDATORIO:" + cita.getFolio());
        repositorio.borrarPorClave(paciente, "POR_CONFIRMAR:" + cita.getFolio());
        crear(paciente, Notificacion.Tipo.CANCELACION,
                "Cita cancelada",
                "Cancelaste tu cita " + cita.getFolio() + " con " + cita.getDoctor().getNombre()
                        + " del " + Formatos.fechaLarga(cita.getFecha()) + ".",
                cita.getFolio(), "CANCELACION:" + cita.getFolio());
    }

    /** Al confirmar, el aviso de "confirma tu asistencia" pierde sentido. */
    public void retirarPendienteDeConfirmar(Usuario paciente, Cita cita) {
        repositorio.borrarPorClave(paciente, "POR_CONFIRMAR:" + cita.getFolio());
    }

    /** Al calificar, el aviso de "califica tu consulta" pierde sentido. */
    public void retirarPendienteDeCalificar(Usuario paciente, Cita cita) {
        repositorio.borrarPorClave(paciente, "POR_CALIFICAR:" + cita.getFolio());
    }

    private int crear(Usuario paciente, Notificacion.Tipo tipo, String titulo, String mensaje,
                      String folio, String clave) {
        return repositorio.crearSiEsNueva(paciente, tipo, titulo, mensaje, folio, clave) ? 1 : 0;
    }
}
