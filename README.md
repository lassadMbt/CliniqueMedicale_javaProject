# Clinique El Mrabet – Système de Gestion Médicale

Application desktop de gestion médicale développée en Java 21 avec JavaFX 21 et SQLite.  
Le projet utilise une architecture MVC + DAO et intègre plusieurs APIs externes pour enrichir les fonctionnalités médicales.

---

## Fonctionnalités

### Gestion des Patients
- Ajouter un patient
- Modifier / supprimer un patient
- Historique médical
- Persistance SQLite

### Gestion des Médecins
- Médecins généralistes et spécialistes
- Gestion des spécialités
- Consultation des agendas

### Gestion des Rendez-vous
- Planification des RDV
- Détection automatique des conflits horaires
- Annulation et suivi des statuts
- Historique des consultations

### Consultations
- Génération d’ordonnances
- Notes médicales
- Sauvegarde automatique dans SQLite
- Citations motivantes via ZenQuotes API

### APIs Externes
- OpenFDA → Informations médicaments
- MyMemory → Traduction EN → FR
- ZenQuotes → Citations médicales

### Export
- Export CSV des patients
- Export CSV des médecins
- Export CSV des rendez-vous

---

# Technologies Utilisées

| Technologie | Version |
|---|---|
| Java | 21 |
| JavaFX | 21 |
| SQLite | 3 |
| JDBC SQLite | sqlite-jdbc |
| Architecture | MVC + DAO |
| IDE | IntelliJ IDEA |

---

# Architecture du Projet

```text
CliniqueMedicale/
│
├── src/
│   ├── model/
│   ├── service/
│   ├── ui/
│   ├── interfaces/
│   ├── exceptions/
│   └── main/
│
├── lib/
│   └── sqlite-jdbc.jar
│
├── data/
│   └── exports CSV
│
├── clinique.db
└── run.bat
```

---

# Installation

## 1. Cloner le projet

```bash
git clone https://github.com/your-username/CliniqueMedicale.git
cd CliniqueMedicale
```

---

## 2. Ajouter SQLite JDBC

Télécharger le driver JDBC SQLite :

https://github.com/xerial/sqlite-jdbc

Créer un dossier :

```text
lib/
```

Puis ajouter :

```text
sqlite-jdbc-x.x.x.jar
```

Dans IntelliJ :

```text
File
→ Project Structure
→ Libraries
→ +
→ Java
→ sélectionner sqlite-jdbc.jar
→ OK
```

---

# Lancement du Projet

## Depuis IntelliJ

Lancer :

```text
main/Main.java
```

ou

```text
ui/App.java
```

---

# Base de Données SQLite

Le fichier :

```text
clinique.db
```

est créé automatiquement au premier lancement.

### Tables principales
- patients
- medecins
- rendez_vous
- historique_medical

---

# Exemple de Connexion SQLite

```java
String url = "jdbc:sqlite:clinique.db";
Connection conn = DriverManager.getConnection(url);
```

---

# APIs Intégrées

| API | Utilisation |
|---|---|
| OpenFDA | Recherche médicaments |
| ZenQuotes | Citations motivantes |
| MyMemory | Traduction automatique |

---

# Fonctionnement Offline

Même sans internet :
- SQLite continue de fonctionner
- Les données restent sauvegardées
- Une liste locale de médicaments est utilisée

---

# Concepts Java Utilisés

- Programmation Orientée Objet
- Héritage
- Polymorphisme
- Interfaces
- Exceptions personnalisées
- Collections Java
- Pattern DAO
- Pattern Singleton
- JavaFX UI
- JDBC
- APIs REST

---

# Captures d’Écran

Ajouter ici :
- Dashboard
- Gestion Patients
- Gestion RDV
- Statistiques
- OpenFDA Autocomplete

---

# Auteurs

Projet réalisé dans le cadre du module Java POO 2025–2026.

Université – Faculté des Sciences  
Département Informatique

---

# Licence

Projet académique destiné à l’apprentissage de Java, JavaFX et SQLite.
