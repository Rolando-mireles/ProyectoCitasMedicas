package com.mycompany.proyectocitasmedicas.datos;

import com.mycompany.proyectocitasmedicas.modelo.Doctor;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Catalogo de medicos. Es de solo lectura: en esta version los medicos son
 * datos fijos del sistema.
 */
public class RepositorioDoctores {

    private final List<Doctor> doctores = new ArrayList<>();

    public RepositorioDoctores() {
        cargarCatalogo();
    }

    private void cargarCatalogo() {
        doctores.add(new Doctor("D01", "Dr. Perez", "Pediatra", "Consultorio A2, 15, piso 1",
                horarios(9, 10, 11, 12, 16, 17)));
        doctores.add(new Doctor("D02", "Dr. Juan Carlos", "Oftalmologo", "Consultorio B1, 19, piso 1",
                horarios(9, 10, 11, 13, 14)));
        doctores.add(new Doctor("D03", "Dr. Ramirez", "Cardiologo", "Consultorio E1, 41, piso 2",
                horarios(8, 9, 15, 16, 17)));
        doctores.add(new Doctor("D04", "Dra. Sofia Nunez", "Dermatologa", "Consultorio C3, 22, piso 2",
                horarios(10, 11, 12, 16)));
        doctores.add(new Doctor("D05", "Dr. Carlos Mendoza", "Medicina General", "Consultorio A1, 04, piso 1",
                horarios(8, 9, 10, 11, 12, 13, 16, 17, 18)));
        doctores.add(new Doctor("D06", "Dra. Ana Lopez", "Ginecologa", "Consultorio D2, 31, piso 3",
                horarios(9, 10, 11, 15, 16)));
    }

    private List<LocalTime> horarios(int... horas) {
        List<LocalTime> lista = new ArrayList<>();
        for (int hora : horas) {
            lista.add(LocalTime.of(hora, 0));
        }
        return lista;
    }

    public List<Doctor> listarTodos() {
        return Collections.unmodifiableList(doctores);
    }

    public Optional<Doctor> buscarPorId(String id) {
        return doctores.stream().filter(d -> d.getId().equals(id)).findFirst();
    }

    /** Filtra por nombre, especialidad o consultorio. Texto vacio devuelve todo. */
    public List<Doctor> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarTodos();
        }
        String filtro = texto.trim().toLowerCase();
        List<Doctor> resultado = new ArrayList<>();
        for (Doctor doctor : doctores) {
            if (doctor.getTextoBusqueda().contains(filtro)) {
                resultado.add(doctor);
            }
        }
        return resultado;
    }
}
