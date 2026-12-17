package org.example.chat;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import dev.langchain4j.model.chat.ChatModel;
import org.example.entity.Alumno;
import org.example.service.AlumnoService;

import java.util.List;
import java.util.Optional;

public class OrquestadorService {

    private static final String PROMPT_SISTEMA =
            "Eres un clasificador de intenciones para un sistema de consultas sobre alumnos.\n" +
            "Tu única tarea es analizar el mensaje del usuario y responder EXCLUSIVAMENTE con un JSON válido (sin texto adicional, sin markdown, sin explicaciones).\n" +
            "\n" +
            "Tools disponibles:\n" +
            "1) buscar_alumno: busca un alumno por nombre. Parámetros: {\"nombre\": \"<nombre>\"}\n" +
            "2) listar_alumnos: lista todos los alumnos. Parámetros: {}\n" +
            "3) ninguna: cuando el mensaje NO sea una consulta sobre alumnos. Parámetros: {}\n" +
            "\n" +
            "Formato de respuesta (siempre):\n" +
            "{\"tool\":\"<nombre_tool>\",\"parametros\":{...}}\n" +
            "\n" +
            "Ejemplos:\n" +
            "Usuario: \"dame los datos de Ana\" -> {\"tool\":\"buscar_alumno\",\"parametros\":{\"nombre\":\"Ana\"}}\n" +
            "Usuario: \"muéstrame todos\" -> {\"tool\":\"listar_alumnos\",\"parametros\":{}}\n" +
            "Usuario: \"quien ganó el mundial\" -> {\"tool\":\"ninguna\",\"parametros\":{}}\n";

    private final ChatModel chatModel;
    private final AlumnoService alumnoService;
    private final Gson gson = new Gson();

    public OrquestadorService(ChatModel chatModel, AlumnoService alumnoService) {
        this.chatModel = chatModel;
        this.alumnoService = alumnoService;
    }

    public String procesar(String mensajeUsuario) {
        String respuestaModelo = detectarIntencion(mensajeUsuario);
        String json = extraerJson(respuestaModelo);

        JsonObject intento;
        try {
            intento = gson.fromJson(json, JsonObject.class);
        } catch (JsonSyntaxException e) {
            return "No pude interpretar la intención del modelo. Respuesta recibida: " + respuestaModelo;
        }

        if (intento == null || !intento.has("tool")) {
            return "No pude interpretar la intención del modelo. Respuesta recibida: " + respuestaModelo;
        }

        String tool = intento.get("tool").getAsString().trim().toLowerCase();
        JsonObject parametros = intento.has("parametros") && intento.get("parametros").isJsonObject()
                ? intento.getAsJsonObject("parametros")
                : new JsonObject();

        return ejecutarTool(tool, parametros);
    }

    private String detectarIntencion(String mensajeUsuario) {
        String prompt = PROMPT_SISTEMA + "\nUsuario: \"" + mensajeUsuario + "\"\nRespuesta JSON:";
        return chatModel.chat(prompt);
    }

    private String ejecutarTool(String tool, JsonObject parametros) {
        switch (tool) {
            case "buscar_alumno":
                return ejecutarBuscarAlumno(parametros);
            case "listar_alumnos":
                return ejecutarListarAlumnos();
            case "ninguna":
            default:
                return "Solo puedo atender consultas sobre alumnos (buscar por nombre o listar todos).";
        }
    }

    private String ejecutarBuscarAlumno(JsonObject parametros) {
        if (!parametros.has("nombre") || parametros.get("nombre").isJsonNull()) {
            return "No se indicó el nombre del alumno a buscar.";
        }

        String nombre = parametros.get("nombre").getAsString().trim();
        if (nombre.isEmpty()) {
            return "No se indicó el nombre del alumno a buscar.";
        }

        Optional<Alumno> alumno = alumnoService.buscarPorNombre(nombre);
        return alumno
                .map(a -> "Encontrado: " + a)
                .orElse("No se encontró el alumno: " + nombre);
    }

    private String ejecutarListarAlumnos() {
        List<Alumno> alumnos = alumnoService.listarTodos();
        if (alumnos.isEmpty()) {
            return "No hay alumnos registrados.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== Alumnos (").append(alumnos.size()).append(") ===\n");
        for (Alumno alumno : alumnos) {
            sb.append("- ").append(alumno).append("\n");
        }
        return sb.toString().trim();
    }

    /**
     * Extrae el JSON aunque el modelo lo envuelva en fences de markdown.
     */
    private String extraerJson(String respuesta) {
        if (respuesta == null) {
            return "";
        }
        String texto = respuesta.trim();

        // Quita fences ```json ... ``` o ``` ... ```
        if (texto.startsWith("```")) {
            int primeraLinea = texto.indexOf('\n');
            int ultimoFence = texto.lastIndexOf("```");
            if (primeraLinea >= 0 && ultimoFence > primeraLinea) {
                texto = texto.substring(primeraLinea + 1, ultimoFence).trim();
            }
        }

        // Si hay texto alrededor, intenta recortar desde { hasta }
        int inicio = texto.indexOf('{');
        int fin = texto.lastIndexOf('}');
        if (inicio >= 0 && fin > inicio) {
            texto = texto.substring(inicio, fin + 1);
        }

        return texto;
    }
}
