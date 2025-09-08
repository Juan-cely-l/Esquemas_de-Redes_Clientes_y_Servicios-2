package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

@SpringBootApplication
public class WebServerApplication {

	public static void main(String[] args) throws IOException {

		ServerSocket serverSocket = null;
		try {
			serverSocket = new ServerSocket(35000);
		} catch (IOException e) {
			System.err.println("Could not listen on port: 35000.");
			System.exit(1);
		}

		Socket clientSocket = null;
		try {
			System.out.println("Listo para recibir...");
			clientSocket = serverSocket.accept();
		} catch (IOException e) {
			System.err.println("Accept failed");
			System.exit(1);
		}

		PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
		BufferedReader in = new BufferedReader(
				new InputStreamReader(clientSocket.getInputStream()));

		String inputLine;
		StringBuilder requestContent = new StringBuilder();

		while ((inputLine = in.readLine()) != null) {
			System.out.println("Recibido: " + inputLine);
			requestContent.append(inputLine);
			if (!in.ready()) {
				break;
			}
		}

		// Respuesta HTTP correcta
		String outputLine = "HTTP/1.1 200 OK\r\n"
				+ "Content-Type: text/html\r\n"
				+ "\r\n"
				+ "<!DOCTYPE html>\r\n"
				+ "<html>\r\n"
				+ "  <head>\r\n"
				+ "    <meta charset=\"UTF-8\">\r\n"
				+ "    <title>Title of the document</title>\r\n"
				+ "  </head>\r\n"
				+ "  <body>\r\n"
				+ "    My Web Site\r\n"
				+ "  </body>\r\n"
				+ "</html>";

		out.println(outputLine);

		out.close();
		in.close();
		clientSocket.close();
		serverSocket.close();
	}
}
