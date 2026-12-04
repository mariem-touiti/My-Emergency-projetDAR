package services;

import rmi.interfaces.EmergencyService;
import shared.EmergencyRequest;
import shared.EmergencyResponse;
import utils.Logger;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class FireServiceImpl extends UnicastRemoteObject implements EmergencyService {

    private static final long serialVersionUID = 1L;
    private boolean available = true;
    private int requestsHandled = 0;

    public FireServiceImpl() throws RemoteException {
        super();
        Logger.log("FIRE", "Fire Service initialized");
    }

    @Override
    public EmergencyResponse handleEmergency(EmergencyRequest request) throws RemoteException {
        int total = incrementer();
        Logger.log("FIRE", "Handling fire emergency: " + request.getId());
        Logger.log("FIRE", "Description: " + request.getDescription());
        Logger.log("FIRE", "Location: " + request.getLocation());
        Logger.log("FIRE", "Priority: " + request.getPriority());

        try {
            // Plus la priorité est petite (urgente), plus la réponse est rapide
            int responseTime = request.getPriority() * 500;
            Thread.sleep(responseTime);

            String message = String.format(
                    "Fire brigade dispatched to %s. %d fire trucks en route. Evacuate the area!",
                    request.getLocation(),
                    request.getPriority() <= 3 ? 3 : 2
            );

            Logger.log("FIRE", "Fire emergency handled successfully. Total handled: " + total);

            return new EmergencyResponse(
                    request.getId(),
                    "FIRE",
                    "DISPATCHED",
                    message
            );

        } catch (InterruptedException e) {
            Logger.error("FIRE", "Processing interrupted: " + e.getMessage());
            return new EmergencyResponse(
                    request.getId(),
                    "FIRE",
                    "ERROR",
                    "Service interrupted"
            );
        }
    }

    // Accès synchronisé au compteur : plusieurs clients peuvent appeler le service en même temps
    private synchronized int incrementer() {
        requestsHandled++;
        return requestsHandled;
    }

    @Override
    public String getServiceType() throws RemoteException {
        return "FIRE";
    }

    @Override
    public boolean isAvailable() throws RemoteException {
        return available;
    }
}