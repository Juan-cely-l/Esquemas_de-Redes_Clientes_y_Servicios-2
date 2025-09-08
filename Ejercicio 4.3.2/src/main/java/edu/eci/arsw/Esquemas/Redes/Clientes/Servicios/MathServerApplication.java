package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MathServerApplication {

	public static void main(String[] args) {
		MathServer server = new MathServer();
		try {
			// Puerto 8080 para el servidor
			server.startServer(8080);
		} catch (Exception e) {
			System.err.println("Error ejecutando el servidor: " + e.getMessage());
		}
	}
}
