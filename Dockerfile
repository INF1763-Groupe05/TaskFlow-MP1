
# Image officielle contenant l'environnement d'execution Java 21
FROM eclipse-temurin:21-jre@sha256:29a28010cbba870b62ada5c495c258393aef8476c9ba886059de4901024bbd6b

# Repertoire de travail dans le conteneur
WORKDIR /app

# Chemin du JAR executable genere par Maven
ARG JAR_FILE=target/taskflow-1.2.0-SNAPSHOT.jar

# Copier l'application dans l'image
COPY ${JAR_FILE} /app/taskflow.jar

# Lancer TaskFlow au demarrage du conteneur
ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
