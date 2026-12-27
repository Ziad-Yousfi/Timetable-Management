<div align="center">

<img src="assets/logo.svg" alt="Logo" width="140" />

# Gestion d'Emploi du Temps - EMSI Rabat

<img src="https://img.shields.io/badge/Java%208%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 8+" />
<img src="https://img.shields.io/badge/Swing-5382A1?style=for-the-badge&logo=openjdk&logoColor=white" alt="Swing" />

</div>

[![fr](https://img.shields.io/badge/lang-fr-red.svg)](README_fr.md)
[![en](https://img.shields.io/badge/lang-en-blue.svg)](README.md)

Une application bureau Java légère et simple, construite avec Swing, pour la gestion des emplois du temps universitaires. Cette application implémente une architecture en 4 couches (dao, entities, service, ui) et est conçue pour gérer la logique de planification académique sans dépendance à une base de données externe (utilise le stockage en mémoire pour faciliter les tests).

## Fonctionnalités

*   **Opérations CRUD** : Gérez entièrement les Professeurs, les Groupes d'étudiants et les Séances.
*   **Contraintes Métier** :
    *   **Détection de conflits** : Empêche l'affectation du même professeur ou du même groupe à des créneaux horaires qui se chevauchent.
    *   **Limites d'heures hebdomadaires** : Chaque professeur a une limite maximale d'heures par semaine. Le système empêche toute planification au-delà de ce seuil.
    *   **Matières Dédiées** : Chaque professeur ne peut enseigner que ses matières spécifiques (fournies sous forme de liste séparée par des virgules).
*   **Génération Automatique** : Un algorithme intelligent de génération automatique qui remplit l'emploi du temps hebdomadaire tout en respectant strictement toutes les contraintes (disponibilité, limites d'heures et correspondance des matières).
*   **Interface Emploi du Temps Dynamique** : Une belle grille 2D affichant le planning hebdomadaire pour le groupe sélectionné.
*   **Injection de Données de Test** : Charge automatiquement des données réalistes (6 professeurs, 5 groupes et un emploi du temps partiellement rempli) au démarrage.

## Technologies Utilisées

*   **Langage** : Java (JDK 8 ou supérieur)
*   **Interface Graphique (UI)** : Java Swing (Java standard, aucune bibliothèque externe requise)
*   **Architecture** : Architecture 4 Tiers (`dao`, `service`, `entities`, `ui`)

## Compilation & Exécution

Ce projet utilise le standard Java sans outil de build comme Maven ou Gradle. Vous pouvez le compiler et l'exécuter directement depuis le terminal.

```powershell
# 1. Compiler le projet
javac -encoding UTF-8 Main.java dao/*.java dao/impl/*.java entities/*.java service/*.java ui/*.java

# 2. Exécuter l'application
java Main
```

## Structure du Projet

*   `Main.java` : Le point d'entrée qui lance l'interface de l'application.
*   `entities/` : Les objets métier (POJOs) représentant le domaine (`Professor`, `Group`, `Session`).
*   `dao/` : Les interfaces Data Access Object et leurs implémentations basées sur `ArrayList`.
*   `service/` : La logique métier, la validation des contraintes et l'algorithme de planification automatique.
*   `ui/` : Les panneaux Java Swing pour l'interface utilisateur (`MainFrame`, `TimetablePanel`, etc.).
