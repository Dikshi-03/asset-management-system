Asset Management System
A web-based asset management application for managing organizational assets, handling hardware requests, tracking asset activity, and viewing dashboard information.
Overview
AMS provides a centralized interface for asset and hardware-request workflows. The application is organized into an Angular frontend and a Spring Boot REST API backend, with PostgreSQL used for persistence.
Technology Stack
Frontend
- Angular 22
- TypeScript
- Angular Router
- Angular Forms
- RxJS
- Chart.js
- SweetAlert2
- HTML and CSS
Backend
- Java 21
- Spring Boot 4.1.0
- Spring Web
- Spring Data JPA
- Spring Security
- JWT (JJWT 0.12.7)
- PostgreSQL
- Apache POI (Excel processing)
- Apache Commons CSV
Features
- Authentication: Login through the backend authentication endpoint, with Spring Security and JWT support.
- Dashboard: View asset-management summary information.
- Asset management: Create, view, update, and delete assets.
- Hardware requests: Submit and view hardware requests, and access request details.
- Request actions: Approve or cancel hardware requests.
- Bulk operations: Upload asset/request data and download the hardware-request bulk template.
- Users: View, create, update, and delete user records.
- History: Review asset history and request-related history.
- Protected navigation: Authenticated application routes are guarded on the frontend.
Project Structure
Asset-Management-System/
├── asset-management-frontend/
│   ├── src/
│   │   └── app/
│   │       ├── assets/
│   │       ├── auth/
│   │       ├── bulk-asset-upload/
│   │       ├── dashboard/
│   │       ├── header/
│   │       ├── history/
│   │       ├── layout/
│   │       ├── request-form/
│   │       ├── requesthistory/
│   │       ├── services/
│   │       ├── sidebar/
│   │       └── users/
│   ├── angular.json
│   └── package.json
│
└── asset-management-backend/
    └── asset-management-backend/
        ├── src/main/java/com/assetmanagement/
        │   └── asset_management_backend/
        │       ├── config/
        │       ├── controller/
        │       ├── dto/
        │       ├── entity/
        │       ├── exception/
        │       ├── repository/
        │       ├── security/
        │       └── service/
        ├── src/main/resources/
        │   └── application.properties
        └── pom.xml
Prerequisites
Install the following before running the project:
- Node.js and npm
- Angular CLI compatible with Angular 22
- Java Development Kit (JDK) 21
- PostgreSQL
- Maven (or use the included Maven wrapper)
Setup and Run
1. Clone the repository
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd <YOUR_REPOSITORY_FOLDER>
2. Configure the PostgreSQL database
Create a PostgreSQL database named:
CREATE DATABASE asset_management;
Configure the backend database connection in asset-management-backend/asset-management-backend/src/main/resources/application.properties, or provide equivalent environment-specific configuration.

Important: The current backend configuration uses spring.jpa.hibernate.ddl-auto=validate. Hibernate validates the database schema; it does not automatically create or update the tables. Ensure the required schema is available before starting the backend.
3. Run the backend
Open a terminal in the backend project directory:
cd asset-management-backend/asset-management-backend
On Windows:
.\mvnw.cmd spring-boot:run
On macOS/Linux:
./mvnw spring-boot:run
The backend uses Spring Boot's configured server port. If no custom port is configured, Spring Boot defaults to 8080.
4. Run the frontend
Open another terminal:
cd asset-management-frontend
npm install
npm start
Open the application at:
http://localhost:4200
The frontend currently calls the backend at http://localhost:8080.
Main API Routes
The backend exposes the following controller route groups:
Area	Base route	Available operations
Authentication	/api/auth	POST /login
Assets	/api/assets	Create, list, get by ID, update, delete
Asset history	/api/asset-history	Get asset history
Dashboard	/api/dashboard	GET /summary
Hardware requests	/api/hardware-requests	Create, list, get, delete, filter, approve, cancel
Bulk requests	/api/requests/bulk	Upload and save bulk request data
Hardware request bulk	/api/hardware-requests	Bulk upload and download template
Users	/api/users	Create, list, get by ID, update, delete


For exact request and response formats, refer to the corresponding controller and DTO classes in the backend source.
Frontend Routes
Route	Page
/login	Login
/	Dashboard
/request-form	Hardware request form
/assets	Asset management
/users	User management
/history	History
/history/:id	Request history/details


The application redirects unknown routes to the login page. The main application routes are protected by the frontend authentication guard.
Build and Test
Frontend
cd asset-management-frontend
npm run build
npm test
Backend
cd asset-management-backend/asset-management-backend
.\mvnw.cmd test
On macOS/Linux, use ./mvnw test.
Configuration Notes
- Frontend API calls currently target http://localhost:8080.
- Backend database settings are configured in application.properties.
- The backend uses JWT-based authentication support.
- Ensure the frontend and backend are both running and that the backend CORS configuration allows the frontend origin.
Security
- Never push database passwords, JWT signing secrets, access tokens, or personal credentials to a public repository.
- Replace development secrets with environment variables or a secure configuration mechanism before deployment.
- Review the backend's development logging and error-detail settings before production use.
Future Improvements
Potential areas for further development include deployment configuration, expanded automated test coverage, and production-grade secret management.
