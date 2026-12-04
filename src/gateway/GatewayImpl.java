package gateway;

import rmi.interfaces.EmergencyGateway;
import rmi.interfaces.EmergencyService;
import shared.EmergencyRequest;
import shared.EmergencyResponse;
import utils.JNDIConfig;
import utils.Logger;

import javax.naming.Context;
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
        // Type de service -> nom JNDI de l'objet distant
        serviceRegistry.put("AMBULANCE", JNDIConfig.AMBULANCE);
        serviceRegistry.put("FIRE", JNDIConfig.FIRE);
        serviceRegistry.put("POLICE", JNDIConfig.POLICE);
        Logger.log("GATEWAY", "Gateway initialized (services found via JNDI)");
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
            EmergencyService service = trouverService(serviceUrl);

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
            EmergencyService service = trouverService(serviceUrl);
            return service.isAvailable() ? "ONLINE" : "OFFLINE";
        } catch (Exception e) {
            return "OFFLINE";
        }
    }

    // Recherche d'un service dans l'annuaire via JNDI
    private EmergencyService trouverService(String nomJndi) throws Exception {
        Context ctx = JNDIConfig.context();
        try {
            return (EmergencyService) ctx.lookup(nomJndi);
        } finally {
            ctx.close();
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