# EduStream — prototype de la partie B (sujet 4, e-learning)

Plateforme d'enseignement en ligne : cours, examens en ligne, correction et publication des notes.
Le prototype implémente la vue logique du dossier de la partie A : **quatre microservices Spring Boot
derrière une API Gateway, chacun avec sa base MySQL, reliés par des événements RabbitMQ**.

- Catalogue des événements, schéma RabbitMQ et conformité au dossier : [`docs/evenements-et-topologie.md`](docs/evenements-et-topologie.md)
- Requêtes de test : [`tests.http`](tests.http)

## 1. Lancement

Prérequis : **Docker Desktop** démarré. Rien d'autre (ni JDK ni Maven : la compilation se fait dans Docker).

```bash
docker compose up -d --build
```

Le **premier** lancement construit les images : environ 15 minutes, surtout pour télécharger les
dépendances Maven. Les lancements suivants prennent environ une minute.

Le système est prêt quand tous les conteneurs sont `healthy` :

```bash
docker compose ps
```

Les services démarrent dans l'ordre des dépendances (MySQL et RabbitMQ, puis exam-service et
notification-service, puis course-service et grading-service, enfin la gateway).

| Adresse | Contenu |
|---|---|
| http://localhost:8080 | API Gateway, point d'entrée unique de l'API |
| http://localhost:8080/swagger-ui.html | Swagger des quatre services (liste déroulante en haut à droite) |
| http://localhost:15672 | Console RabbitMQ (`edustream` / `edustream_pwd`) |
| localhost:3306 | MySQL (`root` / `root_pwd`) |

Arrêt et démarrage à froid :

```bash
docker compose down        # arrête tout, garde les données
docker compose down -v     # arrête tout et EFFACE les données (bases et queues)
docker compose up -d       # redémarre ; après "down -v", le script SQL recrée les données de démonstration
```

## 2. Architecture

| Service | Port | Base MySQL | Rôle | Publie | Consomme |
|---|---|---|---|---|---|
| api-gateway | **8080** | — | routage vers les services | — | — |
| course-service | 8081 | `edustream_cours` | cours et inscriptions | `CourseEnrolled` | — |
| exam-service | 8082 | `edustream_examens` | examens, copies, réponses, remise | `ExamSubmitted` | `CourseEnrolled`, `ExamGraded` |
| grading-service | 8083 | `edustream_notes` | corrigés, correction, notes, historique, publication | `ExamGraded`, `GradePublished` | `ExamSubmitted` |
| notification-service | 8084 | `edustream_notifications` | messages aux étudiants | — | `GradePublished` |

Seule la gateway est publiée sur la machine (comme dans la vue physique du dossier). Les services
ne s'appellent jamais entre eux : ils échangent uniquement des événements sur l'exchange `edu.events`.

Chaque service suit la même organisation : `controller`, `service`, `domain`, `repository`, `dto`,
`exception`, `config`, `messaging`. Le schéma des bases appartient au script
`infra/mysql/edustream-mysql.sql` (Hibernate ne le modifie pas : `ddl-auto=none`).

## 3. Routes (toutes via http://localhost:8080)

| Méthode | Route | Description |
|---|---|---|
| GET | `/api/cours` | catalogue des cours |
| GET | `/api/cours/{id}` | un cours |
| POST | `/api/cours` | publier un cours |
| POST | `/api/cours/{id}/inscriptions` | inscrire un étudiant `{"etudiantId": 1002}` → publie `CourseEnrolled` |
| GET | `/api/cours/{id}/inscriptions` | inscrits d'un cours |
| GET | `/api/examens?coursId=1` | examens (questions sans les bonnes réponses) |
| GET | `/api/examens/{id}` | un examen et ses questions |
| POST | `/api/examens` | créer un examen et ses questions |
| POST | `/api/examens/{id}/copies` | ouvrir sa copie `{"etudiantId": 1001}` (ou la reprendre) |
| GET | `/api/copies/{id}?etudiantId=1001` | consulter sa copie |
| PUT | `/api/copies/{id}/reponses/{questionId}` | enregistrer une réponse `{"etudiantId": 1001, "valeur": "A,C"}` (idempotent) |
| POST | `/api/copies/{id}/remise` | remettre sa copie → publie `ExamSubmitted` |
| POST | `/api/corriges` | déposer le corrigé d'un examen |
| GET | `/api/corriges/examens/{examenId}` | le corrigé d'un examen (vue enseignant) |
| GET | `/api/notes/etudiants/{etudiantId}` | notes **publiées** d'un étudiant |
| GET | `/api/notes/examens/{examenId}` | toutes les notes d'un examen (vue enseignant) |
| GET | `/api/notes/{id}` | une note |
| GET | `/api/notes/{id}/historique` | toutes les versions d'une note |
| POST | `/api/notes/examens/{examenId}/publication` | publier les notes `{"enseignantId": 1}` → publie `GradePublished` |
| POST | `/api/notes/{id}/ajustements` | ajuster une note `{"valeur": 15.5, "motif": "...", "enseignantId": 1}` |
| GET | `/api/notifications/etudiants/{etudiantId}` | messages d'un étudiant |

Erreurs : corps `{"status": 404, "message": "..."}` ; 400 données invalides, 403 étudiant non inscrit
ou copie d'un autre, 404 introuvable, 409 conflit (déjà inscrit, copie remise, examen fermé…),
503 RabbitMQ n'a pas confirmé l'événement (l'opération est annulée, on peut réessayer).

## 4. Exemples de requêtes

`tests.http` contient 43 requêtes commentées, à exécuter dans l'ordre avec l'extension **REST Client**
de VS Code ou le client HTTP d'IntelliJ, sur des données neuves (`docker compose down -v` puis `up -d`).
Elles déroulent le parcours complet : inscription, examen, remise, correction, publication, notification.

Le même parcours en `curl` :

```bash
# l'étudiant 1001 (inscrit au cours 1) ouvre sa copie de l'examen 1, répond, remet
curl -X POST localhost:8080/api/examens/1/copies -H "Content-Type: application/json" -d '{"etudiantId":1001}'
curl -X PUT localhost:8080/api/copies/1/reponses/1 -H "Content-Type: application/json" -d '{"etudiantId":1001,"valeur":"B"}'
curl -X PUT localhost:8080/api/copies/1/reponses/2 -H "Content-Type: application/json" -d '{"etudiantId":1001,"valeur":"A,C"}'
curl -X POST localhost:8080/api/copies/1/remise -H "Content-Type: application/json" -d '{"etudiantId":1001}'

# quelques secondes plus tard : copie CORRIGEE, note visible par l'enseignant seulement
curl "localhost:8080/api/copies/1?etudiantId=1001"
curl localhost:8080/api/notes/examens/1
curl localhost:8080/api/notes/etudiants/1001        # [] : pas encore publiée

# l'enseignant publie : la note devient visible et l'étudiant est notifié
curl -X POST localhost:8080/api/notes/examens/1/publication -H "Content-Type: application/json" -d '{"enseignantId":1}'
curl localhost:8080/api/notes/etudiants/1001
curl localhost:8080/api/notifications/etudiants/1001
```

### Données de démonstration

| | |
|---|---|
| Cours | 1 `ARCH-201`, 2 `BDD-202`, 3 `IA-203` |
| Étudiant 1001 | inscrit aux cours 1 et 2 |
| Examen 1 (cours 1) | ouvert jusqu'en 2030 ; corrigé : Q1 `B` (6 pts), Q2 `A,C` (8 pts), Q3 `A` (6 pts) |
| Examen 2 (cours 2) | ouvert jusqu'en 2030 ; **sans corrigé** (scénario 3) |
| Examen 3 (cours 1) | clos (juin 2025) |

Pour qu'un autre étudiant compose, il suffit de l'inscrire : `CourseEnrolled` l'ajoute en une
seconde à la réplique d'exam-service.

## 5. Les quatre scénarios de démonstration

Depuis un démarrage à froid : `docker compose down -v`, puis `docker compose up -d`, attendre `healthy`.
Garder ouverte la console RabbitMQ (http://localhost:15672, onglet **Queues**) et un journal :
`docker compose logs -f grading-service`.

### Scénario 1 — Flux nominal

Une requête via la gateway déclenche un événement ; le second service met à jour sa base.

1. Requêtes 15 à 25 de `tests.http` : l'étudiant 1001 ouvre sa copie, répond, la remet.
2. exam-service publie `ExamSubmitted` → grading-service corrige et crée la note → publie `ExamGraded`
   → exam-service passe la copie à `CORRIGEE` (requête 34 : `"statut":"CORRIGEE","noteId":1`).
3. Requêtes 37 et 42 : publication, puis notification de l'étudiant.

### Scénario 2 — Panne du consommateur

```bash
docker compose stop grading-service
```

1. Inscrire et faire remettre cinq copies (les remises répondent 200 : l'étudiant ne voit rien).
2. Console RabbitMQ : **5 messages** en attente dans `grading.exam-submitted` (colonne *Ready*).
3. `docker compose start grading-service` : les 5 copies sont corrigées, la queue revient à 0.

Script prêt à l'emploi (Git Bash), après les requêtes 1 à 43 ou sur des données neuves :

```bash
for e in 2001 2002 2003 2004 2005; do
  curl -s -o /dev/null -X POST localhost:8080/api/cours/1/inscriptions -H "Content-Type: application/json" -d "{\"etudiantId\":$e}"
done
sleep 2
for e in 2001 2002 2003 2004 2005; do
  c=$(curl -s -X POST localhost:8080/api/examens/1/copies -H "Content-Type: application/json" -d "{\"etudiantId\":$e}" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
  curl -s -o /dev/null -X PUT localhost:8080/api/copies/$c/reponses/1 -H "Content-Type: application/json" -d "{\"etudiantId\":$e,\"valeur\":\"B\"}"
  curl -s -X POST localhost:8080/api/copies/$c/remise -H "Content-Type: application/json" -d "{\"etudiantId\":$e}" -o /dev/null -w "remise copie $c : %{http_code}\n"
done
```

### Scénario 3 — Message en échec

L'examen 2 n'a pas de corrigé : sa copie ne peut pas être corrigée.

```bash
curl -X POST localhost:8080/api/examens/2/copies -H "Content-Type: application/json" -d '{"etudiantId":1001}'
curl -X POST localhost:8080/api/copies/<id>/remise -H "Content-Type: application/json" -d '{"etudiantId":1001}'
```

Le journal de grading-service affiche `tentative 1/3`, `2/3`, `3/3` (une seconde d'écart), puis le
message arrive dans **`grading.exam-submitted.dlq`** (console RabbitMQ). Il n'est pas perdu : on peut
le relire dans la console (*Get messages*).

### Scénario 4 — Doublon

Rejouer le même `eventId` : l'effet n'est appliqué qu'une fois.

1. Récupérer l'`eventId` du `ExamSubmitted` de la copie 1 :
   `docker compose logs exam-service | grep "Événement publié : exam.submitted"`.
2. Console RabbitMQ → *Exchanges* → `edu.events` → *Publish message* : routing key `exam.submitted`,
   propriété `content_type` = `application/json`, et le message :

   ```json
   {"eventId":"<eventId de l'étape 1>","type":"ExamSubmitted","version":1,"occurredAt":"2026-12-24T10:00:00Z",
    "payload":{"copieId":1,"examenId":1,"etudiantId":1001,"remiseLe":"2026-12-24T10:00:00Z",
               "reponses":[{"questionId":1,"valeur":"B"}]}}
   ```
3. Le journal de grading-service affiche `déjà traité : doublon ignoré` ; `GET /api/notes/examens/1`
   montre toujours **une seule** note pour la copie 1.

## 6. Développement depuis l'IDE

```bash
docker compose up -d mysql rabbitmq     # seulement l'infrastructure
```

Puis lancer chaque service depuis l'IDE (JDK 17) ou avec `./mvnw spring-boot:run` dans son dossier.
Les `application.properties` pointent sur `localhost` ; dans Docker, les mêmes réglages sont
remplacés par des variables d'environnement (`docker-compose.yml`).

Après une modification du script SQL : `docker compose down -v` puis `docker compose up -d`.

## 7. Choix techniques

- **Spring Boot 3.5.6, Java 17, Spring Cloud 2025.0.0** (gateway réactive), springdoc 2.8.9, MySQL 8.0, RabbitMQ 4.1.
- **Publication confirmée** : chaque événement attend l'accusé de RabbitMQ et doit être routé vers une queue.
- **Outbox simplifié** pour `ExamSubmitted` : la remise est enregistrée avant la publication, et une
  tâche planifiée republie toute copie remise dont l'événement n'a pas été confirmé.
- **Idempotence** : table `evenement_traite` dans chaque consommateur, plus des contraintes d'unicité métier.
- **3 tentatives puis dead-letter queue** pour chaque consommateur.
- **Verrou par copie** (`SELECT … FOR UPDATE`) : une réponse et la remise de la même copie ne se croisent pas.
- **Historique des notes en insertion seule**, garanti par les droits MySQL (`SELECT, INSERT`).

Simplifications assumées (dossier, section 6) : pas de Nginx ni de vidéo HLS (seule l'URL est gardée),
pas d'authentification (l'identifiant de l'étudiant est passé dans la requête), une instance par service.

## 8. Structure du dépôt

```
docker-compose.yml          infrastructure + les 5 services
infra/mysql/                script SQL : 4 bases, 4 comptes, schémas, données de démonstration
api-gateway/                Spring Cloud Gateway (8080)
course-service/             cours et inscriptions (8081)
exam-service/               examens et copies (8082)
grading-service/            corrigés et notes (8083)
notification-service/       notifications (8084)
docs/                       événements et topologie RabbitMQ
tests.http                  requêtes de test, via la gateway
```
