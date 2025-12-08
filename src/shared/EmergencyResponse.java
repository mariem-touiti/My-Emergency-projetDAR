package shared;

import java.io.Serializable;

public class EmergencyResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String requestId;
    private String serviceType;
    private String status;
    private String message;
    private long responseTime;
    
    public EmergencyResponse(String requestId, String serviceType, 
                           String status, String message) {
        this.requestId = requestId;
        this.serviceType = serviceType;
        this.status = status;
        this.message = message;
        this.responseTime = System.currentTimeMillis();
    }
    
    public String getRequestId() { return requestId; }
    public String getServiceType() { return serviceType; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public long getResponseTime() { return responseTime; }
    
    @Override
    public String toString() {
        return String.format("[%s] %s Service: %s - %s", 
                           requestId, serviceType, status, message);
    }
}