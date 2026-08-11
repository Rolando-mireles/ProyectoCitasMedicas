package com.mycompany.proyectocitasmedicas.modelo;

import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

/**
 * Medico disponible para agendar citas.
 */
public class Doctor {

    private final String id;
    private final String nombre;
    private final String especialidad;
    private final String consultorio;
    private final List<LocalTime> horarios;

    public Doctor(String id, String nombre, String especialidad, String consultorio, List<LocalTime> horarios) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.consultorio = consultorio;
        this.horarios = List.copyOf(horarios);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public String getConsultorio() {
        return consultorio;
    }

    /** Horarios en los que este medico atiende, en orden ascendente. */
    public List<LocalTime> getHorarios() {
        return Collections.unmodifiableList(horarios);
    }

    /** Iniciales para el avatar circular. Ignora el prefijo "Dr." o "Dra.". */
    public String getIniciales() {
        String limpio = nombre.replaceAll("(?i)^dra?\\.?\\s*", "").trim();
        String[] partes = limpio.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < partes.length && sb.length() < 2; i++) {
            if (!partes[i].isBlank()) {
                sb.append(Character.toUpperCase(partes[i].charAt(0)));
            }
        }
        return sb.length() == 0 ? "DR" : sb.toString();
    }

    /** Texto sobre el que se filtra en el buscador. */
    public String getTextoBusqueda() {
        return (nombre + " " + especialidad + " " + consultorio).toLowerCase();
    }

    @Override
    public String toString() {
        return nombre + " - " + especialidad;
    }
}
