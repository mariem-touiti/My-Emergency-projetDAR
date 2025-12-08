package rmi.interfaces;

import shared.EmergencyRequest;
import shared.EmergencyResponse;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface EmergencyService extends Remote {
    EmergencyResponse handleEmergency(EmergencyRequest request) throws RemoteException;
    String getServiceType() throws RemoteException;
    boolean isAvailable() throws RemoteException;
}