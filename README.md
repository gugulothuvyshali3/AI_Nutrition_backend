# AI Nutrition Advisor - Backend

Spring Boot (Java 21) REST API backend for AI Nutrition Advisor.

## 🚀 Deploy to Render

1. Log in to [Render](https://render.com).
2. Click **New +** -> **Web Service**.
3. Connect your GitHub repository: `gugulothuvyshali3/AI_Nutrition_backend`.
4. Runtime: Select **Docker** (Render will automatically detect `Dockerfile`).
5. In **Environment Variables**, add your MySQL database connection:
   - `DB_URL`: `jdbc:mysql://<host>:<port>/<dbname>?useSSL=true&allowPublicKeyRetrieval=true`
   - `DB_USERNAME`: `<your_db_username>`
   - `DB_PASSWORD`: `<your_db_password>`
6. Set **Health Check Path** to `/api/health`.
7. Click **Deploy Web Service**.

## 💻 Local Development

```bash
./mvnw spring-boot:run
```
Or on Windows:
```cmd
mvnw.cmd spring-boot:run
```
