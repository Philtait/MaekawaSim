# Use official Java 21 image as base
FROM eclipse-temurin:21-jdk

# Set working directory inside container
WORKDIR /app

# Copy all source files into container
COPY Centralized/ ./Centralized/
COPY Lamport/ ./Lamport/
COPY RicartAgrawala/ ./RicartAgrawala/
COPY Maekawa/ ./Maekawa/

# Compile all four algorithms from root
RUN javac Centralized/CentralizedMutex.java
RUN javac Lamport/LamportMutex.java
RUN javac RicartAgrawala/RicartMutex.java
RUN javac Maekawa/MaekawaMutex.java

# Run all four from root using classpath flag
CMD ["sh", "-c", "\
  echo '' && \
  echo '########################################' && \
  echo '#  DISTRIBUTED MUTUAL EXCLUSION SIM    #' && \
  echo '#  ICS 4104 - Strathmore University    #' && \
  echo '########################################' && \
  echo '' && \
  echo '========================================' && \
  echo '  ALGORITHM 1: CENTRALIZED              ' && \
  echo '  Messages per CS entry: 3              ' && \
  echo '========================================' && \
  java -cp /app/Centralized CentralizedMutex && \
  echo '' && \
  echo '========================================' && \
  echo '  ALGORITHM 2: LAMPORT                  ' && \
  echo '  Messages per CS entry: 3(N-1)         ' && \
  echo '========================================' && \
  java -cp /app Lamport.LamportMutex && \
  echo '' && \
  echo '========================================' && \
  echo '  ALGORITHM 3: RICART-AGRAWALA          ' && \
  echo '  Messages per CS entry: 2(N-1)         ' && \
  echo '========================================' && \
  java -cp /app RicartAgrawala.RicartMutex && \
  echo '' && \
  echo '========================================' && \
  echo '  ALGORITHM 4: MAEKAWA                  ' && \
  echo '  Messages per CS entry: 3*sqrt(N)      ' && \
  echo '========================================' && \
  java -cp /app Maekawa.MaekawaMutex && \
  echo '' && \
  echo '########################################' && \
  echo '#  ALL ALGORITHMS COMPLETE             #' && \
  echo '#  Centralized : 3 messages            #' && \
  echo '#  Lamport     : 3(N-1) messages       #' && \
  echo '#  Ricart      : 2(N-1) messages       #' && \
  echo '#  Maekawa     : 3*sqrt(N) messages    #' && \
  echo '########################################' \
"]