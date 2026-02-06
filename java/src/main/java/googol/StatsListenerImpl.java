package googol;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import org.springframework.stereotype.Service;

// RMI Client + Listener Implementation
@Service
public class StatsListenerImpl extends UnicastRemoteObject implements statsListenerInteface {
    
    private final StatsWebSocketHandler webSocketHandler;
    
    public StatsListenerImpl(StatsWebSocketHandler webSocketHandler) throws RemoteException {
        this.webSocketHandler = webSocketHandler;
    }

    @Override
    public void onStatsUpdate(SystemStats newStats) {
        // Forward stats to WebSocket clients
        webSocketHandler.broadcastStats(newStats);
    }
}
