# RDV Project

Application Spring Boot 17 de prise de rendez-vous sante inspiree de Doctolib.

## Stack

- Java 17
- Spring Boot
- Maven
- Spring Web / Validation / Security
- JWT stateless avec refresh token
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
- `infrastructure.security` : JWT, refresh token, Spring Security, roles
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
- Authentification JWT
- Refresh token avec rotation et revocation memoire
- Endpoint `me` pour l'utilisateur courant
- Autorisation par roles `PATIENT` et `ADMIN`
- Protection contre l'usurpation de `patientId`
- CORS configurable

## Endpoints

- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/auth/me`
- `GET /api/v1/professionals`
- `POST /api/v1/appointments`
- `DELETE /api/v1/appointments/{appointmentId}`
- `PUT /api/v1/appointments/{appointmentId}/reschedule`
- `GET /swagger-ui.html`

## Comptes de demo

- `patient1 / patient123`
- `patient2 / patient456`
- `admin1 / admin123`

## Exemple de login

```bash
curl -X POST "http://localhost:8080/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "patient1",
    "password": "patient123"
  }'
```

## Exemple de refresh

```bash
curl -X POST "http://localhost:8080/api/v1/auth/refresh" \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<REFRESH_TOKEN>"
  }'
```

## Exemple d'appel securise

```bash
curl -X POST "http://localhost:8080/api/v1/appointments" \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "professionalId": "11111111-1111-1111-1111-111111111111",
    "startsAt": "2099-01-01T10:00:00",
    "endsAt": "2099-01-01T10:30:00"
  }'
```

## Exemple de profil courant

```bash
curl "http://localhost:8080/api/v1/auth/me" \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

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
