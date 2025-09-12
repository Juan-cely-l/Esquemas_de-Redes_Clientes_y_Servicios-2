package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;

@SpringBootApplication
public class WebServerMultiApplication {

	public static void main(String[] args) throws IOException {
		int port = 35000;
		ServerSocket serverSocket = new ServerSocket(port);
		System.out.println("Servidor iniciado en puerto " + port);

		while (true) { // Bucle para múltiples solicitudes
			try (Socket clientSocket = serverSocket.accept();
				 BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
				 OutputStream out = clientSocket.getOutputStream()) {

				System.out.println("Cliente conectado");

				// Leer la primera línea del request
				String requestLine = in.readLine();
				if (requestLine == null || requestLine.isEmpty()) continue;

				System.out.println("Solicitud: " + requestLine);

				// Extraer el recurso solicitado
				String[] parts = requestLine.split(" ");
				String path = parts[1];
				if (path.equals("/")) {
					path = "/index.html"; // Página por defecto
				}

				File file = new File("public" + path); // Carpeta base "public"
				if (file.exists() && !file.isDirectory()) {
					// Determinar tipo MIME
					String contentType = Files.probeContentType(file.toPath());
					byte[] fileData = Files.readAllBytes(file.toPath());

					// Respuesta HTTP
					out.write(("HTTP/1.1 200 OK\r\n").getBytes());
					out.write(("Content-Type: " + contentType + "\r\n").getBytes());
					out.write(("Content-Length: " + fileData.length + "\r\n").getBytes());
					out.write(("\r\n").getBytes());
					out.write(fileData);
				} else {
					// Archivo no encontrado
					String errorMessage = "<h1>404 Not Found</h1>";
					out.write(("HTTP/1.1 404 Not Found\r\n").getBytes());
					out.write(("Content-Type: text/html\r\n").getBytes());
					out.write(("Content-Length: " + errorMessage.length() + "\r\n").getBytes());
					out.write(("\r\n").getBytes());
					out.write(errorMessage.getBytes());
				}

				out.flush();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}
