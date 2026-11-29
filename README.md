# PS016 – Hospitality Inventory Control & Dynamic Room Reservation Platform

A Spring Boot microservices project designed for **Spring Tool Suite (STS)**. It covers the tasks in the PS016 registration brief:

- JWT authentication for users/admins
- Room Service for hotel/room details and date-based availability
- Booking Service for reservations
- Payment Service for simulated transactions
- Inter-service communication: Booking → Payment → Room update
- Eureka service registration/discovery
- Spring Cloud API Gateway routing
- Load balancing with Eureka + `@LoadBalanced` WebClient
- Unit/integration-style tests
- Docker / Docker Compose deployment
- Responsive frontend with a butter-yellow + light-blue + sage-green theme

## Architecture

```text
Browser
   |
   v
API Gateway :8080  ----> Eureka Server :8761
   |                         ^
   +--> Auth Service :8081 ---|
   +--> Room Service :8082 ---|
   +--> Booking Service :8083-|
   +--> Payment Service :8084-|

Booking Service --REST--> Payment Service
Booking Service --REST--> Room Service (reserve/release)
```

## Demo credentials

**Admin**
- Email: `admin@ps016.com`
- Password: `Admin@123`

**Customer**
- Email: `user@ps016.com`
- Password: `User@123`

The application also lets you create a customer account and an admin account from the UI. Admin signup uses the demo code `PS016-ADMIN`.

## Run in STS

1. Install **JDK 17** and **Spring Tool Suite 4**.
2. In STS: `File → Import → Existing Maven Projects` and select this root folder.
3. Start the services in this order:
   - `EurekaServerApplication`
   - `AuthServiceApplication`
   - `RoomServiceApplication`
   - `PaymentServiceApplication`
   - `BookingServiceApplication`
   - `ApiGatewayApplication`
4. Open `http://localhost:8080`.
5. Eureka dashboard: `http://localhost:8761`.

Maven will download dependencies on the first build. You can also run from the root with:

```bash
mvn clean install
```

## Docker

From the project root:

```bash
docker compose up --build
```

Then open `http://localhost:8080`.

## Notes

- Payment is intentionally a **demo/simulated payment gateway**; it does not charge real cards.
- ID proof is represented by proof type/number and an optional file name for academic-demo purposes. Do not upload real sensitive identity documents to a demo deployment.
- H2 is used to keep the project easy to run in STS. Each service has its own database file under `./data` when run locally.
- The frontend is packaged inside the API Gateway, so the entire demo is available from one URL.
"# hospitality" 
"# hospitality" 
