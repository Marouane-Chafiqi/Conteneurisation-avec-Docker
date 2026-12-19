# TP15 – Conteneurisation Spring Boot avec Docker et Docker Compose

Prérequis : **Docker Desktop** (Windows/macOS) ou Docker Engine + plugin Compose (Linux).
Java et Maven ne sont **pas** nécessaires : le `Dockerfile` compile le projet dans Docker.

## Démarrage rapide (application + MySQL)
```bash
docker compose up -d --build
docker compose ps                 # mysql-db doit etre "healthy", spring-app "running"
docker compose logs -f spring-app
```
Puis : http://localhost:8080  et  http://localhost:8080/api/products

Ajouter un produit :
```bash
curl -X POST http://localhost:8080/api/products -H "Content-Type: application/json" \
     -d '{"name":"Ecran","price":99.9}'
```

Arrêt :
```bash
docker compose down        # arrete et supprime les conteneurs, GARDE les donnees (volume)
docker compose down -v     # supprime aussi le volume => les donnees sont perdues
```
**Test de persistance :** ajoutez un produit, faites `docker compose down`, puis `docker compose up -d` : il est toujours là.

## Étape 3 du sujet : l'image seule (sans Compose)
```bash
docker build -t ens/springdocker:1.0 .
docker images
docker run -d -p 8080:8080 --name spring-app ens/springdocker:1.0
docker logs -f spring-app
docker stop spring-app && docker rm spring-app
```
⚠️ Lancée seule, l'application n'a pas de MySQL (elle cherche `localhost` *dans* le conteneur) et s'arrête avec une erreur de connexion : c'est normal, c'est exactement ce que Compose résout. Pour un MySQL sur votre machine hôte :
```bash
docker run -d -p 8080:8080 --name spring-app \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://host.docker.internal:3306/demo_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" \
  ens/springdocker:1.0
```
(Linux : ajouter `--add-host=host.docker.internal:host-gateway`.)

## Dockerfile du sujet (version simple)
`Dockerfile.simple` = celui de l'énoncé (copie `target/*.jar`). Il faut compiler avant :
```bash
mvn clean package -DskipTests
docker build -f Dockerfile.simple -t ens/springdocker:1.0 .
```

## phpMyAdmin (extension)
```bash
docker compose --profile tools up -d
```
http://localhost:8081  (utilisateur `root`, mot de passe de `.env`)

## Publier sur Docker Hub (extension)
```bash
docker login
docker tag ens/springdocker:1.0 VOTRE_USER/springdocker:1.0
docker push VOTRE_USER/springdocker:1.0
```

## Problèmes fréquents
| Symptôme | Cause / solution |
|---|---|
| `port is already allocated` (3306) | Un MySQL local occupe 3306 : mettre `MYSQL_PORT=3307` dans `.env` |
| `port is already allocated` (8080) | Mettre `APP_PORT=8082` dans `.env` |
| `Communications link failure` | MySQL pas encore prêt : normalement évité par le healthcheck ; voir `docker compose logs mysql-db` |
| `Public Key Retrieval is not allowed` | Garder `allowPublicKeyRetrieval=true` dans l'URL JDBC |
| Changement de mot de passe sans effet | Le mot de passe est fixé à la **première** création du volume : `docker compose down -v` puis relancer |
| `docker-compose: command not found` | Utiliser `docker compose` (sans tiret) |

## Différences avec l'énoncé (et pourquoi)
- `version: '3.8'` supprimé : obsolète avec Compose v2 (provoque un avertissement).
- **Healthcheck MySQL + `condition: service_healthy`** : `depends_on` seul ne garantit que l'ordre de *démarrage*, pas que MySQL accepte les connexions (l'app plantait au démarrage).
- **`build: .`** dans Compose : plus besoin de construire l'image à la main avant.
- **Dockerfile multi-stage** (build + JRE) : image plus légère, pas de Maven requis, application non exécutée en root.
- **Mot de passe et ports dans `.env`** plutôt qu'en dur.
- `allowPublicKeyRetrieval=true&useSSL=false` dans l'URL : requis avec MySQL 8 pour l'utilisateur root.
- Jeu de données inséré **seulement si la table est vide** (sinon doublons à chaque redémarrage).
