# Test Movie

Simple Spring Boot movie CRUD app with genre master data.

## Run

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
- `GET /api/movies/genres`
- `POST /api/movies/genres/{id}/activate`
- `POST /api/movies/genres/{id}/deactivate`

## Genre master

Genres are stored in the `genres` table and seeded on startup:
- Drama
- Action
- Animation
- Sci-Fi
- Horror

Movie deletes are soft deletes, so removed movies are hidden from the API but retained in the database.
Genre master data is controlled through an `active` flag; only active genres are returned for selection.

