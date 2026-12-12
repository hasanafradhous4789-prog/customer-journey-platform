# Customer Journey Platform (Spring Boot REST API)

## Tech Stack
- Java, Spring Boot, Spring Data JPA, MySQL, Maven

## Endpoints
- Leads: `POST /api/leads`, `GET /api/leads`, `GET /api/leads/{id}`, `PUT /api/leads/{id}`, `DELETE /api/leads/{id}`
- Stages: `POST /api/stages`, `GET /api/stages`, `PUT /api/stages/{id}`, `DELETE /api/stages/{id}`
- Assign Stage: `PUT /api/leads/{leadId}/stage/{stageId}`
- Filter by Stage: `GET /api/leads/stage/{stageId}`
- Interactions: `POST /api/interactions/lead/{leadId}`, `GET /api/interactions/lead/{leadId}`

## Run
1. Update MySQL username/password in `src/main/resources/application.properties`.
2. Run `CustomerJourneyPlatformApplication`.