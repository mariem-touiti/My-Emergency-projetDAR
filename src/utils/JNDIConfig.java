package utils;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Hashtable;

/**
 * Accès à l'annuaire via JNDI.
 * La fabrique de contexte est lue dans src/jndi.properties (registre RMI).
 * L'adresse de l'annuaire peut être changée pour un test sur deux machines.
 */
public class JNDIConfig {

    // Noms JNDI des objets distants
    public static final String GATEWAY = "EmergencyGateway";
    public static final String AMBULANCE = "AmbulanceService";
    public static final String FIRE = "FireService";
    public static final String POLICE = "PoliceService";

    private JNDIConfig() {
    }

    /** Contexte JNDI sur l'annuaire de la machine "host" (port 1099). */
    public static Context context(String host) throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.rmi.registry.RegistryContextFactory");
        env.put(Context.PROVIDER_URL, "rmi://" + host + ":1099");
        return new InitialContext(env);
    }

    /** Contexte JNDI configuré uniquement par jndi.properties. */
    public static Context context() throws NamingException {
        return new InitialContext();
    }
}