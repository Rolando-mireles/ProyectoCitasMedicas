package com.mycompany.proyectocitasmedicas.modelo;

import java.time.DayOfWeek;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Medico del cuadro basico, con su agenda semanal y su reputacion.
 */
public class Doctor {

    private final String id;
    private final String nombre;
    private final String especialidad;
    private final String consultorio;
    private final String cedula;
    private final int aniosExperiencia;
    private final double costoConsulta;
    private final String biografia;

    /** Dias de la semana en los que atiende, con las horas de cada uno. */
    private final AgendaSemanal agenda;

    private final double calificacionPromedio;
    private final int totalResenas;

    public Doctor(String id, String nombre, String especialidad, String consultorio, String cedula,
                  int aniosExperiencia, double costoConsulta, String biografia, AgendaSemanal agenda,
                  double calificacionPromedio, int totalResenas) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.consultorio = consultorio;
        this.cedula = cedula;
        this.aniosExperiencia = aniosExperiencia;
        this.costoConsulta = costoConsulta;
        this.biografia = biografia;
        this.agenda = agenda;
        this.calificacionPromedio = calificacionPromedio;
        this.totalResenas = totalResenas;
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

    public String getCedula() {
        return cedula;
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public double getCostoConsulta() {
        return costoConsulta;
    }

    public String getBiografia() {
        return biografia;
    }

    public AgendaSemanal getAgenda() {
        return agenda;
    }

    public double getCalificacionPromedio() {
        return calificacionPromedio;
    }

    public int getTotalResenas() {
        return totalResenas;
    }

    public boolean tieneResenas() {
        return totalResenas > 0;
    }

    public boolean atiende(DayOfWeek dia) {
        return agenda.atiende(dia);
    }

    /** Horas de atencion de ese dia, vacio si el medico no trabaja ese dia. */
    public List<java.time.LocalTime> horariosDe(DayOfWeek dia) {
        return agenda.horariosDe(dia);
    }

    public Set<DayOfWeek> getDiasQueAtiende() {
        return agenda.getDias();
    }

    /** Iniciales para el avatar circular. Ignora el prefijo "Dr." o "Dra.". */
    public String getIniciales() {
        String limpio = sinTratamiento();
        String[] partes = limpio.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < partes.length && sb.length() < 2; i++) {
            if (!partes[i].isBlank()) {
                sb.append(Character.toUpperCase(partes[i].charAt(0)));
            }
        }
        return sb.length() == 0 ? "DR" : sb.toString();
    }

    private String sinTratamiento() {
        return nombre.replaceAll("(?i)^dra?\\.?\\s*", "").trim();
    }

    /** Texto sobre el que se filtra en el buscador. */
    public String getTextoBusqueda() {
        return (nombre + " " + especialidad + " " + consultorio).toLowerCase();
    }

    @Override
    public String toString() {
        return nombre + " - " + especialidad;
    }

    /**
     * Horario semanal de un medico. Se separa del Doctor porque la logica de
     * "que dias y a que horas atiende" se consulta mucho y por si sola.
     */
    public static final class AgendaSemanal {

        private final java.util.Map<DayOfWeek, List<java.time.LocalTime>> porDia;

        public AgendaSemanal(java.util.Map<DayOfWeek, List<java.time.LocalTime>> porDia) {
            java.util.Map<DayOfWeek, List<java.time.LocalTime>> copia = new java.util.EnumMap<>(DayOfWeek.class);
            porDia.forEach((dia, horas) -> {
                List<java.time.LocalTime> ordenadas = new java.util.ArrayList<>(horas);
                Collections.sort(ordenadas);
                copia.put(dia, Collections.unmodifiableList(ordenadas));
            });
            this.porDia = Collections.unmodifiableMap(copia);
        }

        public boolean atiende(DayOfWeek dia) {
            List<java.time.LocalTime> horas = porDia.get(dia);
            return horas != null && !horas.isEmpty();
        }

        public List<java.time.LocalTime> horariosDe(DayOfWeek dia) {
            return porDia.getOrDefault(dia, List.of());
        }

        public Set<DayOfWeek> getDias() {
            Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);
            porDia.forEach((dia, horas) -> {
                if (!horas.isEmpty()) {
                    dias.add(dia);
                }
            });
            return dias;
        }

        /** Ejemplo: "Lun, Mie, Vie". Vacio si no tiene agenda cargada. */
        public String resumenDias() {
            StringBuilder sb = new StringBuilder();
            for (DayOfWeek dia : DayOfWeek.values()) {
                if (atiende(dia)) {
                    if (sb.length() > 0) {
                        sb.append(", ");
                    }
                    String corto = dia.getDisplayName(java.time.format.TextStyle.SHORT,
                            java.util.Locale.forLanguageTag("es-MX"));
                    sb.append(Character.toUpperCase(corto.charAt(0)))
                      .append(corto.substring(1).replace(".", ""));
                }
            }
            return sb.toString();
        }
    }
}
