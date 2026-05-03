# AVZ-Project: Server-Client Antivirus Solution

## Overview

A secure Spring Boot backend service for an antivirus solution. The system provides authentication, authorization, license management, signature updates, and audit logging capabilities. Built as a continuation of the management system, now adapted for antivirus infrastructure.

## Architecture

Based on the provided architecture diagram, the system consists of several microservices:
- [x] Authorization Service - JWT-based authentication with access/refresh tokens and role-based access control
- [x] Device Licensing Service - Device binding, usage limits, and license validation
- [x] Signature Management - Signature upload, publication, and revocation
- [x] Update Service - Manifest management and database versioning
- [ ] Audit Service - Event logging for user actions
- [x] S3 Integration - Pre-signed URL generation for secure file downloads

## Technologies Used

* **Java 21**
* **Maven**
* **Spring Boot 3.5.6**
* **Spring Security with JWT**
* **Spring Data JPA (Hibernate)**
* **PostgreSQL**
* **S3 API Compatibility**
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

## API Endpoints

#### System Information
Method	| Endpoint | Description                    |
--------|----------| -------------------------------|
GET	    | /	       | Project information and status |

#### Authentication (Public)
Method	| Endpoint	     | Description                               |
--------|----------------| ------------------------------------------|
POST	| /auth/register | Register a new user                       |
POST    | 	/auth/login	 | Authenticate and receive JWT tokens       |
POST	| /auth/refresh  | Refresh access token using refresh token  |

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

#### User Operations (Requires USER role)
Method	| Endpoint	                 | Description             |
--------|----------------------------|-------------------------|
GET	    | /api/user/profile          | 	Show user's profile    |
PUT  	| /api/user/profile          | 	Change user's profile  |
POST    | /api/user/change-password  | 	Change user's password |


#### Admin Operations (Requires ADMIN role)
`with users`

Method	| Endpoint	                     | Description             |
--------|--------------------------------|-------------------------|
GET 	| /api/admin/users               | 	List all users         |
GET	    | /api/admin/users/{id}          | 	Show user's profile    |
PUT	    | /api/admin/users/{id}/profile  | 	Change user's profile  |
PUT	    | /api/admin/users/{id}/status   | 	Block or delete user   |
POST    | /api/admin/users/{id}/roles    | 	Update user's roles    |
POST    | /api/admin/users/{id}/password | 	Change user's password |

`with licenses`

Method	| Endpoint	               | Description                |
--------|--------------------------|----------------------------|
GET     | /api/admin/licenses      | Get all licenses           |
PUT	    | /api/admin/licenses/{id} | Update an existing license |
POST	| /api/admin/licenses	   | Create a new license       |
DELETE	| /api/admin/licenses/{id} | Delete a license           |

`with license types`

Method	| Endpoint	                    | Description                    |
--------|-------------------------------|--------------------------------|
GET     | /api/admin/license-types      | Get all license types          |
PUT	    | /api/admin/license-types/{id} | Update an existing license type|
POST	| /api/admin/license-types	    | Create a new license type      |
DELETE	| /api/admin/license-types/{id} | Delete a license type          |

`with products`

Method	| Endpoint	               | Description                  |
--------|--------------------------|------------------------------|
GET     | /api/admin/products      | Get all products             |
PUT	    | /api/admin/products/{id} | Update an existing product   |
POST	| /api/admin/products	   | Create a new product         |
DELETE	| /api/admin/products/{id} | Delete a product             |

`with devices`

Method	| Endpoint	              | Description                 |
--------|-------------------------|-----------------------------|
GET     | /api/admin/devices      | Get all devices             |
DELETE	| /api/admin/devices/{id} | Delete a device             |

`with signatures`

 Method  | Endpoint                                  | Description                                               |
---------|-------------------------------------------|-----------------------------------------------------------|
 GET     | /api/admin/signature/{id}/history         | View all previous versions of the signature               |
 GET     | /api/admin/signature/{id}/audit           | View audit trail (who changed what and when)              |
 PUT     | /api/admin/signature/{id}                 | Update existing signature (saves previous to history)     |
 POST    | /api/admin/signature                      | Add a new malware signature (generates digital signature) |
POST     | /api/admin/signature-files/upload         | Add a new malware signature from file to the S3 storage   |
POST     | /api/admin/signature-files/presigned-urls | Create links to get files from the S3 storege             |
 DELETE  | /api/admin/signature/{id}                 | Logically delete signature (status DELETED)               |

#### Client api
 Method	| Endpoint	                              | Description                                                          |
--------|-----------------------------------------|-----------------------------------------------------------------------|
 GET    | /api/client/signature                   | Get full database of ACTUAL signatures                                |
 GET    | /api/client/signature/increment         | Get signatures changed since timestamp (?since=...)                   |
 GET    | /api/client/binary-signatures/full      | Get full database of ACTUAL signatures in binary format               |
 GET    | /api/client/binary-signatures/increment | Get signatures in binary format changed since timestamp (?since=...)  |
 POST   | /api/client/signature/by-ids            | Get specific signatures by providing a list of UUIDs                  |
 POST   | /api/client/binary-signatures/by-ids    | Get specific signatures by providing a list of UUIDs in binary format |
 POST   | /api/client/licenses/activate           | Activate a license for a device                                       |
 POST   | /api/client/licenses/renew              | Renew an existing license                                             |
 POST   | /api/client/licenses/check              | Check license status                                                  |
 POST   | /api/client/licenses/verify-ticket      | Check ticket signature                                                |
