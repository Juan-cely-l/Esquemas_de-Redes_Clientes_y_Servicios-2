package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ClientAplication {
    public static void main(String[] args) {
        EchoClient client = new EchoClient();
        try {
            // Conectando a localhost en el puerto 8080
            client.startClient("localhost", 8080);
        } catch (Exception e) {
            System.err.println("Error ejecutando el cliente: " + e.getMessage());
        }
    }
}
