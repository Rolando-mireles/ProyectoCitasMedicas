package com.mycompany.proyectocitasmedicas.modelo;

/**
 * Datos clinicos del paciente que el consultorio necesita conocer antes de
 * atenderlo. Se llenan una vez y acompanan a todas sus citas.
 */
public class FichaMedica {

    /** Grupos sanguineos validos, en el orden en que se muestran. */
    public static final String[] TIPOS_DE_SANGRE = {
            "No lo se", "O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"
    };

    public static final String SIN_ESPECIFICAR = "No lo se";

    private final String correoPaciente;
    private String tipoSangre;
    private String alergias;
    private String padecimientos;
    private String medicamentos;
    private String contactoNombre;
    private String contactoTelefono;

    public FichaMedica(String correoPaciente) {
        this.correoPaciente = correoPaciente;
        this.tipoSangre = SIN_ESPECIFICAR;
    }

    public String getCorreoPaciente() {
        return correoPaciente;
    }

    public String getTipoSangre() {
        return tipoSangre == null ? SIN_ESPECIFICAR : tipoSangre;
    }

    public void setTipoSangre(String tipoSangre) {
        this.tipoSangre = tipoSangre;
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = alergias;
    }

    public String getPadecimientos() {
        return padecimientos;
    }

    public void setPadecimientos(String padecimientos) {
        this.padecimientos = padecimientos;
    }

    public String getMedicamentos() {
        return medicamentos;
    }

    public void setMedicamentos(String medicamentos) {
        this.medicamentos = medicamentos;
    }

    public String getContactoNombre() {
        return contactoNombre;
    }

    public void setContactoNombre(String contactoNombre) {
        this.contactoNombre = contactoNombre;
    }

    public String getContactoTelefono() {
        return contactoTelefono;
    }

    public void setContactoTelefono(String contactoTelefono) {
        this.contactoTelefono = contactoTelefono;
    }

    /** Cuantos de los seis apartados tienen informacion, para el medidor. */
    public int camposLlenos() {
        int llenos = 0;
        if (!SIN_ESPECIFICAR.equals(getTipoSangre())) {
            llenos++;
        }
        for (String campo : new String[]{alergias, padecimientos, medicamentos,
                contactoNombre, contactoTelefono}) {
            if (campo != null && !campo.isBlank()) {
                llenos++;
            }
        }
        return llenos;
    }

    public int totalCampos() {
        return 6;
    }

    public boolean estaCompleta() {
        return camposLlenos() == totalCampos();
    }

    /** Texto listo para mostrar cuando un apartado esta vacio. */
    public static String oVacio(String valor) {
        return valor == null || valor.isBlank() ? "Sin registrar" : valor;
    }
}
