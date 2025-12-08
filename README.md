🚑 MyEmergency - Système Distribué de Gestion d'Urgences
Java RMI License Status

Système intelligent de classification et routage automatique des appels d'urgence utilisant Java RMI (Remote Method Invocation)

📋 Table des Matières
À Propos
Architecture
Fonctionnalités
Technologies
Installation
Utilisation
Structure du Projet
Documentation
Captures d'Écran
Évaluation
Contribuer
Auteur
Licence

🎯 À Propos
MyEmergency est un système distribué développé en Java utilisant RMI (Remote Method Invocation) pour gérer intelligemment les appels d'urgence. Le système classifie automatiquement les urgences et les route vers le service approprié (Ambulance, Pompiers ou Police) en utilisant un algorithme de scoring basé sur l'analyse de mots-clés.

##Problématique
Dans les situations d'urgence, chaque seconde compte. Ce système automatise la classification des appels d'urgence pour assurer un routage rapide et précis vers le service le plus adapté, réduisant ainsi le temps de réponse et améliorant l'efficacité des interventions.

##Solution
Une architecture distribuée basée sur Java RMI qui :

✅ Classifie automatiquement les urgences en temps réel
✅ Route les requêtes vers le service approprié
✅ Gère la communication distribuée de manière transparente
✅ Assure la scalabilité et la maintenabilité du système


🏗️ Architecture
Diagramme de l'Architecture RMI
Copy to BlackBox
┌─────────────┐
│   Client    │
│  ClientApp  │
└──────┬──────┘
       │
       │ Naming.lookup()
       ▼
┌─────────────────────────┐
│    RMI Registry         │
│    Port 1099            │
│  ┌──────────────────┐   │
│  │ EmergencyGateway │   │
│  │ AmbulanceService │   │
│  │ FireService      │   │
│  │ PoliceService    │   │
│  └──────────────────┘   │
└───────────┬─────────────┘
            │
            │ submitEmergency()
            ▼
    ┌───────────────┐
    │    Gateway    │
    │  GatewayImpl  │
    └───────┬───────┘
            │
            │ classify()
            ▼
    ┌──────────────────┐
    │ RequestClassifier│
    └──────────────────┘
            │
            │ dispatch()
            ▼
    ┌────────────────────────┐
    │  Emergency Services    │
    ├────────────────────────┤
    │ • AmbulanceServiceImpl │
    │ • FireServiceImpl      │
    │ • PoliceServiceImpl    │
    └────────────────────────┘
    
##Composants Principaux
1. RMI Registry (Port 1099)
Service de nommage Java permettant la découverte et l'enregistrement des objets distants.

2. Client RMI
Application console interactive
Connexion automatique au RMI Registry
Soumission des requêtes d'urgence
Affichage des réponses

4. Gateway RMI (EmergencyGateway)
Point d'entrée unique pour tous les clients
Classification intelligente des urgences
Dispatch vers le service approprié
Gestion centralisée des requêtes

5. Services Distribués
AmbulanceService: Urgences médicales et accidents
FireService: Incendies et explosions
PoliceService: Crimes et agressions

6. Algorithme de Classification
Système de scoring intelligent avec 24 mots-clés pondérés :

Ambulance (12 mots-clés): blood, bleeding, wound, injury, accident, unconscious, hurt, pain, medical, doctor, heart, breathing
Fire (8 mots-clés): fire, smoke, burning, explosion, heat, gas leak, flame, blaze
Police (10 mots-clés): aggression, crime, violence, fight, hitting, theft, knife, robbery, attack, weapon

✨ Fonctionnalités
Fonctionnalités Principales
🔍 Classification Automatique: Analyse intelligente des descriptions d'urgence
🚀 Communication RMI: Invocation de méthodes distantes transparente
🔄 Sérialisation Automatique: Objets Java sérialisés automatiquement
⚡ Temps de Réponse Variable: Priorité de 1-10 influence le temps de traitement
📊 Logging Complet: Horodatage de toutes les opérations
🌐 Architecture Distribuée: Services indépendants et scalables
🛡️ Gestion d'Erreurs Robuste: RemoteException pour erreurs réseau
🔌 Découverte de Services: RMI Registry pour découverte dynamique

Fonctionnalités Avancées

Objets Complexes Sérialisables:

EmergencyRequest: ID unique, description, localisation, priorité, timestamp
EmergencyResponse: ID requête, type service, statut, message, timestamp
Gestion de la Priorité:

Priorité 1-3: Réponse en ~1-2 secondes (critique)
Priorité 4-7: Réponse en ~2-3 secondes (élevée)
Priorité 8-10: Réponse en ~4-5 secondes (standard)
Statistiques en Temps Réel:

Nombre total de requêtes traitées
Statut de chaque service (online/offline)
Historique des interventions

🛠️ Technologies
Backend
Java 17+ - Langage de programmation
Java RMI - Communication distribuée
RMI Registry - Service de nommage (Port 1099)
UnicastRemoteObject - Objets distants
Serializable - Sérialisation d'objets
Frontend (Documentation)
HTML5/CSS3 - Structure et style
JavaScript ES6+ - Interactivité
Font Awesome - Icônes
Google Fonts - Typographie
Outils de Développement
Eclipse/IntelliJ IDEA - IDE recommandé
Git - Contrôle de version
Maven/Gradle - Gestion de dépendances (optionnel)

📦 Installation
Prérequis
# Vérifier la version de Java
java -version  # Doit être 8+

# Vérifier javac
javac -version
Installation Étape par Étape
1. Cloner le Repository
git clone https://github.com/Hammadi-Aya01/MyEmergency.git
cd MyEmergency
2. Structure des Dossiers
Copy to BlackBox
MyEmergency/
├── src/
│   ├── client/
│   │   └── ClientApp.java
│   ├── shared/
│   │   ├── EmergencyRequest.java
│   │   └── EmergencyResponse.java
│   ├── rmi/
│   │   └── interfaces/
│   │       ├── EmergencyGateway.java
│   │       └── EmergencyService.java
│   ├── gateway/
│   │   ├── GatewayImpl.java
│   │   └── RequestClassifier.java
│   ├── services/
│   │   ├── AmbulanceServiceImpl.java
│   │   ├── FireServiceImpl.java
│   │   └── PoliceServiceImpl.java
│   ├── server/
│   │   └── RMIServer.java
│   └── utils/
│       └── Logger.java
├── website/
│   ├── index.html
│   ├── services.html
│   ├── architecture.html
│   ├── simulation.html
│   ├── styles.css
│   ├── script.js
│   └── simulation-lab.js
└── README.md
3. Compilation
cd src

# Compiler tous les fichiers
javac shared/*.java
javac rmi/interfaces/*.java
javac utils/*.java
javac gateway/*.java
javac services/*.java
javac server/*.java
javac client/*.java
🚀 Utilisation
Démarrage du Système
Étape 1: Démarrer le Serveur RMI
Ouvrez un premier terminal :

cd src
java server.RMIServer
Sortie attendue:

Copy to BlackBox
============================================================
[TIMESTAMP] [SERVER] Starting MyEmergency RMI Server...
============================================================
[TIMESTAMP] [SERVER] RMI Registry created on port 1099
[TIMESTAMP] [AMBULANCE] Ambulance Service initialized
[TIMESTAMP] [SERVER] ✓ Ambulance Service registered
[TIMESTAMP] [FIRE] Fire Service initialized
[TIMESTAMP] [SERVER] ✓ Fire Service registered
[TIMESTAMP] [POLICE] Police Service initialized
[TIMESTAMP] [SERVER] ✓ Police Service registered
[TIMESTAMP] [GATEWAY] Gateway initialized with service registry
[TIMESTAMP] [SERVER] ✓ Emergency Gateway registered
============================================================
MyEmergency RMI Server is running!
Available services:
  - rmi://localhost:1099/EmergencyGateway
  - rmi://localhost:1099/AmbulanceService
  - rmi://localhost:1099/FireService
  - rmi://localhost:1099/PoliceService
============================================================
Étape 2: Démarrer le Client
Ouvrez un second terminal :

cd src
java client.ClientApp
Interface client:

Copy to BlackBox
============================================================
MyEmergency - Emergency Request System
============================================================
[TIMESTAMP] [CLIENT] Connecting to Emergency Gateway...
[TIMESTAMP] [CLIENT] ✓ Connected to Emergency Gateway

============================================================
EMERGENCY REQUEST FORM
============================================================
Emergency Description: _
Exemples d'Utilisation
Exemple 1: Urgence Médicale (Ambulance)
Copy to BlackBox
Emergency Description: person bleeding heavily need doctor urgent
Location: 123 Main Street, Paris
Priority: 2
Résultat:

Copy to BlackBox
------------------------------------------------------------
EMERGENCY RESPONSE
------------------------------------------------------------
Request ID: EMG-1733587200000
Service Type: AMBULANCE
Status: DISPATCHED
Message: Ambulance dispatched to 123 Main Street, Paris. ETA: 5 minutes. Medical team en route.
------------------------------------------------------------
[CLIENT] Total emergencies handled today: 1
Exemple 2: Incendie (Fire)
Copy to BlackBox
Emergency Description: building on fire smoke everywhere explosion risk
Location: 456 Oak Avenue
Priority: 1
Résultat:

Copy to BlackBox
------------------------------------------------------------
EMERGENCY RESPONSE
------------------------------------------------------------
Request ID: EMG-1733587205000
Service Type: FIRE
Status: DISPATCHED
Message: Fire brigade dispatched to 456 Oak Avenue. 3 fire trucks en route. Evacuate!
------------------------------------------------------------
[CLIENT] Total emergencies handled today: 2
Exemple 3: Crime (Police)
Copy to BlackBox
Emergency Description: armed robbery violence in progress
Location: 789 Park Road
Priority: 3
Résultat:

Copy to BlackBox
------------------------------------------------------------
EMERGENCY RESPONSE
------------------------------------------------------------
Request ID: EMG-1733587210000
Service Type: POLICE
Status: DISPATCHED
Message: Police units dispatched to 789 Park Road. 3 patrol cars en route. Secure area!
------------------------------------------------------------
[CLIENT] Total emergencies handled today: 3
Quitter l'Application
Copy to BlackBox
Emergency Description: exit
Logs du Serveur
Pendant l'exécution, le serveur affiche des logs détaillés :

Copy to BlackBox
[TIMESTAMP] [GATEWAY] Received emergency: EMG-1733587200000
[TIMESTAMP] [GATEWAY] Classified as: AMBULANCE (Priority: 2)
[TIMESTAMP] [GATEWAY] Dispatching to AMBULANCE service...
[TIMESTAMP] [AMBULANCE] Handling emergency: EMG-1733587200000
[TIMESTAMP] [AMBULANCE] Description: person bleeding heavily...
[TIMESTAMP] [AMBULANCE] Location: 123 Main Street, Paris
[TIMESTAMP] [AMBULANCE] Priority: 2
[TIMESTAMP] [AMBULANCE] Emergency handled successfully. Total handled: 1
[TIMESTAMP] [GATEWAY] Response received: DISPATCHED

📂 Structure du Projet
Copy to BlackBox
MyEmergency/
│
├── src/                          # Code source Java
│   │
│   ├── client/                   # Application client RMI
│   │   └── ClientApp.java        # Interface console utilisateur
│   │
│   ├── shared/                   # Objets partagés sérialisables
│   │   ├── EmergencyRequest.java # Requête d'urgence
│   │   └── EmergencyResponse.java# Réponse du service
│   │
│   ├── rmi/interfaces/           # Interfaces RMI distantes
│   │   ├── EmergencyGateway.java # Interface du gateway
│   │   └── EmergencyService.java # Interface des services
│   │
│   ├── gateway/                  # Passerelle et classification
│   │   ├── GatewayImpl.java      # Implémentation du gateway
│   │   └── RequestClassifier.java# Algorithme de classification
│   │
│   ├── services/                 # Services d'urgence
│   │   ├── AmbulanceServiceImpl.java # Service ambulance
│   │   ├── FireServiceImpl.java     # Service pompiers
│   │   └── PoliceServiceImpl.java   # Service police
│   │
│   ├── server/                   # Serveur RMI
│   │   └── RMIServer.java        # Point d'entrée serveur
│   │
│   └── utils/                    # Utilitaires
│       └── Logger.java           # Système de logging
│
├── website/                      # Documentation web
│   ├── index.html                # Page d'accueil
│   ├── services.html             # Services RMI
│   ├── architecture.html         # Architecture détaillée
│   ├── simulation.html           # Simulation web
│   ├── styles.css                # Styles CSS
│   ├── script.js                 # Scripts principaux
│   └── simulation-lab.js         # Simulation interactive
│
├── docs/                         # Documentation additionnelle
│   ├── UML_Diagrams.pdf          # Diagrammes UML
│   ├── API_Documentation.pdf     # Documentation API
│   └── User_Manual.pdf           # Manuel utilisateur
│
├── README.md                     # Ce fichier
├── LICENSE                       # Licence du projet
└── .gitignore                    # Fichiers ignorés par Git

📖 Documentation
Documentation Technique
Classes Principales
1. EmergencyRequest
public class EmergencyRequest implements Serializable {
    private String id;              // Identifiant unique
    private String description;     // Description de l'urgence
    private String location;        // Localisation
    private int priority;           // Priorité (1-10)
    private long timestamp;         // Horodatage
}
2. EmergencyResponse
public class EmergencyResponse implements Serializable {
    private String requestId;       // ID de la requête
    private String serviceType;     // Type de service
    private String status;          // Statut (DISPATCHED, ERROR)
    private String message;         // Message de réponse
    private long responseTime;      // Temps de réponse
}
3. EmergencyGateway (Interface)
public interface EmergencyGateway extends Remote {
    EmergencyResponse submitEmergency(EmergencyRequest request) 
        throws RemoteException;
    String getServiceStatus(String serviceType) 
        throws RemoteException;
    int getTotalRequestsHandled() 
        throws RemoteException;
}
4. EmergencyService (Interface)
public interface EmergencyService extends Remote {
    EmergencyResponse handleEmergency(EmergencyRequest request) 
        throws RemoteException;
    String getServiceType() 
        throws RemoteException;
    boolean isAvailable() 
        throws RemoteException;
}
Algorithme de Classification
public static String classify(String description) {
    Map<String, Integer> scores = new HashMap<>();
    scores.put("AMBULANCE", 0);
    scores.put("FIRE", 0);
    scores.put("POLICE", 0);
    
    // Analyse des mots-clés
    for (String service : KEYWORDS.keySet()) {
        for (String keyword : KEYWORDS.get(service)) {
            if (description.toLowerCase().contains(keyword)) {
                scores.put(service, scores.get(service) + 2);
            }
        }
    }
    
    // Retourner le service avec le score le plus élevé
    return scores.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse("POLICE");
}
Flux de Communication RMI
Client → RMI Registry: Naming.lookup("rmi://localhost:1099/EmergencyGateway")
Client → Gateway: gateway.submitEmergency(request)
Gateway → Classifier: RequestClassifier.classify(description)
Gateway → RMI Registry: Naming.lookup("rmi://localhost:1099/" + serviceType)
Gateway → Service: service.handleEmergency(request)
Service → Gateway → Client: Return EmergencyResponse
📸 Captures d'Écran
Serveur RMI en Cours d'Exécution
Server Running

Client - Soumission d'Urgence
Client Submission

Logs du Système
System Logs

Site Web de Documentation
Website

🎓 Évaluation Académique
Critères de Notation (22 points)
Critère	Description	Points	Status
Compétences techniques basiques	Application RMI, utilisation console	6	✅
Types complexes (RMI)	Classes complexes, objets sérialisés, structures non triviales	4	✅
Interface graphique	Développement d'une interface (JavaFX, Swing, web)	2	❌
Vidéo explicative	Vidéo expliquant l'architecture et les choix technologiques	2	⏳
Choix du sujet	Originalité et valeur ajoutée du projet	2	✅
Évaluation par les pairs	Évaluer et donner un feedback constructif	4	⏳
Score Estimé: 12-14 / 22 points

Points Forts du Projet
✅ Implémentation RMI Complète

Interfaces distantes bien définies
Objets distants étendant UnicastRemoteObject
Utilisation du RMI Registry
Gestion appropriée des RemoteException
✅ Objets Complexes Sérialisables

EmergencyRequest avec ID, timestamp, priorité
EmergencyResponse avec métadonnées complètes
Structure Gateway → Services bien architecturée
✅ Algorithme Intelligent

24 mots-clés pondérés
Classification en temps réel
Système de scoring robuste
✅ Documentation Professionnelle

Site web complet avec HTML/CSS/JS
README détaillé
Architecture claire
✅ Logging Complet

Tous les événements horodatés
Logs séparés par composant
Traçabilité complète
Améliorations Possibles (Pour Points Bonus)
Pour +2 points (Interface Graphique)
Ajouter une interface JavaFX ou Swing
Formulaire graphique pour les urgences
Tableau de bord en temps réel
Pour +2 points (Vidéo)
Créer une vidéo de 5-10 minutes
Expliquer l'architecture RMI
Démontrer le fonctionnement
Justifier les choix technologiques

🔧 Dépannage
Problèmes Courants
1. java.rmi.ConnectException: Connection refused
Cause: Le serveur RMI n'est pas démarré

Solution:

# Démarrer le serveur RMI
cd src
java server.RMIServer
2. ClassNotFoundException
Cause: Vous n'êtes pas dans le bon répertoire

Solution:

# Assurez-vous d'être dans le dossier src
cd src
java client.ClientApp
3. AlreadyBoundException
Cause: Le serveur est déjà en cours d'exécution

Solution:

Arrêter le serveur (Ctrl+C)
Redémarrer
4. Port 1099 déjà utilisé
Cause: Un autre processus utilise le port 1099

Solution:

# Windows
netstat -ano | findstr :1099
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :1099
kill -9 <PID>
5. RemoteException: Connection timed out
Cause: Firewall bloque la communication RMI

Solution:

Vérifier les paramètres du firewall
Autoriser Java à travers le firewall
Tester avec localhost d'abord


