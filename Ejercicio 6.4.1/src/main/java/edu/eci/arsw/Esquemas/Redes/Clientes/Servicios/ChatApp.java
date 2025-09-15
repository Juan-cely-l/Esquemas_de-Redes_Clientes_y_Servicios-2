package src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

/**
 * Aplicación principal para el chat RMI
 */
public class ChatApp {
    private static final String SERVICE_NAME = "ChatService";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {


            // Obtener el nombre de usuario
            System.out.print("Ingrese su nombre de usuario: ");
            String username = scanner.nextLine();

            // Obtener el puerto para el servicio local
            System.out.print("Ingrese el puerto para iniciar su servicio de chat: ");
            int localPort = Integer.parseInt(scanner.nextLine());

            // Crear e exportar el servicio de chat
            ChatServiceImpl chatService = new ChatServiceImpl(username);

            // Crear el registro y vincular el servicio
            Registry registry = LocateRegistry.createRegistry(localPort);
            registry.rebind(SERVICE_NAME, chatService);



            System.out.println("\n>>> Servicio de chat iniciado en el puerto " + localPort);
            System.out.println(">>> Escriba /connect para conectarse a otro chat");
            System.out.println(">>> Escriba /disconnect para desconectarse");
            System.out.println(">>> Escriba /exit para salir");
            System.out.println(">>> Escriba cualquier otro texto para enviar un mensaje\n");

            // Iniciar un hilo para manejar la entrada del usuario
            while (true) {
                String message = scanner.nextLine();

                if (message.equalsIgnoreCase("/connect")) {
                    if (chatService.isConnected()) {
                        System.out.println(">>> Ya estás conectado a un chat con " +
                                chatService.getRemoteUsername());
                        continue;
                    }

                    System.out.print("Ingrese la dirección IP del chat remoto: ");
                    String ip = scanner.nextLine();

                    System.out.print("Ingrese el puerto del chat remoto: ");
                    int port = Integer.parseInt(scanner.nextLine());

                    try {
                        Registry remoteRegistry = LocateRegistry.getRegistry(ip, port);
                        ChatService remoteChatService = (ChatService) remoteRegistry.lookup(SERVICE_NAME);

                        // Registrarse con el servicio remoto
                        remoteChatService.registerClient(chatService, username);
                        chatService.registerClient(remoteChatService, "Usuario remoto");

                        System.out.println(">>> Conectado al chat en " + ip + ":" + port);
                    } catch (Exception e) {
                        System.out.println(">>> Conexión fallida: " + e.getMessage());
                    }
                } else if (message.equalsIgnoreCase("/disconnect")) {
                    if (chatService.isConnected()) {
                        chatService.unregisterClient();
                        System.out.println(">>> Desconectado del chat.");
                    } else {
                        System.out.println(">>> No estás conectado a ningún chat.");
                    }
                } else if (message.equalsIgnoreCase("/exit")) {
                    System.out.println(">>> Saliendo...");
                    System.exit(0);
                } else {
                    // Enviar mensaje normal
                    try {
                        chatService.sendMessageToRemote(message);
                        System.out.println("Tú: " + message);
                    } catch (Exception e) {
                        System.out.println(">>> Error al enviar mensaje: " + e.getMessage());
                    }
                }
            }

        } catch (Exception e) {
            System.err.println(">>> Error en la aplicación de chat: " + e.getMessage());
            e.printStackTrace();
        }
    }
}