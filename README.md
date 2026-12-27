<div align="center">

<img src="assets/logo.svg" alt="Logo" width="140" />

# Timetable Management - EMSI Rabat

<img src="https://img.shields.io/badge/Java%208%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 8+" />
<img src="https://img.shields.io/badge/Swing-5382A1?style=for-the-badge&logo=openjdk&logoColor=white" alt="Swing" />

</div>

[![fr](https://img.shields.io/badge/lang-fr-red.svg)](README_fr.md)
[![en](https://img.shields.io/badge/lang-en-blue.svg)](README.md)

A simple, lightweight Java desktop application built using Swing for managing university timetables. This application implements a 4-layer architecture (dao, entities, service, ui) and is designed to handle core academic scheduling logic without external database dependencies (uses in-memory storage for easy testing).

## Features

*   **CRUD Operations**: Fully manage Professors, Student Groups, and Sessions.
*   **Business Constraints**:
    *   **Conflict Detection**: Prevents assigning the same professor or the same group to overlapping time slots.
    *   **Weekly Hour Limits**: Each professor has a maximum weekly hour limit. The system prevents scheduling beyond this threshold.
    *   **Dedicated Subjects**: Each professor can only teach their specific subjects (provided as a comma-separated list).
*   **Automatic Generation**: An intelligent auto-generation algorithm that fills the weekly schedule while strictly respecting all constraints (availability, hour limits, and subject matching).
*   **Dynamic Timetable UI**: A beautiful 2D grid displaying the weekly schedule for any selected group.
*   **Test Data Injection**: Automatically pre-loads realistic data (6 professors, 5 groups, and a partially filled timetable) upon startup.

## Technologies Used

*   **Language**: Java (JDK 8 or higher)
*   **UI Framework**: Java Swing (Core Java, no external libraries required)
*   **Architecture**: 4-Tier Architecture (`dao`, `service`, `entities`, `ui`)

## Compilation & Execution

This project uses standard Java without a build tool like Maven or Gradle. You can compile and run it directly from the terminal.

```powershell
# 1. Compile the project
javac -encoding UTF-8 Main.java dao/*.java dao/impl/*.java entities/*.java service/*.java ui/*.java

# 2. Run the application
java Main
```

## Project Structure

*   `Main.java`: The entry point that launches the application UI.
*   `entities/`: Plain Old Java Objects (POJOs) representing domain models (`Professor`, `Group`, `Session`).
*   `dao/`: Data Access Object interfaces and their `ArrayList`-based implementations.
*   `service/`: Business logic, constraint validation, and the automatic scheduling algorithm.
*   `ui/`: Java Swing panels for the user interface (`MainFrame`, `TimetablePanel`, etc.).
