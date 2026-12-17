# Exécution conteneurisée (Docker)

Ce document décrit comment construire et lancer TaskFlow dans un conteneur Docker, et les vérifications faites pour l'issue #58 (Volet C du MP3).

Environnement de test : macOS sur puce Apple Silicon (arm64), Docker Desktop (Docker 29.9.3), 2026-12-13.

## 1. Prérequis

- Docker Desktop installé et démarré.
- Le dépôt cloné, avec le Maven Wrapper (`mvnw`) et le dossier `.mvn/`.
- Aucun fichier `.env` n'est nécessaire : `compose.yaml` le déclare avec `required: false`. Un modèle est fourni dans `.env.example`.

## 2. Construction de l'image

```bash
docker build -t taskflow:1.2.0 .
```

Le `Dockerfile` fonctionne en deux étapes :

1. une image JDK 17 (`eclipse-temurin:17-jdk-alpine`) compile le projet avec `./mvnw clean package` et produit le Fat-JAR ;
2. une image JRE 17 (`eclipse-temurin:17-jre-alpine`) ne garde que le JAR et l'exécute avec un utilisateur non-root (`10001`).

Le `.dockerignore` exclut notamment `.git/`, `.github/`, `target/`, `logs/`, `exports/`, `docs/`, `verification/` et `.env`. Le Dockerfile ne copie que `.mvn/`, `mvnw`, `pom.xml` et `src/` : aucun secret n'est embarqué dans l'image.

Résultat observé : image `taskflow:1.2.0` dont le contenu fait 88,7 Mo (304 Mo d'espace disque utilisé). La première construction a pris environ 5 minutes (téléchargement des images et des dépendances Maven, plus l'émulation décrite à la section 7).

## 3. Lancement interactif

```bash
docker run -it --rm --platform linux/amd64 -v taskflow-donnees:/data taskflow:1.2.0
```

L'option `-it` est nécessaire, car l'application est interactive. Le menu s'affiche dans le terminal. Au premier lancement, avec un volume vide, l'application indique « Aucune donnée préexistante : démarrage avec une liste de tâches vide ».

## 4. Persistance des données (volume nommé)

Les tâches sont enregistrées dans `/data/taches.csv` (variable `TASKFLOW_DONNEES`). Le volume nommé `taskflow-donnees` est monté sur `/data`.

Vérification :

1. premier lancement : ajout d'une tâche (option 1), sauvegarde (option 9), puis sortie (option 0) ;
2. le conteneur est supprimé (`--rm`) ;
3. deuxième lancement avec la même commande : l'application affiche « Données rechargées avec succès : 1 tâche(s) présente(s) ».

Les données survivent donc à la suppression du conteneur.

## 5. Récupération des exports Excel (montage de dossier)

Les exports sont écrits dans `/exports` (variable `TASKFLOW_EXPORTS`). Pour les récupérer sur la machine hôte, on monte un dossier local :

```bash
mkdir -p exports
docker run -it --rm --platform linux/amd64 \
  -v taskflow-donnees:/data \
  -v "$(pwd)/exports:/exports" \
  taskflow:1.2.0
```

Dans l'application, l'export Excel est l'option `10` (elle n'est pas affichée dans le menu). Le chemin proposé par défaut est `/exports/taches.xlsx`.

Résultat observé : « Exportation réussie : 1 tâche(s) exportée(s) dans le fichier /exports/taches.xlsx », et le fichier `exports/taches.xlsx` (3558 octets) est présent sur la machine hôte. Le dossier `exports/` est ignoré par Git (`.gitignore`).

## 6. Avec Docker Compose

```bash
docker compose run --rm taskflow
```

`compose.yaml` reprend la même configuration : image `taskflow:1.2.0`, volume `taskflow-donnees` sur `/data`, dossier `./exports` sur `/exports`, mode interactif (`stdin_open` et `tty`).

Remarque : Compose préfixe le nom du volume avec le nom du projet (par exemple `taskflow-inf1763---01-groupe--2_taskflow-donnees`). Ce volume est donc distinct de celui utilisé avec `docker run` ci-dessus, et il est vide au premier lancement. La persistance a aussi été vérifiée avec Compose (ajout, sauvegarde, sortie, puis relance).

## 7. Mac Apple Silicon (arm64) : option `--platform`

Sur un Mac à puce Apple Silicon, la construction échoue avec :

```
ERROR: failed to solve: eclipse-temurin:17-jdk-alpine: ... no match for platform in manifest: not found
```

Les images Alpine utilisées par le Dockerfile ne sont pas disponibles pour arm64. Contournement : forcer l'architecture Intel (émulée), sans modifier le Dockerfile.

```bash
docker build --platform linux/amd64 -t taskflow:1.2.0 .
DOCKER_DEFAULT_PLATFORM=linux/amd64 docker compose run --rm taskflow
```

C'est l'origine de l'option `--platform linux/amd64` dans les commandes de ce document. Sur Windows ou Linux en architecture Intel/AMD, elle n'est pas nécessaire.
