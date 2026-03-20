# RDV Project

Application Spring Boot 17 de prise de rendez-vous sante inspiree de Doctolib.

## Stack

- Java 17
- Spring Boot
- Maven
- Spring Web / Validation
- Spring Data JPA + H2
- Redis pour le cache de recherche
- Kafka pour les evenements metier
- Tests unitaires et web

## Architecture

Le projet suit une approche clean hexagonale :

- `domain` : modele metier et exceptions
- `application` : cas d'usage et ports
- `infrastructure.adapter.in` : REST
- `infrastructure.adapter.out` : persistence, cache, messaging
- `infrastructure.config` : configuration technique et seed de donnees

## Fonctionnalites presentes

- Recherche de professionnels de sante a proximite d'une localisation
- Filtre par specialite
- Pagination avec metadonnees explicites
- Reservation d'un rendez-vous
- Annulation d'un rendez-vous
- Deplacement d'un rendez-vous
- Verification de conflits horaires
- Publication d'evenements Kafka
- Cache Redis sur les recherches de proximite
- Gestion d'erreurs centralisee via `ProblemDetail`

## Endpoints

- `GET /api/v1/professionals`
- `POST /api/v1/appointments`
- `DELETE /api/v1/appointments/{appointmentId}`
- `PUT /api/v1/appointments/{appointmentId}/reschedule`
- `GET /swagger-ui.html`

## Parametres de recherche

Exemple :

`/api/v1/professionals?latitude=48.8566&longitude=2.3522&radiusKm=10&page=0&size=10&specialty=GENERALIST`

## Infra locale attendue

- Kafka sur `localhost:9092`
- Redis sur `localhost:6379`

## Lancer le projet

Quand Maven est disponible :

```bash
mvn spring-boot:run
```

## Tests

```bash
mvn test
```
