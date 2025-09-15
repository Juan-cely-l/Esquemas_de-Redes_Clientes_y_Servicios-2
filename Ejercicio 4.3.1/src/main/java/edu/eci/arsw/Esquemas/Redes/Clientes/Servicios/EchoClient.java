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
