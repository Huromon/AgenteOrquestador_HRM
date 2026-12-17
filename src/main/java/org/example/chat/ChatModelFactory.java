package org.example.chat;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

public class ChatModelFactory {

    public static ChatModel crearModelo() {
        return groq(); // <- cambia ESTA ÚNICA línea por: return groq();
    }

    private static ChatModel ollama() {
        return OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("ollama0.40.19") // ajusta al modelo que tengas instalado en Ollama
                .build();
    }

    private static ChatModel groq() {
        String apiKey = System.getenv("GROQ_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Falta la variable de entorno GROQ_API_KEY. Defínela antes de ejecutar.");
        }

        return OpenAiChatModel.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .apiKey(apiKey)
                .modelName("openai/gpt-oss-20b")
                .build();
    }
}
