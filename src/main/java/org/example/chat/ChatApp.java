package org.example.chat;

import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class ChatApp {

    public static void main(String[] args) {
        ChatModel model = ChatModelFactory.crearModelo();

        System.out.println("Chat iniciado (escribe 'salir' para terminar).");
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
                String respuesta = model.chat(entrada);
                System.out.println("Modelo: " + respuesta);
            } catch (Exception e) {
                System.out.println("Error al consultar el modelo: " + e.getMessage());
            }
        }
    }
}
