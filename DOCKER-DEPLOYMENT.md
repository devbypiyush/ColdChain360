# Docker deployment quick guide

This Compose stack is intended for local acceptance testing / staging. For public production, place it behind HTTPS and complete the checklist in README.md.

1. Copy `.env.example` to `.env`.
2. Generate `JWT_SECRET` using `tools/GenerateJwtSecret.java` or a secure secret manager.
3. Set unique values for `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `ADMIN_PASSWORD`; admin password minimum 14 characters.
4. Run `docker compose up --build -d`.
5. Browse `http://localhost:3000`; API is reverse-proxied through Nginx.
6. Check logs: `docker compose logs -f backend`.
7. Stop: `docker compose down`.

Never expose MySQL port 3306 publicly. Configure HTTPS, firewall rules, managed secrets, reviewed schema migrations and backups before public deployment.
