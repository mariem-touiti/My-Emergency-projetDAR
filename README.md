# 🚑 MyEmergency – Système distribué de gestion des urgences (Java RMI)

**Matière :** Développement d'applications réparties — LSI 3 (2026–2027)
**Réalisé par :** Mariem Touiti

Système distribué qui **classifie automatiquement** les appels d'urgence et les **route** vers le service adapté (Ambulance, Pompiers ou Police), en utilisant **Java RMI** (Remote Method Invocation).

---

## 🎯 À propos

### Problématique
Dans une situation d'urgence, chaque seconde compte. Un appel doit être envoyé rapidement au bon service : une ambulance pour un blessé, les pompiers pour un incendie, la police pour une agression.

### Solution
MyEmergency analyse la description de l'urgence, détermine le service le plus adapté grâce à un algorithme de **scoring par mots-clés**, puis transmet la demande à ce service à travers une architecture distribuée RMI.

- ✅ Classification automatique des urgences
- ✅ Routage vers le service approprié
- ✅ Communication distribuée avec Java RMI
- ✅ Échange d'objets complexes sérialisés (requête et réponse)
- ✅ Interface graphique Swing et client console
- ✅ Mots-clés en anglais et en français
- ✅ Traitement plus rapide pour les urgences prioritaires
- ✅ Compteurs protégés par synchronisation (plusieurs clients en même temps)
- ✅ Fonctionne en local ou sur deux machines du même réseau
- ✅ Journalisation horodatée de toutes les opérations

---

## 🏗️ Architecture

```
┌─────────────┐
│   Client    │
│  ClientApp  │
└──────┬──────┘
       │ 1. Naming.lookup("EmergencyGateway")
       ▼
┌─────────────────────────┐
│   RMI Registry (1099)   │
│  • EmergencyGateway     │
│  • AmbulanceService     │
│  • FireService          │
│  • PoliceService        │
└───────────┬─────────────┘
            │ 2. submitEmergency(request)
            ▼
    ┌───────────────┐   3. classify(description)   ┌───────────────────┐
    │  GatewayImpl  │ ───────────────────────────▶ │ RequestClassifier │
    └───────┬───────┘                              └───────────────────┘
            │ 4. Naming.lookup(service) + handleEmergency(request)
            ▼
    ┌────────────────────────┐
    │ AmbulanceServiceImpl   │
    │ FireServiceImpl        │
    │ PoliceServiceImpl      │
    └───────────┬────────────┘
                │ 5. EmergencyResponse
                ▼
          Gateway ──▶ Client
```

### Flux de communication
1. Le **client** récupère la référence du Gateway dans le **RMI Registry**.
2. Il envoie un objet `EmergencyRequest` avec `submitEmergency()`.
3. Le **Gateway** appelle le `RequestClassifier` pour déterminer le service.
4. Le Gateway, qui agit lui-même comme **client RMI**, récupère le service dans le registre et appelle `handleEmergency()`.
5. Le service renvoie un objet `EmergencyResponse`, transmis au client.

---

## 🧩 Composants

| Package | Classe | Rôle |
|---|---|---|
| `shared` | `EmergencyRequest` | Requête sérialisable : ID unique, description, localisation, priorité (1–10), horodatage |
| `shared` | `EmergencyResponse` | Réponse sérialisable : ID de la requête, type de service, statut, message |
| `rmi.interfaces` | `EmergencyGateway` | Interface distante du point d'entrée : `submitEmergency`, `getServiceStatus`, `getTotalRequestsHandled` |
| `rmi.interfaces` | `EmergencyService` | Interface distante des services : `handleEmergency`, `getServiceType`, `isAvailable` |
| `gateway` | `GatewayImpl` | Point d'entrée unique : reçoit, classifie et dispatche les urgences |
| `gateway` | `RequestClassifier` | Algorithme de classification par mots-clés |
| `services` | `AmbulanceServiceImpl` | Urgences médicales et accidents |
| `services` | `FireServiceImpl` | Incendies et explosions |
| `services` | `PoliceServiceImpl` | Crimes et agressions |
| `server` | `RMIServer` | Crée le registre sur le port 1099 et publie les 4 objets distants |
| `client` | `ClientApp` | Application console : saisie de l'urgence et affichage de la réponse |
| `client` | `ClientGUI` | Interface graphique Swing : formulaire, réponse, historique, état des services |
| `utils` | `Logger` | Journalisation horodatée par composant |

### Algorithme de classification
Chaque service possède une liste de mots-clés, en anglais et en français :

- **AMBULANCE** : blood, bleeding, wound, injury, accident, unconscious, hurt, pain, medical, doctor, heart, breathing, sick, collapsed, broken — sang, saigne, blessé, blessure, inconscient, douleur, malade, médecin, cœur, respire, évanoui, cassé
- **FIRE** : fire, smoke, burning, explosion, heat, gas leak, flame, blaze, combustion, ash — feu, incendie, fumée, brûle, fuite de gaz, flamme
- **POLICE** : aggression, crime, violence, fight, hitting, theft, knife, robbery, attack, weapon, burglar, stolen, assault, threat, danger — agression, bagarre, vol, volé, couteau, arme, attaque, menace, cambriolage

Pour chaque mot-clé trouvé dans la description, le service gagne **2 points**. Le service avec le score le plus élevé est choisi. Si aucun mot-clé n'est trouvé, la demande est envoyée par défaut à la **police**.

### Gestion de la priorité
La priorité va de **1** (la plus urgente) à **10** (la moins urgente). Le temps de traitement simulé par le service est de `priorité × 0,5 s` : une urgence de priorité 1 est traitée en 0,5 s, une urgence de priorité 10 en 5 s.

### Accès concurrent
Plusieurs clients peuvent envoyer des urgences en même temps. Les compteurs du Gateway et des services sont donc modifiés dans des méthodes **`synchronized`**, pour qu'un seul thread à la fois puisse les incrémenter.

---

## 🛠️ Technologies

- **Java 11 ou plus** (testé avec JDK 21)
- **Java RMI** : `Remote`, `UnicastRemoteObject`, `LocateRegistry`, `Naming`
- **Sérialisation** : `Serializable`
- **Swing** : interface graphique du client
- **Threads** : `synchronized`, `SwingWorker`
- IntelliJ IDEA / Eclipse, Git, GitHub

---

## 📂 Structure du projet

```
My-Emergency-projetDAR/
├── src/
│   ├── client/
│   │   ├── ClientApp.java
│   │   └── ClientGUI.java
│   ├── gateway/
│   │   ├── GatewayImpl.java
│   │   └── RequestClassifier.java
│   ├── rmi/interfaces/
│   │   ├── EmergencyGateway.java
│   │   └── EmergencyService.java
│   ├── server/
│   │   └── RMIServer.java
│   ├── services/
│   │   ├── AmbulanceServiceImpl.java
│   │   ├── FireServiceImpl.java
│   │   └── PoliceServiceImpl.java
│   ├── shared/
│   │   ├── EmergencyRequest.java
│   │   └── EmergencyResponse.java
│   └── utils/
│       └── Logger.java
├── captures/
├── .gitignore
└── README.md
```

---

## 📦 Installation

```
git clone https://github.com/mariem-touiti/My-Emergency-projetDAR.git
```

### Avec IntelliJ IDEA
1. `File` → `New` → `Project from Version Control…` → coller l'URL du repository → **Clone**.
2. `File` → `Project Structure` → **Project** → choisir un **JDK 11 ou plus**.
3. Clic droit sur `src` → **Mark Directory as** → **Sources Root**.

### En ligne de commande
```
cd src
javac -encoding UTF-8 shared/*.java rmi/interfaces/*.java utils/*.java gateway/*.java services/*.java server/*.java client/*.java
```

---

## 🚀 Exécution

L'ordre est important : **serveur d'abord, puis client**.

### 1. Démarrer le serveur
Exécuter `server.RMIServer` (ou `java server.RMIServer` dans `src`).

Le serveur crée le registre RMI sur le port 1099 et publie :
- `rmi://localhost:1099/EmergencyGateway`
- `rmi://localhost:1099/AmbulanceService`
- `rmi://localhost:1099/FireService`
- `rmi://localhost:1099/PoliceService`

![Serveur RMI](captures/serveur.png)

### 2. Démarrer le client graphique
Exécuter `client.ClientGUI` (ou `java client.ClientGUI` dans `src`). Remplir la description, la localisation et la priorité, puis cliquer sur **Envoyer l'urgence**.
Le bouton **État des services** affiche si chaque service est en ligne (`ONLINE`) ou non.

![Interface graphique](captures/gui.png)

L'appel distant est exécuté dans un `SwingWorker`, pour que la fenêtre ne se bloque pas pendant le traitement de l'urgence.

### 3. (Optionnel) Client console
Exécuter `client.ClientApp` (ou `java client.ClientApp` dans `src`), puis saisir :
- la **description** de l'urgence ;
- la **localisation** ;
- la **priorité** (1 = la plus urgente, 10 = la moins urgente).

Taper `exit` dans la description pour quitter.

![Client](captures/client.png)

### Exemples testés

| Description | Location | Priorité | Service choisi | Réponse |
|---|---|---|---|---|
| `person bleeding heavily need doctor` | Avenue Habib Bourguiba, Sfax | 2 | **AMBULANCE** | Ambulance dispatched… Medical team en route. |
| `building on fire smoke everywhere` | Route de Tunis | 1 | **FIRE** | Fire brigade dispatched… 3 fire trucks en route. |
| `armed robbery with knife` | Centre ville | 3 | **POLICE** | Police units dispatched… 3 patrol cars en route. |
| `quelqu'un saigne, il a besoin d'un médecin` | Sfax | 1 | **AMBULANCE** | Ambulance dispatched… Medical team en route. |
| `incendie dans un immeuble, beaucoup de fumée` | Tunis | 9 | **FIRE** | Fire brigade dispatched… 3 fire trucks en route. |

Le serveur affiche pour chaque demande la classification (`Classified as: …`), le service appelé et la réponse :

![Logs du serveur](captures/logs.png)

### 4. Test sur deux machines
1. Sur la machine serveur, récupérer son adresse IP (`ipconfig`), par exemple `192.168.1.10`.
2. Lancer le serveur avec cette adresse en argument : `java server.RMIServer 192.168.1.10`
   (dans IntelliJ : `Run` → `Edit Configurations…` → `RMIServer` → **Program arguments**).
3. Sur la machine client, lancer le client avec la même adresse : `java client.ClientGUI 192.168.1.10`.
4. Les deux machines doivent être sur le même réseau, et le pare-feu doit autoriser Java.

---

## 🔧 Dépannage

| Problème | Cause | Solution |
|---|---|---|
| `ConnectException: Connection refused` | Le serveur n'est pas démarré | Lancer `RMIServer` avant le client |
| `Port already in use: 1099` | Un ancien serveur tourne encore | Arrêter tous les programmes Java puis relancer |
| `ClassNotFoundException` | Mauvais dossier en ligne de commande | Lancer les commandes depuis `src` |
| Erreur sur `repeat` à la compilation | JDK 8 | Utiliser un JDK 11 ou plus |
| `Connection timed out` sur deux machines | Mauvaise IP ou pare-feu | Vérifier l'IP donnée au serveur et au client, autoriser Java dans le pare-feu |

---

## 📝 Synthèse

MyEmergency montre l'utilisation de **Java RMI** dans une architecture distribuée à plusieurs niveaux. Le client n'appelle qu'un seul objet distant, le **Gateway**, sans connaître les services. Le Gateway classifie la demande puis appelle lui-même le service adapté, ce qui en fait à la fois un **serveur** et un **client RMI**.
Les échanges utilisent des **objets complexes sérialisés** (`EmergencyRequest`, `EmergencyResponse`), et les quatre objets distants sont publiés dans le **RMI Registry**. Grâce à cette séparation, on peut ajouter un nouveau service d'urgence en créant une nouvelle implémentation de `EmergencyService` et en l'enregistrant dans le registre et le Gateway.
Le client graphique Swing rend le système plus simple à utiliser, et la synchronisation des compteurs garantit des résultats corrects lorsque plusieurs clients envoient des urgences en même temps.
