package org.example.chat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dev.langchain4j.model.chat.ChatModel;
import org.example.entity.Alumno;
import org.example.entity.Nota;
import org.example.repository.AlumnoRepository;
import org.example.service.AlumnoService;
import org.example.util.HibernateUtil;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

public class ChatOrquestadorApp {

    public static void main(String[] args) {
        AlumnoRepository alumnoRepository = new AlumnoRepository(HibernateUtil.getSessionFactory());
        AlumnoService alumnoService = new AlumnoService(alumnoRepository);

        try {
            cargarAlumnosDeEjemplo(alumnoService);

            ChatModel model = ChatModelFactory.crearModelo();
            OrquestadorService orquestador = new OrquestadorService(model, alumnoService);

            System.out.println("Chat de alumnos iniciado (escribe 'salir' para terminar).");
            System.out.println("Ejemplos: \"dame los datos de Ana\" | \"muéstrame todos\"");

            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.print("\nTú: ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String entrada = scanner.nextLine().trim();
                if (entrada.isEmpty()) {
                    continue;
                }
                if (entrada.equalsIgnoreCase("salir")) {
                    System.out.println("Adiós.");
                    break;
                }

                try {
                    String respuesta = orquestador.procesar(entrada);
                    System.out.println("Asistente: " + respuesta);
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }

    /**
     * Carga alumnos y notas desde src/main/resources/alumnos.json (solo si no existen).
     */
    private static void cargarAlumnosDeEjemplo(AlumnoService alumnoService) {
        try (InputStream is = ChatOrquestadorApp.class.getResourceAsStream("/alumnos.json")) {
            if (is == null) {
                System.out.println("No se encontró alumnos.json en resources. Se omite la carga de ejemplos.");
                return;
            }

            Type tipoLista = new TypeToken<List<AlumnoJson>>() { }.getType();
            List<AlumnoJson> alumnos = new Gson().fromJson(
                    new InputStreamReader(is, StandardCharsets.UTF_8), tipoLista);

            if (alumnos == null) {
                return;
            }

            for (AlumnoJson dato : alumnos) {
                Alumno alumno = new Alumno(dato.nombre);
                if (dato.notas != null) {
                    for (Double valor : dato.notas) {
                        alumno.agregarNota(new Nota(valor));
                    }
                }
                alumnoService.registrarAlumno(alumno);
            }
        } catch (Exception e) {
            System.out.println("No se pudieron cargar los alumnos de ejemplo: " + e.getMessage());
        }
    }

    /** Estructura auxiliar para leer alumnos.json. */
    private static class AlumnoJson {
        String nombre;
        List<Double> notas;
    }
}
