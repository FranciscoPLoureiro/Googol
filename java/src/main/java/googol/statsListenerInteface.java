package googol;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface statsListenerInteface extends Remote {
    void onStatsUpdate(SystemStats newStats) throws RemoteException;
}
