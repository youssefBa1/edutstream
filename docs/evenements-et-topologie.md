# EduStream — événements et topologie RabbitMQ

Ce document accompagne le prototype de la partie B. Il donne le catalogue des événements, le schéma
RabbitMQ, et vérifie point par point que le code respecte l'architecture annoncée dans le dossier
de la partie A (section 4, vue logique ; section 6, lien avec la partie B).

## 1. Enveloppe commune

Tous les événements ont la même enveloppe JSON :

```json
{
  "eventId": "0bda52fe-9184-3104-a211-b910fe040067",
  "type": "ExamSubmitted",
  "version": 1,
  "occurredAt": "2026-12-24T16:12:44Z",
  "payload": { "...": "..." }
}
```

| Champ | Rôle |
|---|---|
| `eventId` | Identifiant unique (UUID). Le consommateur l'enregistre dans `evenement_traite` et ignore un identifiant déjà vu. |
| `type` | Nom au passé : un fait qui s'est produit (`CourseEnrolled`, pas `EnrollStudent`). |
| `version` | Version du format. Un consommateur rejette une version qu'il ne connaît pas (le message part en DLQ). |
| `occurredAt` | Date du fait, en UTC (ISO-8601). |
| `payload` | L'essentiel seulement, jamais l'entité complète. |

Règles appliquées, celles du cours :

- chaque service a **sa propre copie** du format (un `record` Java par service) : aucune classe n'est partagée ;
- les champs inconnus sont ignorés : un producteur peut ajouter un champ sans casser ses consommateurs ;
- l'ordre des messages n'est pas garanti : voir `revision` pour `GradePublished`.

## 2. Catalogue des événements

| Événement | Routing key | Producteur | Queue | Consommateur | Effet chez le consommateur |
|---|---|---|---|---|---|
| `CourseEnrolled` | `course.enrolled` | course-service | `exam.course-enrolled` | exam-service | ajoute l'inscription à sa réplique `inscription_locale` (EF2) |
| `ExamSubmitted` | `exam.submitted` | exam-service | `grading.exam-submitted` | grading-service | corrige la copie, crée la note (`CORRIGEE`) et son historique |
| `ExamGraded` | `exam.graded` | grading-service | `exam.exam-graded` | exam-service | la copie passe à `CORRIGEE` |
| `GradePublished` | `grade.published` | grading-service | `notification.grade-published` | notification-service | crée le message de l'étudiant |

### CourseEnrolled (v1)

Publié par course-service quand un étudiant s'inscrit à un cours (`POST /api/cours/{id}/inscriptions`).

```json
{ "eventId": "1cc6d084-55c8-4327-9280-ad9b7a2ce8f0", "type": "CourseEnrolled", "version": 1,
  "occurredAt": "2026-12-24T15:55:20.363Z",
  "payload": { "inscriptionId": 5, "coursId": 2, "etudiantId": 2001 } }
```

Pourquoi : exam-service vérifie qu'un étudiant est inscrit **sans appeler course-service** au moment
où 8 000 étudiants ouvrent leur copie. course-service peut tomber pendant l'examen sans conséquence.

### ExamSubmitted (v1)

Publié par exam-service quand une copie est remise (`POST /api/copies/{id}/remise`) ou remise
automatiquement à l'heure de fin.

```json
{ "eventId": "0bda52fe-9184-3104-a211-b910fe040067", "type": "ExamSubmitted", "version": 1,
  "occurredAt": "2026-12-24T16:12:44Z",
  "payload": { "copieId": 1, "examenId": 1, "etudiantId": 3001, "remiseLe": "2026-12-24T16:12:44Z",
               "reponses": [ { "questionId": 1, "valeur": "B" }, { "questionId": 2, "valeur": "A,C" } ] } }
```

- Il transporte les réponses : grading-service n'a pas à rappeler exam-service.
- Son `eventId` est **calculé à partir de l'identifiant de la copie** : une copie n'est remise qu'une fois,
  c'est un seul fait. Une republication porte donc le même `eventId` et grading-service la reconnaît.

### ExamGraded (v1)

Publié par grading-service après la correction automatique.

```json
{ "eventId": "5d1e…", "type": "ExamGraded", "version": 1, "occurredAt": "2026-12-24T16:24:54Z",
  "payload": { "copieId": 1, "noteId": 1 } }
```

Il ne contient **pas la valeur** de la note : elle reste confidentielle jusqu'à la publication (EF4).

### GradePublished (v1)

Publié par grading-service à la publication des notes d'un examen (un événement par note), puis à
chaque ajustement d'une note déjà publiée.

```json
{ "eventId": "9a7c…", "type": "GradePublished", "version": 1, "occurredAt": "2026-12-24T16:38:53Z",
  "payload": { "noteId": 1, "examenId": 1, "etudiantId": 1001, "valeur": 15.50, "revision": 2 } }
```

`revision` vaut 1 à la correction et augmente à chaque ajustement. notification-service ignore une
révision inférieure ou égale à la dernière qu'il a annoncée : si deux versions arrivent dans le désordre,
l'étudiant n'est jamais informé d'une valeur dépassée.

## 3. Topologie RabbitMQ

```mermaid
flowchart LR
    CS[course-service] -- course.enrolled --> EX((edu.events<br/>topic))
    ES[exam-service] -- exam.submitted --> EX
    GS[grading-service] -- exam.graded --> EX
    GS -- grade.published --> EX

    EX -- course.enrolled --> Q1[exam.course-enrolled]
    EX -- exam.submitted --> Q2[grading.exam-submitted]
    EX -- exam.graded --> Q3[exam.exam-graded]
    EX -- grade.published --> Q4[notification.grade-published]

    Q1 --> ES
    Q2 --> GS
    Q3 --> ES
    Q4 --> NS[notification-service]

    Q1 -. 3 échecs .-> DLX((edu.dlx<br/>direct))
    Q2 -. 3 échecs .-> DLX
    Q3 -. 3 échecs .-> DLX
    Q4 -. 3 échecs .-> DLX
    DLX --> D1[exam.course-enrolled.dlq]
    DLX --> D2[grading.exam-submitted.dlq]
    DLX --> D3[exam.exam-graded.dlq]
    DLX --> D4[notification.grade-published.dlq]
```

| Élément | Choix | Où dans le code |
|---|---|---|
| Exchange | `edu.events`, topic, durable | `config/RabbitConfig` de chaque service |
| Queues | une par consommateur, durables, déclarées **par leur consommateur** | `RabbitConfig` du consommateur |
| Dead-letter | exchange `edu.dlx` (direct) ; chaque queue a `x-dead-letter-exchange = edu.dlx` et `x-dead-letter-routing-key = <nom de la queue>` ; une queue `<nom>.dlq` par queue | `RabbitConfig` du consommateur |
| Messages | JSON (Jackson), persistants (`delivery_mode = 2`), `message_id = eventId` | `EvenementPublisher` |
| Acquittement | après traitement (mode AUTO de Spring) : un message n'est retiré qu'une fois traité | `@RabbitListener` |
| Retry | 3 tentatives espacées d'une seconde, puis rejet vers la DLQ, sans remise en queue infinie | `application.properties` (`listener.simple.retry.*`, `default-requeue-rejected=false`) |

## 4. Garanties de livraison

### Côté producteur : ne jamais perdre un fait

Chaque publication attend l'**accusé de RabbitMQ** (*publisher confirm*) et exige que le message soit
**routé vers au moins une queue** (*mandatory*). Sans cela, un message publié alors qu'aucune queue
n'existe serait détruit sans erreur.

| Producteur | Si RabbitMQ ne confirme pas |
|---|---|
| course-service (`CourseEnrolled`) | l'inscription est annulée, réponse **503** : il n'existe jamais d'inscription dont exam-service n'entendrait pas parler |
| exam-service (`ExamSubmitted`) | la remise est **déjà enregistrée** (statut `SOUMISE`, `evenement_publie = false`) ; une tâche planifiée la republie toutes les 10 s jusqu'à l'accusé : c'est l'*outbox* simplifié annoncé dans le dossier. L'étudiant ne voit jamais d'erreur. |
| grading-service (`ExamGraded`) | la correction est annulée ; le message `ExamSubmitted`, non acquitté, est retraité |
| grading-service (`GradePublished`) | la publication ou l'ajustement est annulé, réponse **503** : aucune note n'est visible sans que l'étudiant en soit informé |

### Côté consommateur : traiter chaque fait une seule fois

| Consommateur | Protection contre les doublons |
|---|---|
| exam-service ← `CourseEnrolled` | `evenement_traite` (clé `event_id`) + inscription déjà connue (`inscription_id` unique) |
| grading-service ← `ExamSubmitted` | `evenement_traite` + une seule note par copie (`copie_id` unique) |
| exam-service ← `ExamGraded` | `evenement_traite` + copie déjà `CORRIGEE` ignorée |
| notification-service ← `GradePublished` | `evenement_traite` + révision déjà annoncée ignorée (`note_id, revision` unique) |

L'effet métier et l'`eventId` sont enregistrés **dans la même transaction** : tout ou rien.

## 5. Le code respecte-t-il l'architecture annoncée ?

Correspondance avec le dossier de la partie A.

| Annoncé dans le dossier | Dans le code | Conforme |
|---|---|---|
| 4 services + api-gateway, ports 8080 à 8084 (§ 4.2) | 5 dossiers Maven, mêmes noms et ports | oui |
| Une base par service, un compte par base (§ 4.2) | 4 bases, 4 comptes MySQL limités à leur base (`infra/mysql/edustream-mysql.sql`) | oui |
| Aucun appel synchrone entre services (figure 2) | aucun client HTTP dans les services ; seule la gateway appelle les services | oui |
| Exchange `edu.events`, DLX `edu.dlx`, 4 queues + `.dlq` (figure 3) | identiques, déclarés en Java | oui |
| Les 4 événements, leurs routing keys et leur contenu (§ 4.3) | identiques | oui |
| Réplique `inscription_locale` alimentée par `CourseEnrolled` (EF2) | `InscriptionLocaleService` | oui |
| Le corrigé n'existe que dans grading-service (§ 4.2) | table `corrige` dans `edustream_notes` ; la base d'exam-service n'a aucune bonne réponse | oui |
| `ExamGraded` sans la valeur de la note (§ 4.3) | payload `copieId, noteId` | oui |
| Copie EN_COURS → SOUMISE → CORRIGEE ; note CORRIGEE → PUBLIEE (figure 5) | `StatutCopie`, `StatutNote` avec `peutPasserA` | oui |
| PUT idempotent par (copie, question) (EF1) | `PUT /api/copies/{id}/reponses/{questionId}`, contrainte unique (`copie_id, question_id`) | oui |
| Une copie par étudiant et par examen, figée à la remise ou à l'heure de fin (EF3) | contrainte unique (`examen_id, etudiant_id`) ; remise automatique à fin + 2 min | oui |
| Note visible seulement après publication (EF4) | `GET /api/notes/etudiants/{id}` ne renvoie que les notes `PUBLIEE` | oui |
| Historique en insertion seule, droits INSERT et SELECT seulement (EF5) | `historique_note` : `GRANT SELECT, INSERT` ; UPDATE et DELETE refusés par MySQL | oui |
| Outbox simplifié : copie SOUMISE + indicateur + republication (§ 3) | `evenement_publie` + `TachesPlanifiees` | oui |
| Idempotence par `eventId`, 3 tentatives puis DLQ (§ 6) | voir section 4 | oui |
| Numéro de révision pour les notes (§ 3) | `revision` dans `GradePublished` | oui |

Simplifications du prototype, déjà annoncées au § 6 du dossier :

- **Nginx, vidéo HLS, SSO et JWT, réplication MySQL, Prometheus et Grafana** : décrits dans le dossier
  seulement. Le cours ne garde que l'URL de sa vidéo (`video_url`).
- **Identité** : l'identifiant de l'étudiant ou de l'enseignant est passé dans la requête
  (`etudiantId`, `enseignantId`). En production, la gateway le lirait dans le jeton vérifié.
- **Une instance de chaque service** sur la machine de démonstration (4 instances d'exam-service et
  2 serveurs d'application en production).
