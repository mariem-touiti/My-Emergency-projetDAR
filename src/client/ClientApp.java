package client;

import rmi.interfaces.EmergencyGateway;
import shared.EmergencyRequest;
import shared.EmergencyResponse;
import utils.Logger;

import utils.JNDIConfig;

import javax.naming.Context;
import java.util.Scanner;

public class ClientApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            Logger.log("CLIENT", "=".repeat(60));
            Logger.log("CLIENT", "MyEmergency - Emergency Request System");
            Logger.log("CLIENT", "=".repeat(60));

            // Adresse du serveur : "localhost" par défaut, ou l'adresse IP donnée en argument
            String host = args.length > 0 ? args[0] : "localhost";

            // Connect to Gateway
            Logger.log("CLIENT", "Connecting to Emergency Gateway on " + host + "...");
            // Recherche du Gateway dans l'annuaire via JNDI
            Context ctx = JNDIConfig.context(host);
            EmergencyGateway gateway = (EmergencyGateway) ctx.lookup(JNDIConfig.GATEWAY);
            Logger.log("CLIENT", "✓ Connected to Emergency Gateway");

            System.out.println();

            while (true) {
                System.out.println("\n" + "=".repeat(60));
                System.out.println("EMERGENCY REQUEST FORM");
                System.out.println("=".repeat(60));

                System.out.print("Emergency Description: ");
                String description = scanner.nextLine();

                if (description.equalsIgnoreCase("exit") || description.equalsIgnoreCase("quit")) {
                    Logger.log("CLIENT", "Exiting application...");
                    break;
                }

                System.out.print("Location: ");
                String location = scanner.nextLine();

                System.out.print("Priority (1-10, where 1 is most urgent): ");
                int priority = 5;
                try {
                    priority = Integer.parseInt(scanner.nextLine());
                    if (priority < 1) priority = 1;
                    if (priority > 10) priority = 10;
                } catch (NumberFormatException e) {
                    Logger.log("CLIENT", "Invalid priority, using default: 5");
                }

                // Create and submit request
                EmergencyRequest request = new EmergencyRequest(description, location, priority);

                Logger.log("CLIENT", "Submitting emergency request...");
                Logger.log("CLIENT", "Request ID: " + request.getId());

                EmergencyResponse response = gateway.submitEmergency(request);

                System.out.println("\n" + "-".repeat(60));
                System.out.println("EMERGENCY RESPONSE");
                System.out.println("-".repeat(60));
                System.out.println("Request ID: " + response.getRequestId());
                System.out.println("Service Type: " + response.getServiceType());
                System.out.println("Status: " + response.getStatus());
                System.out.println("Message: " + response.getMessage());
                System.out.println("-".repeat(60));

                // Show total requests handled
                int totalRequests = gateway.getTotalRequestsHandled();
                Logger.log("CLIENT", "Total emergencies handled today: " + totalRequests);

                System.out.println("\nType 'exit' in description to quit, or continue with another request...");
            }

        } catch (Exception e) {
            Logger.error("CLIENT", "Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}