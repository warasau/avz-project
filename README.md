# AVZ-Project: Server-Client Antivirus Solution

## Overview

A secure Spring Boot backend service for an antivirus solution. The system provides authentication, authorization, license management, signature updates, and audit logging capabilities. Built as a continuation of the management system, now adapted for antivirus infrastructure.

## Architecture

Based on the provided architecture diagram, the system consists of several microservices:
- [x] Authorization Service - JWT-based authentication with access/refresh tokens and role-based access control
- [ ] Device Licensing Service - Device binding, usage limits, and license validation
- [ ] Signature Management - Signature upload, publication, and revocation
- [ ] Update Service - Manifest management and database versioning
- [ ] Audit Service - Event logging for user actions
- [ ] S3 Integration - Pre-signed URL generation for secure file downloads

## Technologies Used

* **Java 21**
* *Maven**
* **Spring Boot 3.5.6**
* **Spring Security with JWT**
* **Spring Data JPA (Hibernate)**
* **PostgreSQL**
* `- S3 API Compatibility`
* **Docker Compose**
* **HTTPS/TLS**

## Getting Started
   
1. Configure Environment 
- Create a .env file in the project root using .env.example

2. HTTPS/TLS Setup
- The application runs on HTTPS by default. A three-tier certificate chain is used:
  * Root CA - Self-signed root certificate
  * Intermediate CA - Signed by Root CA
  * Server Certificate - Signed by Intermediate CA
- The Root CA certificate (rootCA.crt) must be imported into your client's trust store.
- The Server Certificate must be located at the path `./src/main/resources`
   
3. Run the Database
```bash
   docker-compose up -d
```

4. Run the Application
```bash
   mvn spring-boot:run
```
The application will be available at https://localhost:8081.

## Endpoints

### lab 1 
#### System Information
Method	| Endpoint	| Description |
-|-|-|
GET	| /	| Project information and status |

#### Authentication (Public)
Method	| Endpoint	| Description                                |
-|-|--------------------------------------------|
POST	| /auth/register	| Register a new user                        |
POST |	/auth/login	| Authenticate and receive JWT tokens        |
POST	| /auth/refresh | 	Refresh access token using refresh token  |

Login Request:
```json
{
"username": "user",
"password": "password"
}
```
Login Response:
```json
{
"accessToken": "eyJh...",
"refreshToken": "eyJh..."
}
```

#### Admin Operations (Requires ADMIN role)
Method	| Endpoint	| Description |
-|-|-|
POST	| /api/admin/users/{id}/status?enabled={boolean} |	Block/unblock user |
POST	| /api/admin/users/{id}/roles |	Update user roles |

Update Roles Request:
```json
{
"roles": ["list of roles"]
}
```