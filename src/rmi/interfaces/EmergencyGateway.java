package rmi.interfaces;

import shared.EmergencyRequest;
import shared.EmergencyResponse;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface EmergencyGateway extends Remote {
    EmergencyResponse submitEmergency(EmergencyRequest request) throws RemoteException;
    String getServiceStatus(String serviceType) throws RemoteException;
    int getTotalRequestsHandled() throws RemoteException;
}