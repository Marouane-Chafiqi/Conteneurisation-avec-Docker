# =====================================================================
# Dockerfile multi-stage : compile DANS Docker puis produit une image legere
#   docker build -t ens/springdocker:1.0 .
# =====================================================================

# ---------- Etape 1 : build (Maven + JDK 17) ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# On copie d'abord le pom.xml : les dependances sont mises en cache tant que le pom ne change pas
COPY pom.xml .
RUN mvn -q dependency:go-offline

COPY src ./src
RUN mvn -q clean package -DskipTests

# ---------- Etape 2 : image finale (JRE seulement, plus petite) ----------
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Bonne pratique : ne pas executer l'application en root
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

COPY --from=build /build/target/springdocker-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

# "exec" pour que java recoive SIGTERM (docker stop = arret propre)
# JAVA_OPTS permet de regler la JVM : -e JAVA_OPTS="-Xmx256m"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
