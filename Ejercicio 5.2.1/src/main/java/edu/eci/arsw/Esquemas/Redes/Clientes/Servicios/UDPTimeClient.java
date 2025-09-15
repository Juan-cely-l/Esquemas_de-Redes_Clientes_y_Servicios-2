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
