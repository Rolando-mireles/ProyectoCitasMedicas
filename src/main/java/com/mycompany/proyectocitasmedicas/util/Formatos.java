package com.mycompany.proyectocitasmedicas.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Formatos de fecha, hora y dinero en espanol, centralizados para que todas las
 * pantallas muestren los datos igual.
 */
public final class Formatos {

    public static final Locale ES_MX = Locale.forLanguageTag("es-MX");

    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd MMM yyyy", ES_MX);
    private static final DateTimeFormatter FECHA_LARGA = DateTimeFormatter.ofPattern("d 'de' MMMM yyyy", ES_MX);
    private static final DateTimeFormatter FECHA_CON_DIA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ES_MX);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("h:mm a", ES_MX);
    private static final DateTimeFormatter MOMENTO = DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm a", ES_MX);

    private Formatos() {
    }

    /** Ejemplo: "11 jul 2026". */
    public static String fechaCorta(LocalDate fecha) {
        return fecha == null ? "" : FECHA_CORTA.format(fecha);
    }

    /** Ejemplo: "11 de julio 2026". */
    public static String fechaLarga(LocalDate fecha) {
        return fecha == null ? "" : FECHA_LARGA.format(fecha);
    }

    /** Ejemplo: "Sabado 11 de julio". */
    public static String fechaConDia(LocalDate fecha) {
        return fecha == null ? "" : capitalizar(FECHA_CON_DIA.format(fecha));
    }

    /** Ejemplo: "11:00 a.m.". */
    public static String hora(LocalTime hora) {
        return hora == null ? "" : HORA.format(hora).toLowerCase(ES_MX);
    }

    /** Ejemplo: "11 jul 2026  ·  11:00 a.m.". */
    public static String fechaYHora(LocalDate fecha, LocalTime hora) {
        return fechaCorta(fecha) + "  ·  " + hora(hora);
    }

    /** Ejemplo: "11 jul 2026, 11:00 a.m.", para la bitacora. */
    public static String momento(LocalDateTime momento) {
        return momento == null ? "" : MOMENTO.format(momento).toLowerCase(ES_MX);
    }

    /** Ejemplo: "Abril 2026", para el encabezado del calendario. */
    public static String mesYAnio(LocalDate fecha) {
        return capitalizar(fecha.getMonth().getDisplayName(TextStyle.FULL, ES_MX)) + " " + fecha.getYear();
    }

    /** Ejemplo: "$650". Sin decimales porque las tarifas son cerradas. */
    public static String dinero(double cantidad) {
        return String.format(ES_MX, "$%,.0f", cantidad);
    }

    /** Ejemplo: "4.8" o "Sin resenas". */
    public static String calificacion(double promedio, int resenas) {
        if (resenas == 0) {
            return "Sin resenas";
        }
        return String.format(ES_MX, "%.1f", promedio);
    }

    /** Ejemplo: "12 anos de experiencia". */
    public static String experiencia(int anios) {
        if (anios <= 0) {
            return "Recien incorporado";
        }
        return anios + (anios == 1 ? " ano de experiencia" : " anos de experiencia");
    }

    private static String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
