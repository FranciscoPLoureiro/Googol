package googol;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.util.List;

@Service
public class GatewayService {
    private GatewayInterface gateway;
    private StatsListenerImpl statsListener; // WebSocket handler

    private String gatewayIP;
    private int gatewayPort;

    @PostConstruct
    public void init() {
        try {
            gateway = (GatewayInterface) LocateRegistry.getRegistry("127.0.0.1", 1099).lookup("gateway");
            statsListener = new StatsListenerImpl(new StatsWebSocketHandler());

            gateway.registerListener(statsListener);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<String> searchWords(String results) throws RemoteException {
        return gateway.searchResults(results, 0);
    }
    public void addUrl(String url) throws RemoteException {
        gateway.putNewUrl(url);
    }


    private boolean setGatewaySettings() throws Exception {
        String filePath = ".property_file"; // Path to the property file
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Read the first line
            if (line != null && line.startsWith("gateway:")) {
                String[] parts = line.split(":");
                if (parts.length == 3) {
                    this.gatewayIP = parts[1]; // Extract the IP
                    this.gatewayPort = Integer.parseInt(parts[2]); // Extract the port
                    System.out.println("Gateway settings loaded: IP = " + gatewayIP + ", Port = " + gatewayPort);
                    return true;
                }
            }
            System.err.println("Invalid format in .property_file. Expected format: gateway:<IP>:<PORT>");
        } catch (IOException e) {
            System.err.println("Error reading .property_file: " + e.getMessage());
        }
        return false; // Return false if the settings could not be loaded
    }
    
}
