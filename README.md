# LeetCode Daily Challenges API

A Spring Boot RESTful web service that integrates with the LeetCode GraphQL API to fetch daily coding challenges. This application allows users to register, authenticate securely via JSON Web Tokens (JWT), and track their success or failure history on daily challenges.

## Features
- **User Authentication**: Secure user registration and login using Spring Security and JWT.
- **LeetCode Integration**: Connects directly to the LeetCode GraphQL API to fetch the active "Question of Today".
- **History Tracking**: Allows authenticated users to record their attempts (success/failure) for coding challenges.
- **HATEOAS Compliance**: Implements Hypermedia as the Engine of Application State (HATEOAS) principles for discoverable REST API responses.
- **In-Memory Database**: Utilizes an embedded H2 database for zero-config local testing and development.

## Tech Stack
- **Java 17**
- **Spring Boot 3.x**
  - Spring Web (REST APIs)
  - Spring Data JPA (Database access)
  - Spring Security (Authentication/Authorization)
  - Spring HATEOAS (Hypermedia-driven responses)
- **Database**: H2 (In-memory)
- **Security**: JJWT (Java JWT)
- **Build Tool**: Maven

## Getting Started

### Prerequisites
- Java 17 installed on your machine.

### Running the Application Locally
1. Clone the repository:
   ```bash
   git clone https://github.com/Sanimuhammad09/Give-Me-The-Code.git
   cd Give-Me-The-Code
   ```

2. Run the application using the Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```

3. The application will start on port `8080`.

### Accessing the Database (H2 Console)
You can view the raw database tables via the H2 console:
- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: *(leave blank)*

## API Endpoints

### 1. Authentication
All endpoints except auth require an `Authorization` header containing the JWT token: `Bearer <your_token>`.

- `POST /api/auth/register` - Register a new user.
  - Body: `{"username": "testuser", "password": "password123"}`
- `POST /api/auth/login` - Login to receive a JWT token.
  - Body: `{"username": "testuser", "password": "password123"}`
  - Returns: `{"token": "eyJhb..."}`

### 2. Challenges
- `GET /api/challenges` - List all challenges stored in the local database.
- `GET /api/challenges/{id}` - Get a specific challenge by ID.
- `POST /api/challenges/daily` - Fetch today's daily challenge from LeetCode, save it to the local database, and return it.

### 3. User History
- `GET /api/history` - Get your complete attempt history.
- `POST /api/history/attempt?challengeId={id}&success={true/false}` - Record an attempt for a challenge.
