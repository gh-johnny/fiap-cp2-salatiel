# Salas de Reunião API

**Aluno:** João Marcelo Furtado Romero
**RM:** 555199

## Descrição

API REST para gestão de salas de reunião e reservas corporativas, desenvolvida com Java 21 e Spring Boot 4, seguindo **DDD**, **TDD** e **Clean Code**.

## Tecnologias

| Tecnologia | Uso |
|------------|-----|
| Java 21 | Linguagem |
| Spring Boot 4 | Framework principal |
| Spring Security + JWT (jjwt 0.12) | Autenticação stateless |
| Spring Data JPA + H2 | Persistência em memória |
| Springdoc OpenAPI 3 | Documentação automática |
| Lombok | Redução de boilerplate |
| Docker + Docker Compose | Containerização |
| JUnit 5 + Mockito | Testes |

## Arquitetura DDD

```
com.meets.salas_tiel/
├── domain/
│   ├── entity/       # Room, Reservation, ReservationStatus
│   ├── vo/           # DateTimeInterval (Value Object com regra de overlap)
│   └── repository/   # Interfaces de repositório (contrato do domínio)
├── application/
│   ├── dto/          # CreateRoomRequest, RoomResponse, CreateReservationRequest...
│   ├── exception/    # ConflictException, ResourceNotFoundException
│   └── service/      # RoomService, ReservationService (casos de uso)
├── infrastructure/
│   ├── security/     # JwtService, JwtAuthFilter, SecurityConfig, UserDetailsConfig
│   └── config/       # OpenApiConfig
└── interfaces/
    ├── rest/         # RoomController, ReservationController, AuthController
    └── exception/    # GlobalExceptionHandler
```

## Estratégia TDD

1. **Red** — testes escritos antes da implementação (falham)
2. **Green** — implementação mínima para passar nos testes
3. **Refactor** — código limpo mantendo testes verdes

Testes unitários cobrindo:
- `DateTimeIntervalTest` — validação de intervalo, detecção de overlap (8 cenários)
- `ReservationServiceTest` — criação válida, conflito de horário, sala inexistente, intervalo inválido (5 cenários)

## Diferenciais Implementados

| Diferencial | Detalhe |
|-------------|---------|
| Tratamento global de exceções | `GlobalExceptionHandler` com RFC 7807 Problem Details |
| Logging estruturado | `@Slf4j` em todos os services com contexto (salaId, página, etc.) |
| Paginação | `Page<T>` + `Pageable` em todos os endpoints de listagem |

## Como Executar

### Pré-requisitos

- Java 21+
- Gradle (ou use o wrapper `./gradlew`)

### Local

```bash
./gradlew bootRun
```

### Com Docker

```bash
docker compose up --build
```

A aplicação inicia em `http://localhost:8080`.

## Endpoints

### Autenticação

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| POST | `/auth/login` | Login e geração de JWT | Não |

### Salas

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| GET | `/rooms?page=0&size=10` | Listar salas (paginado) | Sim |
| GET | `/rooms/{id}` | Buscar sala por ID | Sim |
| POST | `/rooms` | Criar sala | Sim |
| PUT | `/rooms/{id}` | Atualizar sala | Sim |
| DELETE | `/rooms/{id}` | Remover sala | Sim |

### Reservas

| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| GET | `/reservations?page=0&size=10` | Listar reservas (paginado) | Sim |
| POST | `/reservations` | Criar reserva | Sim |
| PATCH | `/reservations/{id}/cancel` | Cancelar reserva | Sim |

## Documentação e Console

| URL | Descrição |
|-----|-----------|
| `http://localhost:8080/swagger-ui.html` | Swagger UI |
| `http://localhost:8080/h2-console` | Console H2 (JDBC URL: `jdbc:h2:mem:salas-db`) |

## Exemplos de Requisição

### 1. Login

```http
POST /auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin"
}
```

Resposta `200 OK`:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

### 2. Criar Sala

```http
POST /rooms
Authorization: Bearer {token}
Content-Type: application/json

{
  "nome": "Sala Inovação",
  "capacidade": 10,
  "localizacao": "2º Andar"
}
```

Resposta `201 Created`:
```json
{
  "id": 1,
  "nome": "Sala Inovação",
  "capacidade": 10,
  "localizacao": "2º Andar"
}
```

### 3. Criar Reserva

```http
POST /reservations
Authorization: Bearer {token}
Content-Type: application/json

{
  "salaId": 1,
  "dataHoraInicio": "2024-06-15T09:00:00",
  "dataHoraFim": "2024-06-15T11:00:00",
  "responsavel": "Ana Silva"
}
```

Resposta `201 Created`:
```json
{
  "id": 1,
  "salaId": 1,
  "salaNome": "Sala Inovação",
  "dataHoraInicio": "2024-06-15T09:00:00",
  "dataHoraFim": "2024-06-15T11:00:00",
  "responsavel": "Ana Silva",
  "status": "ACTIVE"
}
```

Conflito `409 Conflict`:
```json
{
  "title": "Reservation Conflict",
  "status": 409,
  "detail": "Room already booked in the requested time slot"
}
```

### 4. Cancelar Reserva

```http
PATCH /reservations/1/cancel
Authorization: Bearer {token}
```

### 5. Listar com Paginação e Ordenação

```http
GET /rooms?page=0&size=5&sort=nome,asc
Authorization: Bearer {token}
```

## Regras de Negócio

- Dois intervalos `[A,B)` e `[C,D)` conflitam se `A < D && B > C`
- Reservas canceladas não geram conflito
- `dataHoraFim` deve ser estritamente após `dataHoraInicio`
- Lógica de negócio reside exclusivamente no `Service` — controllers são passagem de dados
