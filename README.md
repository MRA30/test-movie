# Test Movie

Simple Spring Boot movie CRUD app with genre master data.

## Run

Start MySQL:

```bash
docker compose up -d
```

Then run the app:

```bash
./mvnw spring-boot:run
```

Open:

```text
http://localhost:8080
```

## API

- `GET /api/movies`
- `GET /api/movies?title=...`
- `POST /api/movies`
- `PUT /api/movies/{id}`
- `DELETE /api/movies/{id}`
- `GET /api/genres`
- `POST /api/genres/{id}/toggle`

## Genre master

Genres are stored in the `genres` table and seeded on startup:
- Drama
- Action
- Animation
- Sci-Fi
- Horror

Movie deletes are soft deletes, so removed movies are hidden from the API but retained in the database.
Genre master data is controlled through an `active` flag; only active genres are returned for selection.

## MySQL connection

The application uses these defaults for local MySQL:

- `DB_URL=jdbc:mysql://localhost:3306/testmovie?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- `DB_USERNAME=root`
- `DB_PASSWORD=root`

These values already match the provided `docker-compose.yml`.

Make sure MySQL is running before starting the app. If you use Docker Compose, start it first:

```bash
docker compose up -d
./mvnw spring-boot:run
```

If MySQL was started before the compose file was fixed, reset the volume once:

```bash
docker compose down -v
docker compose up -d
```

