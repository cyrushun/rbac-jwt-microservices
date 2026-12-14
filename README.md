# Microservices Pattern 1: Rich JWT + API Gateway
Best for: Simple microservices where you only need to protect API endpoints, not specific data rows.
In this approach, the Identity Provider (IdP) or a dedicated Auth Service issues a JWT containing the user's roles/permissions. The API Gateway validates the JWT, and the microservices simply trust the token.
How it works:
Login: User logs in. The Auth Service queries Postgres, builds a JWT with roles: ["ADMIN", "document:write"], and signs it.
API Gateway: Intercepts the request, verifies the JWT signature, and optionally routes based on roles.
Microservices: Extract the JWT, read the roles claim, and use Spring Security's @PreAuthorize("hasAuthority('document:write')").
The "Dynamic" Problem:
Because the permissions are baked into the JWT, if an Admin changes a user's role in Postgres, the user won't see the change until their JWT expires (e.g., 1 hour later) and they get a new token.
Fix: Use short-lived Access Tokens (5 mins) + Refresh Tokens, or implement a "Token Revocation/Refresh" mechanism via WebSockets or polling when permissions change.

## Architecture

- **Eureka Server** (8761): Service Discovery
- **API Gateway** (8081): Routes requests, validates JWT
- **Auth Service** (8080): Issues Rich JWTs with permissions
- **User Service** (8082): Microservice A
- **Order Service** (8083): Microservice B (calls User Service)
- **Analytics Service** (8084): Microservice C

## Quick Start

### 1. Start PostgreSQL

docker-compose up -d postgres

mvn clean install

# Edit & C:\Windows\System32\drivers\etc\hosts

add 127.0.0.1 xxx.mshome.net
where xxx.mshome.net is eureka start hostname

# Terminal 1: Eureka

cd eureka-server && mvn spring-boot:run

# Terminal 2: Auth Service

cd auth-service && mvn spring-boot:run

# Terminal 3: API Gateway

cd api-gateway && mvn spring-boot:run

# Terminal 4: User Service

cd user-service && mvn spring-boot:run

# Terminal 5: Order Service

cd order-service && mvn spring-boot:run

# Terminal 6: Analytics Service

cd analytics-service && mvn spring-boot:run

### 1. Login as Alice

POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
"username": "alice",
"password": "password"
}

### 2. Create Order (Replace YOUR_TOKEN below with Alice's token)

POST http://localhost:8081/api/orders
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
"productName": "Laptop",
"quantity": 1
}

### 3. Get Analytics (Should fail with 403)

GET http://localhost:8081/api/analytics/reports
Authorization: Bearer YOUR_TOKEN

How shared-security work!

The 4 Pillars of shared-security
When a microservice imports this module, it gets four critical pieces of machinery:

A. The SecurityConfig (The Bouncer)
This is a standard Spring @Configuration class. When a microservice starts, this class tells Spring Boot how to set up its SecurityFilterChain.
What it does: It disables CSRF (because we are using stateless JWTs, not browser cookies), forces every request to be authenticated, and tells Spring to use OAuth2 Resource Server standards.
How it works: It uses the @EnableMethodSecurity annotation, which activates the @PreAuthorize("hasAuthority('...')") magic in your controllers.

B. The JwtDecoder (The ID Scanner)
Spring Security needs to know how to read the JWT.
What it does: It reads the secret-key from the microservice's application.yml and creates a NimbusJwtDecoder.
How it works: When a request arrives with a JWT, this decoder mathematically verifies the HMAC-SHA256 signature. If the signature matches the secret key, it proves the token was issued by your Auth Service and hasn't been tampered with.

C. The RichJwtConverter (The Translator)
This is the most important part for your specific architecture. By default, Spring Security only understands standard claims like scope or roles. It doesn't know what to do with your custom "permissions": ["user:read", "order:create"] array.
What it does: It intercepts the validated JWT, looks inside the payload, extracts the permissions and roles arrays, and converts them into Spring Security GrantedAuthority objects.
How it works: It maps the string "user:read" to a SimpleGrantedAuthority("user:read"). This is what allows @PreAuthorize("hasAuthority('user:read')") to actually work!

D. The TokenPropagationInterceptor (The Passport Stamp)
This is what makes Phase 4 (Microservice-to-Microservice communication) work.
What it does: It intercepts outgoing HTTP requests made by RestClient.
How it works:
It looks at the current thread's SecurityContextHolder (which holds the user's JWT).
It extracts the raw JWT string.
It adds Authorization: Bearer <token> to the header of the outgoing HTTP request.
This allows the User Service to automatically pass Alice's token to the Order Service without the developer writing a single line of extra code.

How a Microservice "Plugs In" to It
For a microservice to use this shared logic, two things must happen:
Step 1: The Maven Dependency
In the microservice's pom.xml, you add:

<dependency>
<groupId>com.example</groupId>
<artifactId>shared-security</artifactId>
<version>1.0.0</version>
</dependency>

This tells Maven: "Download the compiled JAR file of the shared-security module and put it on the classpath."
Step 2: The @Import Annotation
In the main application class (e.g., UserServiceApplication.java), you add:

@SpringBootApplication
@Import(SecurityConfig.class)
public class UserServiceApplication { ... }

This tells Spring Boot: "Hey, look inside the shared-security JAR, find the SecurityConfig class, and load its beans (the Bouncer, the ID Scanner, and the Translator) into this application's context."

4. The Lifecycle of a Request (Visualizing the Flow)
   When a request hits the User Service, here is how the shared-security module handles it:
   Request Arrives: GET /api/users/alice/profile with Authorization: Bearer eyJ...
   The Bouncer (SecurityConfig): Intercepts the request. Sees it requires authentication.
   The ID Scanner (JwtDecoder): Takes eyJ..., uses the secret key, and verifies the signature. If valid, it creates a Jwt object.
   The Translator (RichJwtConverter): Looks at the Jwt object. Sees "permissions": ["user:read"]. Converts it to SimpleGrantedAuthority("user:read").
   Context Storage: Spring Security stores this authority in the SecurityContextHolder (ThreadLocal) for the current request.
   Controller Execution: The @PreAuthorize("hasAuthority('user:read')") annotation checks the SecurityContextHolder. It sees user:read is there. Access Granted!
   Outgoing Call (Optional): If the User Service needs to call the Inventory Service, the Passport Stamp (TokenPropagationInterceptor) grabs the JWT from the SecurityContextHolder and attaches it to the new HTTP request.
   
This is one of the most important architectural concepts in modern Spring Boot!
The short answer is: The API Gateway uses a completely different "engine" under the hood than your other microservices.

Other Microservices (User, Order, Auth): Use Spring Web MVC (Servlet-based, runs on Tomcat). They require SecurityFilterChain.

API Gateway: Uses Spring WebFlux (Reactive, runs on Netty). It requires SecurityWebFilterChain.

You cannot use SecurityFilterChain in the Gateway because it will literally crash the application. Here is the detailed breakdown of why this happens.   

1. Why does the API Gateway use WebFlux?
An API Gateway's only job is to sit at the front door and route thousands of incoming requests to the right microservices.
If the Gateway used the standard Servlet (Tomcat) model, it would need a dedicated Thread for every single incoming user. If 10,000 users hit the Gateway at once, the Gateway would run out of threads and crash.
By using WebFlux (Reactive), the Gateway can handle tens of thousands of concurrent connections using only a handful of threads. It is vastly superior for routing traffic.

2.Why don't we just make EVERYTHING WebFlux?
If WebFlux is so fast, why did we build the User, Order, and Auth services using standard Web MVC (Servlet)?
Database Compatibility: Standard microservices talk to relational databases (PostgreSQL) using JPA/Hibernate. JPA is blocking by nature. Mixing blocking database calls with non-blocking WebFlux requires complex workarounds. Standard Web MVC handles blocking database calls perfectly.
Learning Curve: WebFlux requires you to return Mono<T> and Flux<T> everywhere. It is much harder to write and debug than standard synchronous Java code.
The Best Practice Architecture:
Use WebFlux for the API Gateway (where high-concurrency routing is critical), and use Web MVC (Servlet) for your backend microservices (where standard database operations and simpler code are preferred).

Summary
The API Gateway uses SecurityWebFilterChain because it runs on Netty (WebFlux), not Tomcat (Servlet). It's a completely different runtime environment optimized for high-speed traffic routing, which requires its own specific Spring Security configuration.

How AuthZ service work!
Imagine you send a POST request to create an order. Here is the millisecond-by-millisecond breakdown:
The Request Arrives:
Postman sends a request to http://localhost:8081/api/orders. The API Gateway routes it to the Order Service.
The Bouncer Stops It (@PreAuthorize):
Spring Security sees the @PreAuthorize("hasPermission('order:create')") annotation on your OrderController. It pauses the request.
The PEP Takes Over (CustomPermissionEvaluator):
Spring Security looks for a bean that knows how to handle hasPermission. It finds your CustomPermissionEvaluator (from the shared-security library).
The HTTP Call is Made (AuthzClient):
The CustomPermissionEvaluator calls authzClient.checkPermission("alice", "order:create").
The AuthzClient uses RestClient to make an internal HTTP POST request to http://localhost:8085/api/authz/check.
🎯 AuthzController is Called:
That HTTP request travels over the network and hits the AuthZ Service. Spring routes it to your AuthzController.checkPermission() method.
The Decision is Made:
The AuthzController queries the database, returns {"allowed": true}, and the AuthzClient passes that true back to the CustomPermissionEvaluator.
Business Logic Runs:
Spring Security unpauses the request, and your OrderController.createOrder() method finally executes.