# ─── ÉTAPE 1 : Compilation avec Maven ───
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copier d'abord le pom.xml seul (optimisation cache Docker)
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Télécharger les dépendances (mise en cache si pom.xml ne change pas)
RUN mvn dependency:go-offline -B

# Copier le code source
COPY src ./src

# Compiler le projet (sans exécuter les tests, pour aller plus vite)
RUN mvn clean package -DskipTests

# ─── ÉTAPE 2 : Image finale légère (juste le jar) ───
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copier uniquement le .jar généré à l'étape précédente
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081

CMD ["java", "-jar", "app.jar"]