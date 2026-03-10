import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientCallbackRMI extends Remote {

    void receiveNotification(String message)
            throws RemoteException;
}