# 🚑 MyEmergency – Système distribué de gestion des urgences

**Technologies réparties :** Java RMI + JNDI
**Matière :** Développement d'applications réparties — LSI 3 (2026–2027), Faculté des Sciences de Sfax

---

## 🎯 À propos

### Problématique
Dans une centrale d'urgence, chaque appel doit arriver rapidement au bon service : une ambulance pour un blessé, les pompiers pour un incendie, la police pour une agression. Un mauvais routage fait perdre un temps précieux.

### Solution
MyEmergency est une application répartie en Java. Le client envoie une urgence à un **Gateway distant**, qui **classifie automatiquement** la demande par mots-clés puis la transmet au **service distant** adapté (Ambulance, Pompiers ou Police). Tous les objets distants sont publiés et retrouvés dans un **annuaire via JNDI**.

### Fonctionnalités
- ✅ Classification automatique des urgences (mots-clés en anglais et en français)
- ✅ Routage vers le service adapté avec **Java RMI**
- ✅ Enregistrement et recherche des objets distants avec **JNDI**
- ✅ Échange d'objets sérialisés (`EmergencyRequest`, `EmergencyResponse`)
- ✅ Traitement plus rapide pour les urgences prioritaires
- ✅ Plusieurs clients en même temps (compteurs `synchronized`)
- ✅ Interface graphique **Swing** + client console + **site web** de présentation et de simulation
- ✅ Fonctionne en local ou sur deux machines du même réseau
- ✅ Journalisation horodatée de toutes les opérations

---

## 🛠️ Technologies utilisées

| Technologie | Utilisation dans le projet |
|---|---|
| **Java RMI** | Interfaces distantes (`EmergencyGateway`, `EmergencyService`), objets distants (`UnicastRemoteObject`), registre RMI sur le port 1099, appels distants `submitEmergency()` et `handleEmergency()` |
| **JNDI** | Annuaire des objets distants : `InitialContext`, `rebind()` côté serveur, `lookup()` côté Gateway et client, configuration dans `src/jndi.properties` |
| **Sérialisation** | `EmergencyRequest` et `EmergencyResponse` implémentent `Serializable` |
| **Threads** | `synchronized` sur les compteurs partagés, `SwingWorker` pour l'appel distant dans l'interface |
| **Swing** | Interface graphique du client (`ClientGUI`) |
| **HTML / CSS / JavaScript** | Site web de présentation et de simulation (`WEB-APP/site-urgence`) |
| **Git / GitHub** | Gestion de version et travail en binôme |

---

## 💡 Justification des choix technologiques

### Pourquoi Java RMI ?
- Le système repose sur des **appels de méthodes** entre composants : le client demande au Gateway de traiter une urgence, le Gateway demande à un service d'intervenir. RMI permet d'appeler ces méthodes à distance **comme des méthodes locales**, sans écrire de protocole d'échange.
- Les urgences sont des **objets complexes** (ID, description, lieu, priorité, date). RMI les transmet directement grâce à la sérialisation, alors qu'avec des sockets il faudrait les découper en chaînes ou en octets.
- Les **interfaces distantes** jouent le rôle de **contrat** : le client ne connaît que `EmergencyGateway`, jamais les classes d'implémentation.
- Chaque appel RMI est traité dans un thread du serveur : **plusieurs clients** peuvent envoyer des urgences en même temps.

### Pourquoi JNDI ?
- JNDI fournit une **interface standard d'annuaire** : le code utilise `InitialContext`, `rebind()` et `lookup()` avec des **noms logiques** (`EmergencyGateway`, `FireService`…), sans adresse `rmi://` écrite en dur dans les classes.
- La configuration de l'annuaire (type et adresse) est **séparée du code**, dans `src/jndi.properties`. On peut changer d'annuaire ou de machine sans modifier les classes métier.
- Le **Gateway** utilise JNDI pour **retrouver dynamiquement** le service choisi par la classification : ajouter un service revient à l'enregistrer sous un nouveau nom.

### Pourquoi un Gateway ?
- Le client n'a **qu'un seul point d'entrée**. Il ne connaît ni le nombre ni l'emplacement des services.
- La logique de décision (classification) est **centralisée** au même endroit.
- Le système est **extensible** : un nouveau service (protection civile, SAMU…) s'ajoute côté serveur sans changer le client.

### Comment les technologies interagissent
1. `RMIServer` crée le **registre RMI** (port 1099), qui sert d'**annuaire à JNDI**.
2. Le serveur publie les 4 objets distants **via JNDI** (`ctx.rebind`).
3. Le client retrouve le Gateway **via JNDI** (`ctx.lookup`) et reçoit un **stub RMI**.
4. Le client appelle `submitEmergency()` : la requête voyage par **RMI**.
5. Le Gateway classifie, retrouve le service **via JNDI**, puis l'appelle par **RMI** (`handleEmergency()`).
6. La réponse remonte par **RMI** jusqu'au client.

**Répartition des rôles :** JNDI s'occupe de **trouver** les objets distants, RMI s'occupe de **communiquer** avec eux. Le Gateway est à la fois **serveur RMI** (pour le client) et **client RMI** (pour les services).

### Pourquoi pas les autres technologies du cours ?
- **Sockets TCP/UDP** : il faudrait définir un protocole et sérialiser les objets à la main ; RMI est plus adapté à des appels de méthodes entre objets Java.
- **CORBA** : utile pour faire communiquer des langages différents ; ici tout le système est en Java, et CORBA impose le JDK 8 et un fichier IDL en plus.
- **JMS** : adapté aux messages asynchrones et à la diffusion ; ici le client attend une **réponse immédiate** du service (requête / réponse synchrone). JMS est proposé comme évolution pour les notifications (voir plus bas).

---

## 🏗️ Architecture

```
┌──────────────────┐
│     Client       │  ClientGUI (Swing) / ClientApp (console)
└────────┬─────────┘
         │ 1. JNDI : ctx.lookup("EmergencyGateway")
         ▼
┌──────────────────────────────────────┐
│  Annuaire JNDI = RMI Registry (1099) │
│  EmergencyGateway · AmbulanceService │
│  FireService · PoliceService         │
└────────┬─────────────────────────────┘
         │ 2. RMI : submitEmergency(request)
         ▼
┌──────────────────┐  3. classify()  ┌───────────────────┐
│   GatewayImpl    │ ──────────────▶ │ RequestClassifier │
└────────┬─────────┘                 └───────────────────┘
         │ 4. JNDI : ctx.lookup(service) + RMI : handleEmergency(request)
         ▼
┌──────────────────────────────────────────────┐
│ AmbulanceServiceImpl · FireServiceImpl ·     │
│ PoliceServiceImpl                            │
└────────┬─────────────────────────────────────┘
         │ 5. EmergencyResponse
         ▼
      Gateway ──▶ Client
```

---

## 🧩 Composants

| Package | Classe / fichier | Rôle |
|---|---|---|
| `shared` | `EmergencyRequest` | Requête sérialisable : ID unique, description, localisation, priorité (1–10), horodatage |
| `shared` | `EmergencyResponse` | Réponse sérialisable : ID de la requête, type de service, statut, message |
| `rmi.interfaces` | `EmergencyGateway` | Interface distante du point d'entrée : `submitEmergency`, `getServiceStatus`, `getTotalRequestsHandled` |
| `rmi.interfaces` | `EmergencyService` | Interface distante des services : `handleEmergency`, `getServiceType`, `isAvailable` |
| `gateway` | `GatewayImpl` | Reçoit, classifie et transmet les urgences ; retrouve les services via JNDI |
| `gateway` | `RequestClassifier` | Algorithme de classification par mots-clés |
| `services` | `AmbulanceServiceImpl`, `FireServiceImpl`, `PoliceServiceImpl` | Traitent l'urgence et renvoient la réponse |
| `server` | `RMIServer` | Crée le registre et publie les 4 objets distants via JNDI |
| `client` | `ClientGUI` | Interface graphique Swing : formulaire, suivi des étapes, réponse, compteurs, historique |
| `client` | `ClientApp` | Client console |
| `utils` | `JNDIConfig` | Création du contexte JNDI et noms JNDI des objets distants |
| `utils` | `Logger` | Journalisation horodatée par composant |
| `src` | `src/jndi.properties` | Configuration JNDI (fabrique de contexte du registre RMI, adresse) |

### Algorithme de classification
Chaque service possède une liste de mots-clés, en anglais et en français :

- **AMBULANCE** : blood, bleeding, wound, injury, accident, unconscious, hurt, pain, medical, doctor, heart, breathing, sick, collapsed, broken — sang, saigne, blessé, blessure, inconscient, douleur, malade, médecin, cœur, respire, évanoui, cassé
- **FIRE** : fire, smoke, burning, explosion, heat, gas leak, flame, blaze, combustion, ash — feu, incendie, fumée, brûle, fuite de gaz, flamme
- **POLICE** : aggression, crime, violence, fight, hitting, theft, knife, robbery, attack, weapon, burglar, stolen, assault, threat, danger — agression, bagarre, vol, volé, couteau, arme, attaque, menace, cambriolage

Chaque mot-clé trouvé donne **2 points** au service. Le service avec le meilleur score est choisi. Sans aucun mot-clé, la demande part par défaut à la **police**.

### Gestion de la priorité
La priorité va de **1** (la plus urgente) à **10**. Le temps de traitement simulé est de `priorité × 0,5 s` : 0,5 s pour une priorité 1, 5 s pour une priorité 10.

### Accès concurrent
Plusieurs clients peuvent envoyer des urgences en même temps. Les compteurs du Gateway et des services sont modifiés dans des méthodes **`synchronized`**.

---

## 📂 Structure du projet

```
My-Emergency-projetDAR/
├── src/
│   ├── jndi.properties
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
│       ├── JNDIConfig.java
│       └── Logger.java
├── WEB-APP/site-urgence/
│   ├── index.html
│   ├── simulation.html
│   └── styles.css
├── captures/
├── .gitignore
└── README.md
```

---

## 📦 Installation

```
git clone https://github.com/mariem-touiti/My-Emergency-projetDAR.git
```

**Prérequis :** JDK 11 ou plus (testé avec JDK 21).

### Avec IntelliJ IDEA
1. `File` → `New` → `Project from Version Control…` → coller l'URL du repository → **Clone**.
2. `File` → `Project Structure` → **Project** → choisir un **JDK 11 ou plus**.
3. Clic droit sur `src` → **Mark Directory as** → **Sources Root** (le fichier `src/jndi.properties` doit rester dans `src`).

### En ligne de commande
```
cd src
javac -encoding UTF-8 shared/*.java rmi/interfaces/*.java utils/*.java gateway/*.java services/*.java server/*.java client/*.java
```

---

## 🚀 Lancement

L'ordre est important : **serveur d'abord, puis client**.

### 1. Démarrer le serveur
Exécuter `server.RMIServer` (ou `java server.RMIServer` dans `src`).
Le serveur crée le registre sur le port 1099 et publie via JNDI : `EmergencyGateway`, `AmbulanceService`, `FireService`, `PoliceService`.

![Serveur](captures/serveur.png)

### 2. Démarrer le client graphique
Exécuter `client.ClientGUI` (ou `java client.ClientGUI` dans `src`).
Remplir la description, la localisation et la priorité, puis cliquer sur **Envoyer l'urgence**. Le bouton **État des services** indique si chaque service est en ligne.

![Interface graphique](captures/gui.png)

### 3. (Optionnel) Client console
Exécuter `client.ClientApp`, puis saisir la description, la localisation et la priorité. Taper `exit` pour quitter.

### 4. Site web
Ouvrir `WEB-APP/site-urgence/index.html` dans un navigateur. Le site présente le projet et propose une **simulation** qui reprend le même algorithme de classification (sans appel RMI réel, un navigateur ne pouvant pas appeler RMI directement).

### 5. Test sur deux machines
1. Sur la machine serveur, récupérer son adresse IP (`ipconfig`), par exemple `192.168.1.10`.
2. Lancer le serveur avec cette adresse en argument : `java server.RMIServer 192.168.1.10`
   (dans IntelliJ : `Run` → `Edit Configurations…` → **Program arguments**).
3. Sur la machine client : `java client.ClientGUI 192.168.1.10`.
4. Les deux machines doivent être sur le même réseau, et le pare-feu doit autoriser Java.

### Exemples testés

| Description | Lieu | Priorité | Service |
|---|---|---|---|
| `building on fire, smoke everywhere` | Sfax | 2 | **FIRE** |
| `person bleeding heavily, need a doctor` | Sfax | 1 | **AMBULANCE** |
| `armed robbery with a knife` | Centre ville | 3 | **POLICE** |
| `quelqu'un saigne, il a besoin d'un médecin` | Sakiet Ezzit | 1 | **AMBULANCE** |
| `incendie dans un immeuble, beaucoup de fumée` | Tunis | 9 | **FIRE** |
| `strange noise in the street` | Rue de Tunis | 8 | **POLICE** (par défaut) |

---

## 🔧 Dépannage

| Problème | Cause | Solution |
|---|---|---|
| `ConnectException: Connection refused` | Le serveur n'est pas démarré | Lancer `RMIServer` avant le client |
| `Port already in use: 1099` | Un ancien serveur tourne encore | Arrêter tous les programmes Java puis relancer |
| `NoInitialContextException` | `src/jndi.properties` introuvable | Vérifier qu'il est dans `src` (racine du classpath) |
| `NameNotFoundException` | Objet non enregistré dans l'annuaire | Vérifier que le serveur a bien démarré sans erreur |
| Erreur sur `repeat` à la compilation | JDK 8 | Utiliser un JDK 11 ou plus |
| `Connection timed out` sur deux machines | Mauvaise IP ou pare-feu | Vérifier l'IP, autoriser Java dans le pare-feu |

---

## 🔭 Améliorations possibles
- **JMS** (ActiveMQ) : publier chaque urgence sur un Topic pour notifier en temps réel un tableau de bord de supervision.
- Persistance de l'historique dans une base de données.
- Classification plus fine (analyse de phrases, apprentissage automatique).
- Authentification des opérateurs et communication sécurisée (SSL).

---

## 📝 Synthèse

MyEmergency combine **Java RMI** et **JNDI** dans une architecture distribuée à plusieurs niveaux. JNDI sert à **publier et retrouver** les objets distants par leur nom, sans adresse écrite dans le code ; RMI sert à **appeler leurs méthodes à distance** et à échanger des objets sérialisés.
Le client ne connaît qu'un seul objet, le **Gateway**, qui classifie la demande puis appelle lui-même le service adapté : il est à la fois serveur et client RMI. Cette organisation rend le système **extensible** (ajout d'un service sans toucher au client) et supporte **plusieurs clients simultanés** grâce à la synchronisation.
