package com.mycompany.proyectocitasmedicas.modelo;

/**
 * Ajustes del paciente sobre como quiere que la aplicacion le avise.
 */
public class Preferencias {

    /** Opciones de anticipacion del recordatorio, en horas. */
    public static final int[] HORAS_DISPONIBLES = {6, 12, 24, 48, 72};

    private final String correoPaciente;
    private boolean recordatoriosActivos = true;
    private int horasAnticipacion = 24;
    private boolean avisarPorConfirmar = true;
    private boolean avisarPorCalificar = true;

    public Preferencias(String correoPaciente) {
        this.correoPaciente = correoPaciente;
    }

    public String getCorreoPaciente() {
        return correoPaciente;
    }

    public boolean isRecordatoriosActivos() {
        return recordatoriosActivos;
    }

    public void setRecordatoriosActivos(boolean recordatoriosActivos) {
        this.recordatoriosActivos = recordatoriosActivos;
    }

    public int getHorasAnticipacion() {
        return horasAnticipacion;
    }

    public void setHorasAnticipacion(int horasAnticipacion) {
        this.horasAnticipacion = horasAnticipacion;
    }

    public boolean isAvisarPorConfirmar() {
        return avisarPorConfirmar;
    }

    public void setAvisarPorConfirmar(boolean avisarPorConfirmar) {
        this.avisarPorConfirmar = avisarPorConfirmar;
    }

    public boolean isAvisarPorCalificar() {
        return avisarPorCalificar;
    }

    public void setAvisarPorCalificar(boolean avisarPorCalificar) {
        this.avisarPorCalificar = avisarPorCalificar;
    }

    /** Ejemplo: "24 horas antes". */
    public String describirAnticipacion() {
        if (horasAnticipacion == 24) {
            return "1 dia antes";
        }
        if (horasAnticipacion % 24 == 0) {
            return (horasAnticipacion / 24) + " dias antes";
        }
        return horasAnticipacion + " horas antes";
    }
}
