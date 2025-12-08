package services;

import rmi.interfaces.EmergencyService;
import shared.EmergencyRequest;
import shared.EmergencyResponse;
import utils.Logger;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AmbulanceServiceImpl extends UnicastRemoteObject implements EmergencyService {
    
    private static final long serialVersionUID = 1L;
    private boolean available = true;
    private int requestsHandled = 0;
    
    public AmbulanceServiceImpl() throws RemoteException {
        super();
        Logger.log("AMBULANCE", "Ambulance Service initialized");
    }
    
    @Override
    public EmergencyResponse handleEmergency(EmergencyRequest request) throws RemoteException {
        requestsHandled++;
        Logger.log("AMBULANCE", "Handling emergency: " + request.getId());
        Logger.log("AMBULANCE", "Description: " + request.getDescription());
        Logger.log("AMBULANCE", "Location: " + request.getLocation());
        Logger.log("AMBULANCE", "Priority: " + request.getPriority());
        
        try {
            // Simulate response time based on priority
            int responseTime = (11 - request.getPriority()) * 500;
            Thread.sleep(responseTime);
            
            String message = String.format(
                "Ambulance dispatched to %s. ETA: %d minutes. Medical team en route.",
                request.getLocation(),
                request.getPriority() <= 5 ? 5 : 10
            );
            
            Logger.log("AMBULANCE", "Emergency handled successfully. Total handled: " + requestsHandled);
            
            return new EmergencyResponse(
                request.getId(),
                "AMBULANCE",
                "DISPATCHED",
                message
            );
            
        } catch (InterruptedException e) {
            Logger.error("AMBULANCE", "Processing interrupted: " + e.getMessage());
            return new EmergencyResponse(
                request.getId(),
                "AMBULANCE",
                "ERROR",
                "Service interrupted"
            );
        }
    }
    
    @Override
    public String getServiceType() throws RemoteException {
        return "AMBULANCE";
    }
    
    @Override
    public boolean isAvailable() throws RemoteException {
        return available;
    }
}