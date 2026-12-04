package services;

import rmi.interfaces.EmergencyService;
import shared.EmergencyRequest;
import shared.EmergencyResponse;
import utils.Logger;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class PoliceServiceImpl extends UnicastRemoteObject implements EmergencyService {

    private static final long serialVersionUID = 1L;
    private boolean available = true;
    private int requestsHandled = 0;

    public PoliceServiceImpl() throws RemoteException {
        super();
        Logger.log("POLICE", "Police Service initialized");
    }

    @Override
    public EmergencyResponse handleEmergency(EmergencyRequest request) throws RemoteException {
        int total = incrementer();
        Logger.log("POLICE", "Handling police emergency: " + request.getId());
        Logger.log("POLICE", "Description: " + request.getDescription());
        Logger.log("POLICE", "Location: " + request.getLocation());
        Logger.log("POLICE", "Priority: " + request.getPriority());

        try {
            // Plus la priorité est petite (urgente), plus la réponse est rapide
            int responseTime = request.getPriority() * 500;
            Thread.sleep(responseTime);

            String message = String.format(
                    "Police units dispatched to %s. %d patrol cars en route. Secure the area!",
                    request.getLocation(),
                    request.getPriority() <= 4 ? 3 : 2
            );

            Logger.log("POLICE", "Police emergency handled successfully. Total handled: " + total);

            return new EmergencyResponse(
                    request.getId(),
                    "POLICE",
                    "DISPATCHED",
                    message
            );

        } catch (InterruptedException e) {
            Logger.error("POLICE", "Processing interrupted: " + e.getMessage());
            return new EmergencyResponse(
                    request.getId(),
                    "POLICE",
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
        return "POLICE";
    }

    @Override
    public boolean isAvailable() throws RemoteException {
        return available;
    }
}