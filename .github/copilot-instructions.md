- [x] Clarify Project Requirements - Spring Boot web app for Cambodian event/workshop platform "Kamvithy"
- [x] Scaffold the Project - Spring Boot structure with Maven, models, and configuration created
- [x] Compile the Project - Maven dependencies downloaded and compilation successful
- [x] Customize the Project - Created repository, service, and security layers
- [x] Launch the Project - Application running successfully on port 8080
- [ ] Create Web Controllers - Build REST endpoints and web pages
- [ ] Create Thymeleaf Templates - Build user interface with Khmer/English support
	- Progress: Initial pages built; null-safety hardened on home, events, and event-details. Khmer/English i18n pending.
- [ ] Implement Event Management - Event creation, editing, and registration flows
- [ ] Create User Dashboard - User profiles and registration history
- [ ] Add Admin Panel - Organizer and admin management interfaces
- [ ] Prepare for Deployment - Docker configuration and cloud deployment setup
- [ ] Ensure Documentation is Complete

Recent changes:
- Hardened Thymeleaf conditions to be null-safe in `home.html`, `events.html`, and `event-details.html`.
- Replaced JPQL enum string comparisons with enum constants in `RegistrationRepository`.
- Build verified successful.
- Removed remaining usages of `#request` in templates; added `currentPath` and `currentUrl` via `GlobalModelAttributes`.
- Verified runtime fix: Home (/) now renders with HTTP 200 and navbar active state works.
- Added PostgreSQL DDL/triggers at `src/main/resources/db/postgresql/kamvithy_schema.sql` and documented in README.

Systematically work through each item in the task list. Update this file directly as you complete each step.

Updates (2025-08-25):
- Completed login and signup pages polish: CSRF-ready forms, login error feedback, minor UX tweaks.
- SecurityConfig updated (remember-me scaffold commented), ready to enable.
- Actuator added; health/info exposed; server compression and proxy headers configured.
- Docker stack verified: app and Postgres healthy; schema applied.
- Production deploy verified on EC2 with Docker Compose + Caddy. Let's Encrypt certificate issued for domain, app healthy behind HTTPS.

Checklist status:
- [x] Create Web Controllers - Core controllers implemented (Auth, Events, Registration, Files, Home, API auth check).
- [x] Thymeleaf Templates - Login and Register complete; other pages functional. i18n still pending.
- [x] Prepare for Deployment - Docker/Compose (dev+prod), Caddy reverse proxy with TLS, Flyway, health endpoints. Cloud deploy validated.
