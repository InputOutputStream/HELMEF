# Étape 1 : Construire l'application Android
FROM openjdk:17-jdk-slim AS build

# Installer les outils nécessaires
RUN apt-get update && apt-get install -y wget unzip && apt-get clean

# Définir le répertoire de travail
WORKDIR /app

# Copier tous les fichiers du projet
COPY . .

# Rendre le wrapper Gradle exécutable
RUN chmod +x ./gradlew

# Résoudre les dépendances
RUN ./gradlew dependencies

# Construire l'APK avec stacktrace pour plus de détails en cas d'erreur
RUN ./gradlew assembleRelease --stacktrace

# Étape 2 : Servir l'application avec Nginx
FROM nginx:alpine AS stage-1

# Définir le répertoire de travail pour Nginx
WORKDIR /usr/share/nginx/html

# Copier l'APK depuis l'étape de construction
COPY --from=build /app/release/app-release.apk .

ENV ANDROID_HOME \\Users\\Scorpion\\AppData\\Local\\Android\\Sdk
ENV PATH $ANDROID_HOME/platform-tools:$ANDROID_HOME/tools/bin:$PATH

# Exposer le port 80 pour Nginx
EXPOSE 80

# Démarrer Nginx
CMD ["nginx", "-g", "daemon off;"]

