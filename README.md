# Asset Management System (AMS)

A full-stack web application designed to streamline organizational asset management, hardware request workflows, asset tracking, and administrative operations through a centralized platform.

## Overview

The Asset Management System (AMS) provides a centralized solution for managing organizational assets and hardware requests. It enables administrators and users to interact with asset records, manage hardware requests, monitor asset activity, and access dashboard information through an intuitive web interface.

The application follows a client-server architecture, consisting of an Angular frontend and a Spring Boot REST API backend, with PostgreSQL serving as the primary relational database.

The system incorporates JWT-based authentication, protected application routes, and role-based application workflows to support secure access and efficient asset management.

## Technology Stack

### Frontend

- Angular 22
- TypeScript
- Angular Router
- Angular Forms
- RxJS
- Chart.js
- SweetAlert2
- HTML5 and CSS3

### Backend

- Java 21
- Spring Boot 4.1.0
- Spring Web
- Spring Data JPA
- Spring Security
- JWT Authentication (JJWT 0.12.7)
- Apache POI (Excel Processing)
- Apache Commons CSV

### Database

- PostgreSQL

## Key Features

### Authentication and Security
- User authentication through backend login APIs.
- JWT-based authentication using Spring Security.
- Protected frontend routes through authentication guards.

### Dashboard
- Centralized dashboard for accessing asset management summary information.
- Visual representation of dashboard information using Chart.js.

### Asset Management
- Create, view, update, and delete organizational asset records.
- Maintain centralized asset information.

### Hardware Request Management
- Submit hardware requests.
- View request details and request records.
- Approve or cancel hardware requests.
- Access request-related information and history.

### Bulk Data Operations
- Upload asset and request data through bulk operations.
- Download hardware request bulk-upload templates.
- Support Excel and CSV processing.

### User Management
- View user records.
- Create and update users.
- Delete user records.

### History and Tracking
- Review asset activity history.
- Access request-related history and details.

## Application Architecture

The application follows a frontend-backend architecture:

```text
              USER
                |
                v
       ANGULAR FRONTEND
          (Port 4200)
                |
                | HTTP / REST API
                v
       SPRING BOOT BACKEND
          (Port 8080)
                |
        +-------+-------+
        |       |       |
        v       v       v
   CONTROLLERS SERVICES SECURITY
                |
                v
          REPOSITORIES
                |
                v
           POSTGRESQL
```

**Frontend:** Handles the user interface, navigation, forms, and API communication.

**Backend:** Processes business operations, exposes REST endpoints, manages authentication, and handles application logic.

**Database:** PostgreSQL stores application data and supports persistent asset and request management.

## Project Structure

```text
Asset-Management-System/
│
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
        │
        ├── src/main/resources/
        │   └── application.properties
        │
        └── pom.xml
```

## Prerequisites

Ensure the following tools are installed:

- Node.js and npm
- Angular CLI compatible with Angular 22
- Java Development Kit (JDK 21)
- PostgreSQL
- Maven (or use the included Maven Wrapper)

## Getting Started

### 1. Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd <YOUR_REPOSITORY_FOLDER>
```

### 2. Configure the Database

Create a PostgreSQL database:

```sql
CREATE DATABASE asset_management;
```

Configure the database connection in:

```text
asset-management-backend/asset-management-backend/src/main/resources/application.properties
```

Update the database URL, username, and password according to your local PostgreSQL configuration.

**Important:** The backend currently uses:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

This setting validates the existing database schema rather than automatically creating or updating tables. Ensure that the required database schema is available before starting the backend.

### 3. Start the Backend

Navigate to the backend project directory:

```bash
cd asset-management-backend/asset-management-backend
```

**Windows:**

```bash
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

The backend runs on the configured Spring Boot server port. If no custom port is specified, the default port is `8080`.

### 4. Start the Frontend

Open a separate terminal and navigate to the frontend directory:

```bash
cd asset-management-frontend
```

Install the dependencies:

```bash
npm install
```

Start the Angular development server:

```bash
npm start
```

Access the application at:

**http://localhost:4200**

The frontend currently communicates with the backend at:

**http://localhost:8080**

## API Endpoints

The backend exposes REST API endpoints through the following controller route groups:

| Module | Base Route | Supported Operations |
|---|---|---|
| Authentication | `/api/auth` | User login |
| Assets | `/api/assets` | Create, retrieve, update, and delete assets |
| Asset History | `/api/asset-history` | Retrieve asset history |
| Dashboard | `/api/dashboard` | Retrieve dashboard summary |
| Hardware Requests | `/api/hardware-requests` | Create, retrieve, filter, approve, cancel, and delete requests |
| Bulk Requests | `/api/requests/bulk` | Upload and save bulk request data |
| Hardware Request Bulk | `/api/hardware-requests` | Bulk upload and template download |
| Users | `/api/users` | Create, retrieve, update, and delete users |

For detailed request and response specifications, refer to the corresponding controller and DTO classes in the backend source code.

## Frontend Routes

| Route | Description |
|---|---|
| `/login` | User login |
| `/` | Dashboard |
| `/request-form` | Hardware request submission |
| `/assets` | Asset management |
| `/users` | User management |
| `/history` | Activity history |
| `/history/:id` | Request history and details |

The application uses frontend authentication guards to protect the main application routes. Unknown routes redirect users to the login page.

## Build and Testing

### Frontend

Navigate to the frontend directory:

```bash
cd asset-management-frontend
```

Build the application:

```bash
npm run build
```

Run frontend tests:

```bash
npm test
```

### Backend

Navigate to the backend directory:

```bash
cd asset-management-backend/asset-management-backend
```

Run backend tests:

**Windows:**

```bash
.\mvnw.cmd test
```

**macOS / Linux:**

```bash
./mvnw test
```

## Configuration and Deployment Notes

- The frontend currently targets the backend API at `http://localhost:8080`.
- Database connection settings are maintained in the backend `application.properties` file.
- JWT authentication is implemented using Spring Security.
- Ensure the backend CORS configuration permits requests from the frontend origin.
- The PostgreSQL schema must be initialized before backend execution because Hibernate is configured to validate the schema.

## Security Considerations

- Never commit database credentials, JWT signing secrets, access tokens, or personal credentials.
- Use environment variables or secure configuration management for sensitive application properties.
- Review development logging and error-detail configurations before production deployment.
- Ensure authentication and authorization rules are appropriately configured for deployment.

## Future Enhancements

Potential areas for further development include:

- Production deployment configuration.
- Expanded automated testing and test coverage.
- Improved reporting and analytics.
- Production-grade secret and configuration management.
- Additional asset tracking and management capabilities.

## Author

**Dikshitha Ramesh**
