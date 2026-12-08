# CareFlow Frontend — Team 9

Starter project: Java 17, Maven, Spring Boot 3.5.14, Thymeleaf.

## Run
Install JDK 17 and Maven. Open pom.xml in IntelliJ. Run `mvn clean test` then `mvn spring-boot:run`. Open http://localhost:8081/. Backend defaults to http://localhost:8080; override with BACKEND_API_URL. No database credentials are needed here.

## Team workflow
Each member develops their controller, templates, CSS and JS in a separate feature branch. Patient/Harish assignment is provisional; confirm with the team. Homepage uses initials until actual photos are added and linked in index.html.

## Integration
Inject the shared RestClient bean from ApiConfig into module controllers and call backend REST endpoints. Module controllers currently only render list placeholders. Add, update and view templates are placeholders and not wired yet. Nurse pagination metadata must be handled when implementing the module. No API calls are implemented yet.

## Git
For a new empty remote: git init; git branch -M main; git add .; git commit -m "Initialize frontend starter"; git remote add origin YOUR_FRONTEND_REPOSITORY_URL; git push -u origin main. If the remote already contains commits, clone it first and copy these files into it instead. Maven wrapper is not bundled; use installed Maven.

## Shared UI (all five members)
All 21 pages use templates/fragments/layout.html for head, header and footer, and static/css/common.css for the shared theme. Use container, toolbar, table-wrap, pagination, record-form, field, actions, btn, association, error and empty classes. Do not override shared colors in module CSS. The four templates per module are UI starters; controls are intentionally disabled until each member connects their backend APIs and implements routes, form submission and pagination. Only list routes are supplied by the original controllers. Homepage uses initials until team photos are supplied. Existing backend configuration is unchanged.
