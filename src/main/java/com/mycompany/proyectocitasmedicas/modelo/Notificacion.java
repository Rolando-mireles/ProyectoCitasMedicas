package com.mycompany.proyectocitasmedicas.modelo;

import java.time.LocalDateTime;

/**
 * Aviso dirigido al paciente. Se generan solos a partir del estado de sus
 * citas: recordatorios, confirmaciones pendientes y consultas por calificar.
 */
public class Notificacion {

    /** Cada tipo trae su icono y el color con que se pinta. */
    public enum Tipo {
        RECORDATORIO("CALENDARIO", "insignia-info"),
        POR_CONFIRMAR("RELOJ", "insignia-pendiente"),
        POR_CALIFICAR("ESTRELLA", "insignia-confirmada"),
        CANCELACION("EQUIS", "insignia-cancelada"),
        BIENVENIDA("CRUZ_MEDICA", "insignia-info");

        private final String icono;
        private final String claseCss;

        Tipo(String icono, String claseCss) {
            this.icono = icono;
            this.claseCss = claseCss;
        }

        public String getIcono() {
            return icono;
        }

        public String getClaseCss() {
            return claseCss;
        }
    }

    private final long id;
    private final Tipo tipo;
    private final String titulo;
    private final String mensaje;
    private final LocalDateTime momento;
    private final String folioCita;
    private boolean leida;

    public Notificacion(long id, Tipo tipo, String titulo, String mensaje, LocalDateTime momento,
                        String folioCita, boolean leida) {
        this.id = id;
        this.tipo = tipo;
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.momento = momento;
        this.folioCita = folioCita;
        this.leida = leida;
    }

    public long getId() {
        return id;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getMomento() {
        return momento;
    }

    /** Cita a la que se refiere el aviso, o null si es general. */
    public String getFolioCita() {
        return folioCita;
    }

    public boolean estaLeida() {
        return leida;
    }

    public void marcarLeida() {
        this.leida = true;
    }
}
