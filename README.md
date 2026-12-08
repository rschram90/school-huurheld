# Huurheld

Backend voor een platform waarop mensen voertuigen aanbieden en huren. Gebouwd met Kotlin en Ktor 3, met MariaDB in Docker.

## Wat de applicatie doet

- Gebruikers registreren, inloggen en hun gegevens beheren.
- Inloggen geeft een JWT-token. Routes die een eigenaar vereisen, controleren het token en de eigenaar.
- Ongeldige invoer geeft een `400` met een foutmelding. Onverwachte fouten geven een `500` zonder details.

## Vereisten

- Java, of de Amper-wrapper `./kotlin` die een JDK zelf downloadt.
- Docker met `docker compose`.

## Installatie

1. Maak een `.env`-bestand aan vanuit het sjabloon:
   ```bash
   cp .env.example .env
   ```
2. Vul in `.env` je eigen namen, gebruikers en wachtwoorden in.
3. Genereer een `JWT_SECRET` (minimaal 32 tekens):
   ```bash
   openssl rand -base64 48
   ```
4. Start de database:
   ```bash
   docker compose up -d
   ```

`.env` staat in `.gitignore` en hoort nooit in de repository. Het sjabloon `.env.example` bevat alleen placeholders.

## Starten

```bash
./run.sh run
```

`run.sh` laadt de variabelen uit `.env`. Bij succes zie je:

```
Application started in 0.303 seconds.
Responding at http://0.0.0.0:9876
```

De poort staat in `APP_PORT` in `.env` (standaard 9876).

Met fish werkt `set -a` niet. Gebruik dan:

```bash
bash -c 'set -a; . ./.env; set +a; ./kotlin run'
```

## Bouwen en testen

| Opdracht | Beschrijving |
|---|---|
| `./kotlin build` | Bouwt het project |
| `./kotlin run` | Start de server |
| `./kotlin test` | Draait de tests |

## Endpoints

| Methode en pad | Toegang | Beschrijving |
|---|---|---|
| `POST /users` | Iedereen | Registreren, geeft `201` |
| `GET /users/{id}` | Iedereen | Gebruiker ophalen |
| `POST /auth/login` | Iedereen | Inloggen, geeft een token |
| `PATCH /users/me/password` | Ingelogd | Eigen wachtwoord wijzigen |
| `PATCH /users/{id}` | Eigenaar | Gegevens bijwerken |
| `DELETE /users/{id}` | Eigenaar | Account verwijderen |

Een beveiligde route krijgt het token in de header:

```
Authorization: Bearer <token>
```

Zonder token krijg je `401`. Probeer je iemand anders te wijzigen, dan krijg je `403`.

## Voorbeeld: inloggen

```bash
curl -X POST http://localhost:9876/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"JOUW_GEBRUIKER","password":"JOUW_WACHTWOORD"}'
```

## Techniek

- Ktor 3 (Netty), met kotlinx.serialization voor JSON
- Exposed (JDBC) en HikariCP, met MariaDB 11.8
- JWT (java-jwt) voor inloggen, wachtwoorden met jBCrypt
- Build met Amper (`module.yaml`, `libs.versions.toml`)

Bronnen:
- [Ktor documentatie](https://ktor.io/docs/home.html)
- [Ktor GitHub](https://github.com/ktorio/ktor)
