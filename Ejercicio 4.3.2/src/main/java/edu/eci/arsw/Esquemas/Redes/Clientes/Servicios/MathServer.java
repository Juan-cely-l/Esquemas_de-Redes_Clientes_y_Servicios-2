package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Locale;

public class MathServer {
    private ServerSocket serverSocket;
    private Socket clientSocket;
    private PrintWriter out;
    private BufferedReader in;

    public void startServer(int port) throws IOException {
        String currentOp = "fun:cos";

        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Servidor escuchando en el puerto " + port);

            clientSocket = serverSocket.accept();
            System.out.println("Cliente conectado desde " + clientSocket.getInetAddress());

            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                inputLine = inputLine.trim();
                if (inputLine.equalsIgnoreCase("exit")) {
                    out.println("Conexión terminada por el cliente");
                    System.out.println("Cliente solicitó terminar la conexión");
                    break;
                }

                if (inputLine.toLowerCase().startsWith("fun:")) {
                    String op = inputLine.toLowerCase();
                    if (op.equals("fun:sin") || op.equals("fun:cos") || op.equals("fun:tan")) {
                        currentOp = op;
                        out.println("Operación actual: " + currentOp.substring(4)); // sin/cos/tan
                        System.out.println("Operación cambiada a: " + currentOp);
                    } else {
                        out.println("Error: operación inválida. Use fun:sin, fun:cos o fun:tan");
                    }
                    continue;
                }

                try {
                    double degrees = Double.parseDouble(inputLine);
                    double radians = Math.toRadians(degrees);

                    double result = switch (currentOp) {
                        case "fun:sin" -> Math.sin(radians);
                        case "fun:tan" -> Math.tan(radians);
                        default -> Math.cos(radians); // fun:cos por defecto
                    };

                    // Consola servidor
                    System.out.printf(
                            Locale.US,
                            "op=%s, deg=%.6f, rad=%.6f, res=%.12f%n",
                            currentOp.substring(4), degrees, radians, result
                    );

                    // Respuesta única al cliente
                    String payload = String.format(
                            Locale.US,
                            "Resultado: %.12f | op=%s, deg=%.6f, rad=%.6f, res=%.12f",
                            result, currentOp.substring(4), degrees, radians, result
                    );
                    out.println(payload);


                } catch (NumberFormatException e) {
                    out.println("Error: entrada no numérica. Envíe un número o fun:sin/cos/tan");
                }
            }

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
