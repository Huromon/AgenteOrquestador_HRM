package org.example.service;

import org.example.entity.Alumno;
import org.example.repository.AlumnoRepository;

import java.util.List;
import java.util.Optional;

public class AlumnoService {

    private final AlumnoRepository alumnoRepository;

    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    /**
     * Guarda un alumno solo si no existe otro con el mismo nombre.
     * Devuelve true si se insertó, false si ya existía.
     */
    public boolean registrarAlumno(Alumno alumno) {
        Optional<Alumno> existente = alumnoRepository.buscarPorNombre(alumno.getNombre());
        if (existente.isPresent()) {
            System.out.println("El alumno '" + alumno.getNombre() + "' ya existe. No se inserta.");
            return false;
        }
        alumnoRepository.guardar(alumno);
        System.out.println("Alumno '" + alumno.getNombre() + "' insertado correctamente.");
        return true;
    }

    public List<Alumno> listarTodos() {
        return alumnoRepository.listarTodos();
    }

    public Optional<Alumno> buscarPorNombre(String nombre) {
        return alumnoRepository.buscarPorNombre(nombre);
    }
}
