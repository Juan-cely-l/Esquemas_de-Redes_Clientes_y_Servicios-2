package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class EchoServer {

    private ServerSocket serverSocket;
    private Socket clientSocket;
    private PrintWriter out;
    private BufferedReader in;

    public void startServer(int port) throws IOException {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Servidor escuchando en el puerto " + port);

            clientSocket = serverSocket.accept();
            System.out.println("Cliente conectado desde " + clientSocket.getInetAddress());

            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            String inputLine;
            boolean continuar=true;
            while ((continuar&&(inputLine = in.readLine()) != null)) {

                try {
                    int inputNumber = Integer.parseInt(inputLine);
                    System.out.println("Número recibido: " + inputNumber);

                    // Si el usuario envía -1, terminamos la conexión
                       if(inputNumber==-1){
                           System.out.println("Cliente solicitó terminar la conexión");
                           out.println("Conexión terminada por el cliente");
                           continuar=false;
                       }else{

                    int resultado = inputNumber * inputNumber;
                    System.out.println("Resultado (cuadrado): " + resultado);

                    String outputLine = "Respuesta: " + resultado;
                    out.println(outputLine);}

                } catch (NumberFormatException e) {
                    System.out.println("Error: entrada no numérica: " + inputLine);
                    out.println("Error: '" + inputLine + "' no es un número válido. Por favor ingrese un número entero.");
                }
            }


        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
            throw e;
        } finally {
            closeResources();
        }
    }

    private void closeResources() throws IOException {
        if (out != null) out.close();
        if (in != null) in.close();
        if (clientSocket != null) clientSocket.close();
        if (serverSocket != null) serverSocket.close();
    }
}

