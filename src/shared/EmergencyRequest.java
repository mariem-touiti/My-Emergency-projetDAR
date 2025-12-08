package shared;

import java.io.Serializable;

public class EmergencyRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String description;
    private String location;
    private int priority;
    private long timestamp;
    
    public EmergencyRequest(String description, String location, int priority) {
        this.id = "EMG-" + System.currentTimeMillis();
        this.description = description;
        this.location = location;
        this.priority = priority;
        this.timestamp = System.currentTimeMillis();
    }
    
    public String getId() { return id; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public int getPriority() { return priority; }
    public long getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return String.format("Emergency[%s]: %s at %s (Priority: %d)", 
                           id, description, location, priority);
    }
}