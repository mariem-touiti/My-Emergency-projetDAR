package server;

import gateway.GatewayImpl;
import services.AmbulanceServiceImpl;
import services.FireServiceImpl;
import services.PoliceServiceImpl;
import utils.Logger;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class RMIServer {
    
    public static void main(String[] args) {
        try {
            Logger.log("SERVER", "=".repeat(60));
            Logger.log("SERVER", "Starting MyEmergency RMI Server...");
            Logger.log("SERVER", "=".repeat(60));
            
            // Create RMI registry on port 1099
            try {
                LocateRegistry.createRegistry(1099);
                Logger.log("SERVER", "RMI Registry created on port 1099");
            } catch (Exception e) {
                Logger.log("SERVER", "RMI Registry already running on port 1099");
            }
            
            // Create and bind Emergency Services
            Logger.log("SERVER", "Initializing emergency services...");
            
            AmbulanceServiceImpl ambulanceService = new AmbulanceServiceImpl();
            Naming.rebind("rmi://localhost:1099/AmbulanceService", ambulanceService);
            Logger.log("SERVER", "✓ Ambulance Service registered");
            
            FireServiceImpl fireService = new FireServiceImpl();
            Naming.rebind("rmi://localhost:1099/FireService", fireService);
            Logger.log("SERVER", "✓ Fire Service registered");
            
            PoliceServiceImpl policeService = new PoliceServiceImpl();
            Naming.rebind("rmi://localhost:1099/PoliceService", policeService);
            Logger.log("SERVER", "✓ Police Service registered");
            
            // Create and bind Gateway
            GatewayImpl gateway = new GatewayImpl();
            Naming.rebind("rmi://localhost:1099/EmergencyGateway", gateway);
            Logger.log("SERVER", "✓ Emergency Gateway registered");
            
            Logger.log("SERVER", "=".repeat(60));
            Logger.log("SERVER", "MyEmergency RMI Server is running!");
            Logger.log("SERVER", "Available services:");
            Logger.log("SERVER", "  - rmi://localhost:1099/EmergencyGateway");
            Logger.log("SERVER", "  - rmi://localhost:1099/AmbulanceService");
            Logger.log("SERVER", "  - rmi://localhost:1099/FireService");
            Logger.log("SERVER", "  - rmi://localhost:1099/PoliceService");
            Logger.log("SERVER", "=".repeat(60));
            Logger.log("SERVER", "Press Ctrl+C to stop the server");
            
        } catch (Exception e) {
            Logger.error("SERVER", "Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}