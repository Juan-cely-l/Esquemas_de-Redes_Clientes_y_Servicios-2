package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

public class MathClientApplication {
    public static void main(String[] args) {
        MathClient client = new MathClient();
        try {
            // Conectando a localhost en el puerto 8080
            client.startClient("localhost", 8080);
        } catch (Exception e) {
            System.err.println("Error ejecutando el cliente: " + e.getMessage());
        }
    }
}
