# Ejecución

```bash
cp .env.example .env
docker compose up --build -d
docker compose ps
curl http://localhost:8080/actuator/health
```

```bash
docker compose down
```
