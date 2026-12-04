package server;

import gateway.GatewayImpl;
import services.AmbulanceServiceImpl;
import services.FireServiceImpl;
import services.PoliceServiceImpl;
import utils.Logger;

import utils.JNDIConfig;

import javax.naming.Context;
import java.rmi.registry.LocateRegistry;

public class RMIServer {

    public static void main(String[] args) {
        try {
            // Test sur deux machines : donner l'adresse IP du serveur en argument
            // (Run > Edit Configurations > Program arguments, ex : 192.168.1.10)
            if (args.length > 0) {
                System.setProperty("java.rmi.server.hostname", args[0]);
            }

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

            // Contexte JNDI : l'annuaire utilisé est le registre RMI (voir jndi.properties)
            Context ctx = JNDIConfig.context();
            Logger.log("SERVER", "JNDI context ready (provider: "
                    + ctx.getEnvironment().get(Context.PROVIDER_URL) + ")");

            // Create and bind Emergency Services
            Logger.log("SERVER", "Initializing emergency services...");

            AmbulanceServiceImpl ambulanceService = new AmbulanceServiceImpl();
            ctx.rebind(JNDIConfig.AMBULANCE, ambulanceService);
            Logger.log("SERVER", "✓ Ambulance Service registered");

            FireServiceImpl fireService = new FireServiceImpl();
            ctx.rebind(JNDIConfig.FIRE, fireService);
            Logger.log("SERVER", "✓ Fire Service registered");

            PoliceServiceImpl policeService = new PoliceServiceImpl();
            ctx.rebind(JNDIConfig.POLICE, policeService);
            Logger.log("SERVER", "✓ Police Service registered");

            // Create and bind Gateway
            GatewayImpl gateway = new GatewayImpl();
            ctx.rebind(JNDIConfig.GATEWAY, gateway);
            Logger.log("SERVER", "✓ Emergency Gateway registered");

            Logger.log("SERVER", "=".repeat(60));
            Logger.log("SERVER", "MyEmergency RMI Server is running!");
            Logger.log("SERVER", "Server address: "
                    + System.getProperty("java.rmi.server.hostname", "localhost"));
            Logger.log("SERVER", "Objects registered via JNDI:");
            Logger.log("SERVER", "  - " + JNDIConfig.GATEWAY);
            Logger.log("SERVER", "  - " + JNDIConfig.AMBULANCE);
            Logger.log("SERVER", "  - " + JNDIConfig.FIRE);
            Logger.log("SERVER", "  - " + JNDIConfig.POLICE);
            Logger.log("SERVER", "=".repeat(60));
            Logger.log("SERVER", "Press Ctrl+C to stop the server");

        } catch (Exception e) {
            Logger.error("SERVER", "Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}