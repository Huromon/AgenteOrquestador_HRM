package org.example;

import org.example.entity.Alumno;
import org.example.entity.Nota;
import org.example.repository.AlumnoRepository;
import org.example.service.AlumnoService;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        AlumnoRepository alumnoRepository = new AlumnoRepository(HibernateUtil.getSessionFactory());
        AlumnoService alumnoService = new AlumnoService(alumnoRepository);

        try {
            insertarDatosDePrueba(alumnoService);

            System.out.println();
            imprimirAyuda();

            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.print("\n> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String linea = scanner.nextLine().trim();
                if (linea.isEmpty()) {
                    continue;
                }

                if (linea.equalsIgnoreCase("exit")) {
                    System.out.println("Saliendo...");
                    break;
                }

                procesarComando(linea, alumnoService);
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void insertarDatosDePrueba(AlumnoService alumnoService) {
        // Datos de prueba: 4 alumnos con varias notas
        Alumno ana = new Alumno("Ana");
        ana.agregarNota(new Nota(8.5));
        ana.agregarNota(new Nota(9.0));
        ana.agregarNota(new Nota(7.5));

        Alumno luis = new Alumno("Luis");
        luis.agregarNota(new Nota(6.0));
        luis.agregarNota(new Nota(5.5));
        luis.agregarNota(new Nota(7.0));

        Alumno maria = new Alumno("María");
        maria.agregarNota(new Nota(10.0));
        maria.agregarNota(new Nota(9.5));
        maria.agregarNota(new Nota(9.0));

        Alumno carlos = new Alumno("Carlos");
        carlos.agregarNota(new Nota(4.0));
        carlos.agregarNota(new Nota(6.5));
        carlos.agregarNota(new Nota(5.0));
        carlos.agregarNota(new Nota(7.0));

        // Se registran solo si no existen (evita duplicados en ejecuciones repetidas)
        alumnoService.registrarAlumno(ana);
        alumnoService.registrarAlumno(luis);
        alumnoService.registrarAlumno(maria);
        alumnoService.registrarAlumno(carlos);
    }

    private static void procesarComando(String linea, AlumnoService alumnoService) {
        String[] partes = linea.split("\\s+", 2);
        String comando = partes[0].toLowerCase();
        String argumento = partes.length > 1 ? partes[1].trim() : "";

        switch (comando) {
            case "help":
            case "ayuda":
                imprimirAyuda();
                break;
            case "listar":
                listarAlumnos(alumnoService);
                break;
            case "buscar":
                buscarAlumno(alumnoService, argumento);
                break;
            case "hql":
                ejecutarHql(argumento);
                break;
            default:
                System.out.println("Comando no reconocido: " + comando);
                System.out.println("Escribe 'help' para ver los comandos disponibles.");
        }
    }

    private static void listarAlumnos(AlumnoService alumnoService) {
        List<Alumno> alumnos = alumnoService.listarTodos();
        if (alumnos.isEmpty()) {
            System.out.println("No hay alumnos registrados.");
            return;
        }
        System.out.println("=== Listado de alumnos ===");
        for (Alumno alumno : alumnos) {
            System.out.println(alumno);
        }
    }

    private static void buscarAlumno(AlumnoService alumnoService, String nombre) {
        if (nombre.isEmpty()) {
            System.out.println("Uso: buscar <nombre>");
            return;
        }
        alumnoService.buscarPorNombre(nombre)
                .ifPresentOrElse(
                        a -> System.out.println("Encontrado: " + a),
                        () -> System.out.println("No se encontró el alumno: " + nombre)
                );
    }

    private static void ejecutarHql(String hql) {
        if (hql.isEmpty()) {
            System.out.println("Uso: hql <consulta HQL>");
            System.out.println("Ejemplos:");
            System.out.println("  hql FROM Alumno");
            System.out.println("  hql SELECT a.nombre FROM Alumno a");
            System.out.println("  hql FROM Nota WHERE valor >= 9");
            return;
        }

        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            boolean esSelect = hql.trim().toLowerCase().startsWith("select")
                    || hql.trim().toLowerCase().startsWith("from");

            if (esSelect) {
                Query<?> query = session.createQuery(hql);
                List<?> resultados = query.getResultList();
                if (resultados.isEmpty()) {
                    System.out.println("(sin resultados)");
                    return;
                }
                System.out.println("=== Resultados (" + resultados.size() + ") ===");
                for (Object fila : resultados) {
                    if (fila instanceof Object[]) {
                        Object[] cols = (Object[]) fila;
                        System.out.println(java.util.Arrays.toString(cols));
                    } else {
                        System.out.println(fila);
                    }
                }
            } else {
                tx = session.beginTransaction();
                Query<?> query = session.createQuery(hql);
                int afectados = query.executeUpdate();
                tx.commit();
                System.out.println("Consulta ejecutada. Filas afectadas: " + afectados);
            }
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.out.println("Error al ejecutar la consulta: " + e.getMessage());
        }
    }

    private static void imprimirAyuda() {
        System.out.println("=== Comandos disponibles ===");
        System.out.println("  listar                 - Lista todos los alumnos y sus notas");
        System.out.println("  buscar <nombre>        - Busca un alumno por nombre");
        System.out.println("  hql <consulta HQL>     - Ejecuta una consulta HQL de Hibernate");
        System.out.println("  help                   - Muestra esta ayuda");
        System.out.println("  exit                   - Sale del programa");
        System.out.println();
        System.out.println("Ejemplos HQL:");
        System.out.println("  hql FROM Alumno");
        System.out.println("  hql SELECT a.nombre, n.valor FROM Alumno a JOIN a.notas n WHERE n.valor >= 9");
        System.out.println("  hql FROM Nota WHERE valor < 5");
    }
}