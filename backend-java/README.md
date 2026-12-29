# StudyPlan - Backend Java + SQLite

Backend REST pour l'application Android StudyPlan, écrit en **Java 17** avec **SQLite**.
Mêmes routes et mêmes réponses JSON que la version Node.js (`../backend/`).

## Technologies

- Java 17 (`com.sun.net.httpserver.HttpServer`, intégré au JDK)
- SQLite via `sqlite-jdbc` 3.47.1.0 (dans `lib/`)
- Gson 2.11.0 pour lire et écrire le JSON (dans `lib/`)
- Les fichiers `lib/*.jar` sont déjà fournis : pas besoin de Maven ni de Gradle.

## Lancer le serveur

Prérequis : JDK 17 ou plus (`java -version`).

Sous Windows (invite de commandes ou PowerShell) :

```bat
cd backend-java
run.bat
```

Sous Git Bash / Linux / macOS :

```bash
cd backend-java
./run.sh
```

Ou à la main :

```bash
javac -encoding UTF-8 -cp "lib/*" -d out src/main/java/com/studyplan/backend/*.java
java -cp "out;lib/*" com.studyplan.backend.Main      # Windows
java -cp "out:lib/*" com.studyplan.backend.Main      # Linux / macOS
```

Le serveur écoute sur `http://127.0.0.1:3000`. Variables possibles : `PORT`, `DB_PATH`
(par défaut `studyplan.db` dans le dossier courant).

## Routes

| Méthode | Route                      | Description                |
|---------|----------------------------|----------------------------|
| GET     | `/api/taches`              | Liste des tâches           |
| GET     | `/api/taches/{id}`         | Détail d'une tâche         |
| POST    | `/api/taches`              | Ajouter une tâche          |
| PUT     | `/api/taches/{id}`         | Modifier une tâche         |
| PATCH   | `/api/taches/{id}/terminer`| Marquer comme terminée     |
| DELETE  | `/api/taches/{id}`         | Supprimer une tâche        |

`titre`, `matiere` et `date` sont obligatoires. La date doit être au format `JJ/MM/AAAA`.

## Structure du code

- `Main.java` : point d'entrée (lit `PORT` et `DB_PATH`, démarre le serveur).
- `ApiServer.java` : serveur HTTP, routage, validation, réponses JSON, erreurs.
- `Database.java` : connexion SQLite, création de la table `taches`, CRUD avec requêtes paramétrées.
- `Tache.java` : modèle d'une tâche et conversion en JSON.

## Exemples

```bash
curl -X POST http://127.0.0.1:3000/api/taches \
  -H "Content-Type: application/json" \
  -d '{"titre":"Réviser les maths","matiere":"Mathématiques","date":"30/12/2026"}'

curl http://127.0.0.1:3000/api/taches
curl -X PATCH http://127.0.0.1:3000/api/taches/1/terminer
curl -X DELETE http://127.0.0.1:3000/api/taches/1
```
