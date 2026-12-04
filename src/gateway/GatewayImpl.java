package gateway;

import rmi.interfaces.EmergencyGateway;
import rmi.interfaces.EmergencyService;
import shared.EmergencyRequest;
import shared.EmergencyResponse;
import utils.Logger;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class GatewayImpl extends UnicastRemoteObject implements EmergencyGateway {

    private static final long serialVersionUID = 1L;
    private int totalRequests = 0;
    private Map<String, String> serviceRegistry;

    public GatewayImpl() throws RemoteException {
        super();
        serviceRegistry = new HashMap<>();
        serviceRegistry.put("AMBULANCE", "rmi://localhost:1099/AmbulanceService");
        serviceRegistry.put("FIRE", "rmi://localhost:1099/FireService");
        serviceRegistry.put("POLICE", "rmi://localhost:1099/PoliceService");
        Logger.log("GATEWAY", "Gateway initialized with service registry");
    }

    @Override
    public EmergencyResponse submitEmergency(EmergencyRequest request) throws RemoteException {
        incrementer();
        Logger.log("GATEWAY", "Received emergency: " + request);

        // Classify the emergency
        String serviceType = RequestClassifier.classify(request.getDescription());
        Logger.log("GATEWAY", "Classified as: " + serviceType + " (Priority: " + request.getPriority() + ")");

        // Dispatch to appropriate service
        try {
            String serviceUrl = serviceRegistry.get(serviceType);
            EmergencyService service = (EmergencyService) Naming.lookup(serviceUrl);

            Logger.log("GATEWAY", "Dispatching to " + serviceType + " service...");
            EmergencyResponse response = service.handleEmergency(request);

            Logger.log("GATEWAY", "Response received: " + response.getStatus());
            return response;

        } catch (Exception e) {
            Logger.error("GATEWAY", "Failed to dispatch: " + e.getMessage());
            return new EmergencyResponse(
                    request.getId(),
                    serviceType,
                    "ERROR",
                    "Service unavailable: " + e.getMessage()
            );
        }
    }

    @Override
    public String getServiceStatus(String serviceType) throws RemoteException {
        try {
            String serviceUrl = serviceRegistry.get(serviceType.toUpperCase());
            if (serviceUrl == null) {
                return "UNKNOWN";
            }
            EmergencyService service = (EmergencyService) Naming.lookup(serviceUrl);
            return service.isAvailable() ? "ONLINE" : "OFFLINE";
        } catch (Exception e) {
            return "OFFLINE";
        }
    }

    // Accès synchronisé au compteur : plusieurs clients peuvent envoyer des urgences en même temps
    private synchronized void incrementer() {
        totalRequests++;
    }

    @Override
    public synchronized int getTotalRequestsHandled() throws RemoteException {
        return totalRequests;
    }
}