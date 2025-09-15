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