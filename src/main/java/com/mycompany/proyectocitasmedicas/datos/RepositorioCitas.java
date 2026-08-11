package com.mycompany.proyectocitasmedicas.datos;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Almacen de citas en memoria. Genera los folios y responde las consultas que
 * necesitan las pantallas.
 */
public class RepositorioCitas {

    private final List<Cita> citas = new ArrayList<>();
    private int consecutivo = 0;

    /** Folios con formato CITA-0001. */
    public String siguienteFolio() {
        consecutivo++;
        return String.format("CITA-%04d", consecutivo);
    }

    public void guardar(Cita cita) {
        citas.add(cita);
    }

    public Optional<Cita> buscarPorFolio(String folio) {
        return citas.stream().filter(c -> c.getFolio().equals(folio)).findFirst();
    }

    /** Citas de un paciente, de la mas proxima a la mas lejana. */
    public List<Cita> listarPorPaciente(Usuario paciente) {
        List<Cita> resultado = new ArrayList<>();
        for (Cita cita : citas) {
            if (cita.getPaciente().getCorreo().equalsIgnoreCase(paciente.getCorreo())) {
                resultado.add(cita);
            }
        }
        resultado.sort(Comparator.comparing(Cita::getFechaHora));
        return resultado;
    }

    /**
     * Indica si el medico ya tiene una cita activa en ese horario.
     *
     * @param folioIgnorado folio que no cuenta como conflicto, para poder
     *                      reagendar una cita sobre si misma
     */
    public boolean horarioOcupado(Doctor doctor, LocalDate fecha, LocalTime hora, String folioIgnorado) {
        for (Cita cita : citas) {
            if (folioIgnorado != null && cita.getFolio().equals(folioIgnorado)) {
                continue;
            }
            if (cita.getEstado().esActiva()
                    && cita.getDoctor().getId().equals(doctor.getId())
                    && cita.getFecha().equals(fecha)
                    && cita.getHora().equals(hora)) {
                return true;
            }
        }
        return false;
    }
}
