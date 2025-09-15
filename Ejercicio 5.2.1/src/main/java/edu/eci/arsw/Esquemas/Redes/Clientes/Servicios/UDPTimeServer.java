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
