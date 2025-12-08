package utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final DateTimeFormatter formatter = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static void log(String component, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        System.out.println(String.format("[%s] [%s] %s", 
                                        timestamp, component, message));
    }
    
    public static void error(String component, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        System.err.println(String.format("[%s] [%s] ERROR: %s", 
                                        timestamp, component, message));
    }
}