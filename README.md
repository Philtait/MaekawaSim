# Distributed Mutual Exclusion Simulation

**ICS 4104: Distributed Systems — CAT 2 Research Presentation**
Strathmore University, School of Computing and Engineering Sciences

## Overview

This project simulates four distributed mutual exclusion algorithms:

1. **Centralized** — One coordinator manages all requests
2. **Lamport** — Permission based using Lamport timestamps
3. **Ricart-Agrawala** — Optimized permission based, no RELEASE needed
4. **Maekawa** — Quorum based, most message efficient

## Message Complexity Comparison

| Algorithm | Messages per CS | Type |
|---|---|---|
| Centralized | 3 | Token |
| Lamport | 3(N-1) | Permission |
| Ricart-Agrawala | 2(N-1) | Permission |
| Maekawa | 3√N | Quorum |

## How to Run

### Option 1 — Run with Java directly

Make sure Java 17 or higher is installed then from
the root folder run:

```bash
javac Centralized/CentralizedMutex.java
java Centralized.CentralizedMutex

javac Lamport/LamportMutex.java
java Lamport.LamportMutex

javac RicartAgrawala/RicartMutex.java
java RicartAgrawala.RicartMutex

javac Maekawa/MaekawaMutex.java
java Maekawa.MaekawaMutex
```

### Option 2 — Run with Docker (no Java needed)

Make sure Docker Desktop is installed then run:

```bash
docker build -t maekawasim .
docker run maekawasim
```

All four algorithms will run automatically.

## Author

Philip Tait
Strathmore University
ICS 4104 Distributed Systems