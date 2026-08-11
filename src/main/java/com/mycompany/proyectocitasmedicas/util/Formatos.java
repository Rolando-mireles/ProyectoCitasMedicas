package com.mycompany.proyectocitasmedicas.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Formatos de fecha y hora en espanol, centralizados para que todas las
 * pantallas muestren los datos igual.
 */
public final class Formatos {

    public static final Locale ES_MX = Locale.forLanguageTag("es-MX");

    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd MMM yyyy", ES_MX);
    private static final DateTimeFormatter FECHA_LARGA = DateTimeFormatter.ofPattern("d 'de' MMMM yyyy", ES_MX);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("h:mm a", ES_MX);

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

    /** Ejemplo: "11:00 a.m.". */
    public static String hora(LocalTime hora) {
        return hora == null ? "" : HORA.format(hora).toLowerCase(ES_MX);
    }

    /** Ejemplo: "11 jul 2026  ·  11:00 a.m.". */
    public static String fechaYHora(LocalDate fecha, LocalTime hora) {
        return fechaCorta(fecha) + "  ·  " + hora(hora);
    }

    /** Ejemplo: "Abril 2026", para el encabezado del calendario. */
    public static String mesYAnio(LocalDate fecha) {
        String mes = fecha.getMonth().getDisplayName(TextStyle.FULL, ES_MX);
        return Character.toUpperCase(mes.charAt(0)) + mes.substring(1) + " " + fecha.getYear();
    }
}
