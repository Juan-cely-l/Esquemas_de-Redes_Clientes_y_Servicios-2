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