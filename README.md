# Esquemas de Redes, Clientes y Servicios 

Este proyecto consiste en una colección de ejercicios prácticos para aprender sobre programación de redes en Java. Se cubren conceptos desde comunicación TCP/IP básica hasta sistemas distribuidos con RMI, implementando servidores, clientes y protocolos de comunicación.

## Explicación de cada ejercicio

### Ejercicio 4.3.1: Servidor TCP para cálculo de cuadrados

**Objetivo:** Implementar un servidor TCP que reciba un número entero y devuelva su cuadrado.

**Descripción:** Este ejercicio implementa un servidor TCP que escucha conexiones en el puerto 8080. Cuando recibe una conexión, establece comunicación con el cliente y espera recibir números. Para cada número recibido, calcula su cuadrado y envía el resultado de vuelta al cliente. El cliente puede terminar la conexión enviando el valor -1.

#### Código del Servidor

```java name=EchoServer.java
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
```

```java name=ServerApplication.java
package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServerApplication {

	public static void main(String[] args) {
		EchoServer server = new EchoServer();
		try {
			// Puerto 8080 para el servidor
			server.startServer(8080);
		} catch (Exception e) {
			System.err.println("Error ejecutando el servidor: " + e.getMessage());
		}
	}

}
```

#### Código del Cliente

```java name=EchoClient.java
package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class EchoClient {

    private Socket echoSocket;
    private PrintWriter out;
    private BufferedReader in;
    private BufferedReader stdIn;

    public void startClient(String host, int port) throws IOException {
        try {
            echoSocket = new Socket(host, port);
            out = new PrintWriter(echoSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream()));
            stdIn = new BufferedReader(new InputStreamReader(System.in));

            String userInput;
            while ((userInput = stdIn.readLine()) != null) {
                out.println(userInput);
                System.out.println("echo: " + in.readLine());
            }

        } catch (UnknownHostException e) {
            System.err.println("Don't know about host: " + host);
            throw e;
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to: " + host);
            throw e;
        } finally {
            closeResources();
        }
    }

    private void closeResources() throws IOException {
        if (out != null) out.close();
        if (in != null) in.close();
        if (stdIn != null) stdIn.close();
        if (echoSocket != null) echoSocket.close();
    }
}
```

```java name=ClientAplication.java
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
```

**Cómo ejecutar:**
1. Inicie primero el servidor ejecutando `ServerApplication`
2. Después inicie el cliente ejecutando `ClientAplication`
3. Ingrese números en la consola del cliente
4. El servidor responderá con el cuadrado de cada número

**Ejemplo de uso:**
```
// Terminal del Cliente
5
echo: Respuesta: 25
10
echo: Respuesta: 100
-1
echo: Conexión terminada por el cliente
```

### Ejercicio 4.3.2: Servidor TCP para operaciones trigonométricas

**Objetivo:** Implementar un servidor TCP que realice operaciones trigonométricas (coseno, seno, tangente) según comandos recibidos.

**Descripción:** Este servidor TCP recibe comandos para establecer la función trigonométrica (seno, coseno o tangente) a usar y luego procesa los números enviados aplicando dicha función. El comando para cambiar de función tiene el formato `fun:operación` donde operación puede ser sin, cos o tan.

#### Código del Servidor

```java name=MathServer.java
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
```

```java name=MathServerApplication.java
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
```

#### Código del Cliente

```java name=MathClient.java
package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class MathClient {
    private Socket echoSocket;
    private PrintWriter out;
    private BufferedReader in;
    private BufferedReader stdIn;

    public void startClient(String host, int port) throws IOException {
        try {
            echoSocket = new Socket(host, port);
            out = new PrintWriter(echoSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream()));
            stdIn = new BufferedReader(new InputStreamReader(System.in));

            String userInput;
            while ((userInput = stdIn.readLine()) != null) {
                out.println(userInput);
                System.out.println("echo: " + in.readLine());
            }


        } catch (UnknownHostException e) {
            System.err.println("Don't know about host: " + host);
            throw e;
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to: " + host);
            throw e;
        } finally {
            closeResources();
        }
    }

    private void closeResources() throws IOException {
        if (out != null) out.close();
        if (in != null) in.close();
        if (stdIn != null) stdIn.close();
        if (echoSocket != null) echoSocket.close();
    }
}
```

```java name=MathClientApplication.java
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
```

**Cómo ejecutar:**
1. Inicie primero el servidor ejecutando `MathServerApplication`
2. Después inicie el cliente ejecutando `MathClientApplication`
3. Ingrese comandos como `fun:sin` para cambiar la operación
4. Ingrese valores numéricos para calcular la función trigonométrica

**Ejemplo de uso:**
```
// Terminal del Cliente
fun:sin
echo: Operación actual: sin
45
echo: Resultado: 0.707106781187 | op=sin, deg=45.000000, rad=0.785398, res=0.707106781187
fun:cos
echo: Operación actual: cos
60
echo: Resultado: 0.500000000000 | op=cos, deg=60.000000, rad=1.047198, res=0.500000000000
```

### Ejercicio 4.4: Servidor Web Básico

**Objetivo:** Implementar un servidor web básico que responda a solicitudes HTTP.

**Descripción:** Este ejercicio implementa un servidor web simple que escucha en el puerto 35000. Cuando recibe una solicitud HTTP, responde con una página HTML básica.

#### Código del Servidor Web

```java name=WebServerApplication.java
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
```

**Cómo ejecutar:**
1. Inicie el servidor ejecutando `WebServerApplication`
2. Abra un navegador web y acceda a `http://localhost:35000`

**Ejemplo de salida:**
El navegador mostrará una página con el texto "My Web Site".

### Ejercicio 4.5.1: Servidor Web Multisolicitud

**Objetivo:** Implementar un servidor web que atienda múltiples solicitudes secuenciales y sirva archivos HTML e imágenes.

**Descripción:** Este servidor web más avanzado puede atender múltiples solicitudes secuenciales y servir diferentes tipos de archivos (HTML, imágenes) desde un directorio "public".

#### Código del Servidor Web Multisolicitud

```java name=WebServerMultiApplication.java
package edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;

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
```

**Cómo ejecutar:**
1. Cree una carpeta `public` en el directorio raíz del proyecto
2. Coloque archivos HTML e imágenes en la carpeta `public`
3. Inicie el servidor ejecutando `WebServerMultiApplication`
4. Abra un navegador web y acceda a `http://localhost:35000`

**Ejemplo de salida:**
El navegador mostrará el contenido del archivo `index.html` o la lista de archivos disponibles.

### Ejercicio 5.2.1: Cliente y Servidor UDP para intercambio de tiempo

**Objetivo:** Implementar un cliente y servidor UDP que intercambian la hora actual cada 5 segundos, con tolerancia a fallos.

**Descripción:** Este ejercicio implementa un sistema cliente-servidor usando el protocolo UDP para intercambiar información sobre la hora actual. El cliente solicita actualizaciones de tiempo cada 5 segundos, y el sistema es tolerante a fallos (el cliente maneja situaciones donde el servidor no responde).

#### Código del Servidor UDP

```java name=UDPTimeServer.java
package src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class UDPTimeServer {
    private DatagramSocket socket;
    private boolean running;

    public UDPTimeServer() throws SocketException {
        // Create a socket and bind it to port 45000
        socket = new DatagramSocket(45000);
    }

    public void start() {
        byte[] buf = new byte[256];
        running = true;

        System.out.println("UDP Time Server is running on port 45000...");

        while (running) {
            try {
                // Create a packet to receive data
                DatagramPacket packet = new DatagramPacket(buf, buf.length);

                // Wait for a packet (blocking call)
                socket.receive(packet);

                // Get the current time
                String currentTime = getCurrentTime();
                System.out.println("Request received. Sending time: " + currentTime);

                // Get client address and port from the received packet
                InetAddress clientAddress = packet.getAddress();
                int clientPort = packet.getPort();

                // Create response packet with the current time
                byte[] data = currentTime.getBytes();
                DatagramPacket response = new DatagramPacket(
                        data, data.length, clientAddress, clientPort);

                // Send the response
                socket.send(response);
            } catch (IOException e) {
                e.printStackTrace();
                running = false;
            }
        }

        socket.close();
    }

    private String getCurrentTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return dateFormat.format(new Date());
    }

    public static void main(String[] args) {
        try {
            UDPTimeServer server = new UDPTimeServer();
            server.start();
        } catch (SocketException e) {
            System.err.println("Could not create server socket: " + e.getMessage());
        }
    }
}
```

#### Código del Cliente UDP

```java name=UDPTimeClient.java
package src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.io.*;
import java.net.*;

public class UDPTimeClient {
    private DatagramSocket socket;
    private InetAddress serverAddress;
    private int serverPort;
    private boolean running;
    private String currentTime;

    public UDPTimeClient(String serverHost, int port) throws SocketException, UnknownHostException {
        // Create a socket (system will assign an available port)
        socket = new DatagramSocket();

        // Set the server address and port
        serverAddress = InetAddress.getByName(serverHost);
        serverPort = port;

        // Initial time value
        currentTime = "No time received yet";
    }

    public void start() {
        running = true;

        System.out.println("UDP Time Client started. Will update time every 5 seconds.");
        System.out.println("Press Ctrl+C to exit.");

        // Create a thread for time updates
        Thread updateThread = new Thread(() -> {
            while (running) {
                requestTimeUpdate();

                // Display current time
                System.out.println("Current server time: " + currentTime);

                // Sleep for 5 seconds
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    running = false;
                }
            }
        });

        updateThread.start();

        // Wait for the update thread to finish
        try {
            updateThread.join();
        } catch (InterruptedException e) {
            System.out.println("Client interrupted.");
        }

        socket.close();
    }

    private void requestTimeUpdate() {
        try {
            // Create a request packet with empty data (just a ping)
            byte[] buf = new byte[0];  // Empty request
            DatagramPacket requestPacket = new DatagramPacket(
                    buf, buf.length, serverAddress, serverPort);

            // Send the request
            socket.send(requestPacket);

            // Create a packet to receive the response
            byte[] responseBuffer = new byte[256];
            DatagramPacket responsePacket = new DatagramPacket(responseBuffer, responseBuffer.length);

            // Set timeout to handle server unavailability
            socket.setSoTimeout(2000);  // 2 seconds timeout

            // Wait for response
            socket.receive(responsePacket);

            // Extract the time from the response
            String receivedTime = new String(
                    responsePacket.getData(), 0, responsePacket.getLength());

            // Update the current time
            currentTime = receivedTime;

        } catch (SocketTimeoutException e) {
            System.out.println("Server not responding. Using last known time: " + currentTime);
        } catch (IOException e) {
            System.err.println("Error communicating with server: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String serverHost = "localhost";  // Default server address
        int serverPort = 45000;           // Default server port

        // Allow command-line override of server address and port
        if (args.length >= 1) {
            serverHost = args[0];
        }
        if (args.length >= 2) {
            try {
                serverPort = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number. Using default: " + serverPort);
            }
        }

        try {
            UDPTimeClient client = new UDPTimeClient(serverHost, serverPort);
            client.start();
        } catch (SocketException e) {
            System.err.println("Could not create client socket: " + e.getMessage());
        } catch (UnknownHostException e) {
            System.err.println("Unknown host: " + serverHost);
        }
    }
}
```

**Cómo ejecutar:**
1. Inicie primero el servidor ejecutando `UDPTimeServer`
2. Después inicie el cliente ejecutando `UDPTimeClient`

**Ejemplo de salida:**
```
// Terminal del Cliente
UDP Time Client started. Will update time every 5 seconds.
Press Ctrl+C to exit.
Current server time: 2023-09-15 16:30:45
Current server time: 2023-09-15 16:30:50
Current server time: 2023-09-15 16:30:55
```

### Ejercicio 6.4.1: Aplicación de chat distribuido usando RMI

**Objetivo:** Implementar una aplicación de chat distribuido utilizando RMI (Remote Method Invocation).

**Descripción:** Este ejercicio implementa un sistema de chat distribuido donde los clientes pueden conectarse entre sí y enviarse mensajes utilizando RMI de Java. La aplicación permite establecer conexiones entre nodos, intercambiar mensajes en tiempo real y desconectarse correctamente.

#### Código de la Interfaz RMI

```java name=ChatService.java
package src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;


import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interfaz remota para el servicio de chat
 */
public interface ChatService extends Remote {
    /**
     * Método para recibir un mensaje del otro cliente
     */
    void receiveMessage(String message) throws RemoteException;

    /**
     * Método para registrar un cliente remoto
     */
    void registerClient(ChatService client, String username) throws RemoteException;

    /**
     * Método para desconectar un cliente
     */
    void unregisterClient() throws RemoteException;
}
```

#### Código de la Implementación del Servicio

```java name=ChatServiceImpl.java
package src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implementación del servicio de chat
 */
public class ChatServiceImpl extends UnicastRemoteObject implements ChatService {
    private ChatService remoteClient;
    private String remoteUsername;
    private String localUsername;

    public ChatServiceImpl(String username) throws RemoteException {
        super();
        this.localUsername = username;
    }

    @Override
    public void receiveMessage(String message) throws RemoteException {
        System.out.println(message);
    }

    @Override
    public void registerClient(ChatService client, String username) throws RemoteException {
        this.remoteClient = client;
        this.remoteUsername = username;
        System.out.println(">>> " + username + " se ha conectado al chat.");
    }

    @Override
    public void unregisterClient() throws RemoteException {
        if (remoteClient != null) {
            System.out.println(">>> " + remoteUsername + " se ha desconectado del chat.");
            remoteClient = null;
            remoteUsername = null;
        }
    }

    /**
     * Envía un mensaje al cliente remoto
     */
    public void sendMessageToRemote(String message) throws RemoteException {
        if (remoteClient != null) {
            remoteClient.receiveMessage(localUsername + ": " + message);
        } else {
            System.out.println(">>> No hay cliente conectado. Mensaje no enviado.");
        }
    }

    /**
     * Verifica si hay un cliente conectado
     */
    public boolean isConnected() {
        return remoteClient != null;
    }

    /**
     * Obtiene el nombre del usuario remoto
     */
    public String getRemoteUsername() {
        return remoteUsername;
    }
}
```

#### Código de la Aplicación Principal

```java name=ChatApp.java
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
```

**Cómo ejecutar:**
1. Necesitará configurar un archivo de políticas de seguridad para RMI. Cree un archivo `java.policy` con el siguiente contenido:
```
grant {
    permission java.security.AllPermission;
};
```

2. Ejecute cada instancia de chat con:
```bash
java -Djava.security.policy=java.policy -cp . src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.ChatApp
```

3. Siga las instrucciones en pantalla para ingresar su nombre de usuario y puerto
4. Use el comando `/connect` para conectarse a otra instancia de chat

**Ejemplo de uso:**
```
// Terminal de Usuario 1
Ingrese su nombre de usuario: Alice
Ingrese el puerto para iniciar su servicio de chat: 1099

>>> Servicio de chat iniciado en el puerto 1099
>>> Escriba /connect para conectarse a otro chat
>>> Escriba /disconnect para desconectarse
>>> Escriba /exit para salir
>>> Escriba cualquier otro texto para enviar un mensaje

/connect
Ingrese la dirección IP del chat remoto: localhost
Ingrese el puerto del chat remoto: 1100
>>> Conectado al chat en localhost:1100
Hola!
Tú: Hola!
Usuario remoto: Hola Alice, ¿cómo estás?
```

## Requisitos técnicos

### JDK necesario
- JDK 17 o superior (por el uso de expresiones switch)

### Maven
- Versión 3.6.0 o superior

### Cómo compilar y ejecutar cada módulo
Cada módulo tiene su propia estructura de clases y puede ser compilado y ejecutado de forma independiente.

## Instrucciones de ejecución

### Comandos para compilar con Maven
```bash
# Compilar el proyecto completo
mvn clean package

# Compilar un módulo específico
cd Ejercicio\ 4.3.1/
mvn clean package
```

### Cómo iniciar el servidor y cliente
Para cada ejercicio, primero debe iniciar el servidor y luego el cliente.

#### Ejercicio 4.3.1:
```bash
# Iniciar el servidor
java -cp target/classes edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.ServerApplication

# Iniciar el cliente
java -cp target/classes edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.ClientAplication
```

#### Ejercicio 4.3.2:
```bash
# Iniciar el servidor
java -cp target/classes edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.MathServerApplication

# Iniciar el cliente
java -cp target/classes edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.MathClientApplication
```

#### Ejercicio 4.4:
```bash
# Iniciar el servidor web básico
java -cp target/classes edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.WebServerApplication
```

#### Ejercicio 4.5.1:
```bash
# Iniciar el servidor web multi-solicitud
java -cp target/classes edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.WebServerMultiApplication
```

#### Ejercicio 5.2.1:
```bash
# Iniciar el servidor UDP
java -cp target/classes src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.UDPTimeServer

# Iniciar el cliente UDP
java -cp target/classes src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.UDPTimeClient
```

#### Ejercicio 6.4.1:
```bash
# Crear archivo de política de seguridad java.policy
echo "grant { permission java.security.AllPermission; };" > java.policy

# Iniciar el chat RMI
java -Djava.security.policy=java.policy -cp target/classes src.main.java.edu.eci.arsw.Esquemas.Redes.Clientes.Servicios.ChatApp
```

### Consideraciones de seguridad
Para el ejercicio 6.4.1 (Chat RMI), es necesario configurar un archivo de políticas de seguridad para permitir que RMI funcione correctamente. El archivo `java.policy` mencionado anteriormente otorga todos los permisos, lo que es adecuado para fines de desarrollo y prueba, pero no para entornos de producción.

## Testing

Para ejecutar las pruebas unitarias (si existen):
```bash
mvn test
```

## Estructura del proyecto

```
Esquemas_Redes_Clientes_Servicios/
├── Ejercicio 4.3.1/
│   └── src/
│       ├── main/java/edu/eci/arsw/Esquemas/Redes/Clientes/Servicios/
│       │   ├── ServerApplication.java
│       │   ├── ClientAplication.java
│       │   ├── EchoServer.java
│       │   └── EchoClient.java
│       └── test/java/
├── Ejercicio 4.3.2/
│   └── src/
│       ├── main/java/edu/eci/arsw/Esquemas/Redes/Clientes/Servicios/
│       │   ├── MathServerApplication.java
│       │   ├── MathClientApplication.java
│       │   ├── MathServer.java
│       │   └── MathClient.java
│       └── test/java/
├── Ejercicio 4.4/
│   └── src/
│       ├── main/java/edu/eci/arsw/Esquemas/Redes/Clientes/Servicios/
│       │   └── WebServerApplication.java
│       └── test/java/
├── Ejercicio 4.5.1/
│   └── src/
│       ├── main/java/edu/eci/arsw/Esquemas/Redes/Clientes/Servicios/
│       │   └── WebServerMultiApplication.java
│       └── test/java/
│   └── public/
│       ├── index.html
│       └── [otros archivos estáticos]
├── Ejercicio 5.2.1/
│   └── src/
│       ├── main/java/edu/eci/arsw/Esquemas/Redes/Clientes/Servicios/
│       │   ├── UDPTimeServer.java
│       │   └── UDPTimeClient.java
│       └── test/java/
└── Ejercicio 6.4.1/
    └── src/
        ├── main/java/edu/eci/arsw/Esquemas/Redes/Clientes/Servicios/
        │   ├── ChatApp.java
        │   ├── ChatService.java
        │   └── ChatServiceImpl.java
        └── test/java/
```

## Notas adicionales

### Buenas prácticas aplicadas
- Separación de responsabilidades: cada clase tiene una función específica.
- Manejo adecuado de excepciones y cierre de recursos.
- Código comentado para facilitar la comprensión.
- Nombres de clases y métodos descriptivos.

### Enlaces útiles
- [Documentación de java.net](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/net/package-summary.html)
- [Tutorial sobre RMI](https://docs.oracle.com/javase/tutorial/rmi/index.html)
- [Documentación sobre datagramas UDP](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/net/DatagramSocket.html)
- [Clase ServerSocket](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/net/ServerSocket.html)

