# Global Trade Exim API (Spring Boot 4.2 · Java 25)

Copyright © 2026 Viaan Global Trade. All rights reserved.

The backend for the Angular website. It stores every enquiry from the website's Enquiry form in a PostgreSQL database, and it lets you view and manage those enquiries from the website's `/admin` page.

The copyright notice applies only to original code and materials authored by Viaan Global Trade, not third-party dependencies. Third-party dependency license notices are generated during the Maven build and included in the application JAR at `META-INF/THIRD-PARTY-NOTICES.txt`; those dependencies remain subject to their own license terms.

| Method | URL | Who | What |
|---|---|---|---|
| POST | `/api/enquiries` | Public (website form) | Save a new enquiry |
| GET | `/api/enquiries?status=NEW&page=0&size=20` | Admin | List enquiries, newest first |
| GET | `/api/enquiries/stats` | Admin | Counts by status |
| GET | `/api/enquiries/{id}` | Admin | One enquiry |
| PATCH | `/api/enquiries/{id}/status` | Admin | Change status (NEW, CONTACTED, QUOTED, WON, CLOSED) and add notes |
| DELETE | `/api/enquiries/{id}` | Admin | Delete an enquiry |
| GET | `/actuator/health` | Public | Health check, returns `{"status":"UP"}` |


---

## 1. Run on your Mac

**Requirements:** Java 25 and Maven.
- **Easiest:** IntelliJ IDEA. Choose **File → Open** and select `pom.xml`. If IntelliJ asks for a JDK, choose **Download JDK → version 25 (Temurin)**. IntelliJ includes Maven.
- **Or with Homebrew:** `brew install openjdk@25 maven`

Run it with the `local` profile. This uses an in-memory database and sets the admin key to `local-admin-key`:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```
To use the local profile in IntelliJ, open **Run → Edit Configurations** and set **Active profiles** to `local`.

To test it:
- Open http://localhost:8080/actuator/health. You should see `{"status":"UP"}`.
- Open `test-requests.http` in IntelliJ and click the ▶ next to each request.
- Run the Angular site (`npm start`) and submit the Enquiry form. It sends to `http://localhost:8080` automatically. Then open http://localhost:4200/admin and enter the key `local-admin-key` (the frontend must support the session endpoints described above).

The in-memory database is wiped each time the app restarts. The online version uses Neon, which keeps the data.

---

## 2. Create the database (Neon, free)
1. Sign up at https://neon.com. No credit card is needed.
2. Click **New Project**. Use the name `global-trade`, Postgres version: latest, and region **AWS Asia Pacific (Singapore)**.
3. Click **Connect**. You'll see a connection string like this:
   `postgresql://neondb_owner:AbC123xyz@ep-cool-name-123456.ap-southeast-1.aws.neon.tech/neondb?sslmode=require`
4. Split it into three values for Spring Boot:

| Variable | Value from the example |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://ep-cool-name-123456.ap-southeast-1.aws.neon.tech/neondb?sslmode=require` |
| `DATABASE_USERNAME` | `neondb_owner` |
| `DATABASE_PASSWORD` | `AbC123xyz` |

   Notice that `DATABASE_URL` starts with `jdbc:postgresql://` and does **not** contain the username or password.

The app creates the `enquiries` table automatically the first time it starts.

---

## 3. Push this project to GitHub
Create an empty repo on GitHub, for example `global-trade-api`, then run:
```bash
cd global-trade-api
git init
git add .
git commit -m "Spring Boot enquiry API"
git branch -M main
git remote add origin https://github.com/<your-account>/global-trade-api.git
git push -u origin main
```

---

## 4. Deploy on Render (free)
1. Sign up at https://render.com with your GitHub account.
2. Click **New → Web Service**, choose the `global-trade-api` repo, and click **Connect**.
3. Fill in the settings:
   - **Language / Runtime:** Docker (detected from the `Dockerfile`)
   - **Region:** Singapore
   - **Instance type:** Free
   - **Health Check Path** (under Advanced): `/actuator/health`
4. Under **Environment Variables**, add:

| Key | Value |
|---|---|
| `DATABASE_URL` | the jdbc URL from step 2 |
| `DATABASE_USERNAME` | from step 2 |
| `DATABASE_PASSWORD` | from step 2 |
| `ADMIN_API_KEY` | a long secret you make up, e.g. `gte-7f3k-92xq-admin-2026` (**keep it private**) |
| `CORS_ALLOWED_ORIGINS` | `https://viaan-global-trade.vercel.app,http://localhost:4200` |

5. Click **Create Web Service**. The first build takes about 5–8 minutes. When it finishes, you get a URL like `https://global-trade-api.onrender.com`.
6. Test it by opening `https://<your-service>.onrender.com/actuator/health`. It should show `{"status":"UP"}`.

> As an alternative to steps 2–4, you can use **New → Blueprint** and select this repo. `render.yaml` fills in the settings, and Render asks you for the three database values.

Every `git push` to `main` redeploys the backend automatically.

### About the free plan
- A free Render service **sleeps after 15 minutes without visitors**. The next request wakes it, which takes up to about a minute. The website shows a "waking up our server…" message while that happens, and the enquiry is still saved.
- To keep it awake, create a free job at https://cron-job.org that opens `https://<your-service>.onrender.com/actuator/health` every 10 minutes. Or upgrade to Render's paid Starter plan, which never sleeps.

---

## 5. Connect the website
In the Angular project, open `src/app/api.config.ts`. Set `PRODUCTION_API_URL` to your Render URL (no `/` at the end), then push:
```bash
git add . && git commit -m "Connect enquiry form to API" && git push
```
Vercel redeploys the site. After that:
- Enquiries from https://viaan-global-trade.vercel.app/enquiry are saved in Neon.
- You can view and manage them at https://viaan-global-trade.vercel.app/admin by logging in with your `ADMIN_API_KEY`.

If you later add your own domain (e.g. `www.yourcompany.com`), add it to `CORS_ALLOWED_ORIGINS` on Render.

---

## Troubleshooting
| Problem | Fix |
|---|---|
| Website says "Cannot reach the server" or the browser console shows a **CORS** error | Check `CORS_ALLOWED_ORIGINS` on Render. It must match the site address exactly: `https://`, no trailing `/`. |
| Render log shows `Connection refused` or `password authentication failed` | Re-check the three `DATABASE_*` values. The URL must start with `jdbc:postgresql://`. |
| Render log shows `OutOfMemoryError` | Keep the free plan's `JAVA_OPTS` from the Dockerfile, or upgrade the instance. |
| `/admin` says "Admin API key is not configured" | Set `ADMIN_API_KEY` on Render, then redeploy. |
