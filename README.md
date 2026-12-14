# MediFind – Smart Medicine Finder & Delivery Optimization Platform

MediFind is a full-stack platform that helps customers find multiple medicines across nearby pharmacies.

A customer can search for several medicines at once. The system checks pharmacy inventories, compares stock availability and prices, calculates distance, and recommends the most suitable pharmacy or combination of pharmacies.

The platform also includes simulated delivery assignment, route optimization, and dynamic delivery pricing.

> **Project status:** Under development. Features described in this README represent the planned project scope and should not be considered completed until implemented and tested.

---

## 1. Main Objectives

- Search for multiple medicines in a single request.
- Compare medicine availability across different pharmacies.
- Find the best single pharmacy for a medicine list.
- Find an efficient combination of pharmacies when one pharmacy cannot fulfil the entire request.
- Consider medicine quantities, stock availability, price, distance, and estimated travel time.
- Simulate delivery assignment using predefined delivery personnel.
- Calculate delivery charges using distance, travel time, and pickup locations.
- Provide separate dashboards for customers, pharmacies, and administrators.

---

## 2. Technology Stack

### Backend
- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- MySQL 8
- Redis
- Maven
- Swagger / OpenAPI

### Frontend
- React.js
- JavaScript
- Tailwind CSS
- React Router
- Axios

### Algorithms and Maps
- Greedy Set Cover Approximation
- Pharmacy Matching Algorithm
- Delivery Assignment Algorithm
- Route Optimization
- OpenStreetMap
- Leaflet
- OSRM Routing API

### DevOps and Testing
- Docker
- Docker Compose
- JUnit 5
- Mockito
- Git and GitHub

### Deployment Plan
- Frontend: Netlify
- Backend: Render or another suitable hosting provider
- Database: Cloud-hosted MySQL
- Cache: Cloud-hosted Redis

---

## 3. Main Modules

### Customer Module
- Register and log in.
- Search for multiple medicines.
- Enter required medicine quantities.
- View matching pharmacies.
- Compare pharmacy prices and availability.
- View estimated distance and travel time.
- Review order details.
- View order history.

### Pharmacy Module
- Pharmacy registration.
- Pharmacy profile management.
- Add and update medicines.
- Manage inventory and stock quantities.
- Set medicine prices.
- View incoming orders.
- Update order preparation status.

### Admin Module
- Manage customers and pharmacy accounts.
- Verify pharmacy registrations.
- Monitor pharmacy inventory.
- Monitor customer orders.
- Manage simulated delivery personnel.
- Generate delivery assignments.
- Configure delivery pricing rules.
- Monitor delivery status and route plans.

---

## 4. Smart Medicine Search

The main feature of MediFind is its multi-medicine search system.

For example, a customer requests:

| Medicine | Required Quantity |
|---|---:|
| Medicine A | 2 |
| Medicine B | 1 |
| Medicine C | 3 |
| Medicine D | 1 |

The system checks registered pharmacy inventories and evaluates which pharmacies can fulfil the request.

### Search Results

The system provides two types of recommendations:

**A. Best Single Pharmacy**

Find the pharmacy that can fulfil the largest portion of the requested medicines while considering:
- Required quantities.
- Available stock.
- Distance from the customer.
- Estimated travel time.
- Medicine prices.

**B. Best Pharmacy Combination**

If one pharmacy cannot fulfil the complete request, the system finds a combination of pharmacies that can cover the requested medicines.

The initial implementation will use a Greedy Set Cover-based approximation to select pharmacies efficiently.

The algorithm will consider stock quantities, not just whether a medicine exists in inventory.

---

## 5. Delivery Assignment Simulation

MediFind will use simulated delivery personnel. It will not require real delivery workers, live GPS tracking, or WebSocket connections.

Each simulated delivery person will have:
- Name and basic profile.
- Predefined location.
- Availability status.
- Maximum delivery capacity.
- Current assignment status.

### Delivery Status

- AVAILABLE
- ASSIGNED
- GOING_TO_PHARMACY
- PICKED_UP
- GOING_TO_CUSTOMER
- DELIVERED
- OFFLINE

An administrator can trigger status changes through the dashboard.

### Assignment Logic

The Java backend will evaluate:
- Delivery person availability.
- Delivery person location.
- Pharmacy pickup locations.
- Customer delivery location.
- Estimated travel distance and time.
- Delivery capacity.

The system can assign multiple delivery personnel when the selected pharmacies are too far apart or one delivery person cannot handle the complete delivery efficiently.

---

## 6. Route Optimization

MediFind will use road-network information instead of relying only on straight-line geographical distance.

Planned tools:

- **OpenStreetMap:** Map data.
- **Leaflet:** Map display in React.
- **OSRM:** Road distance, estimated travel time, and route information.

The Java backend will make the assignment decisions. OSRM will provide routing information to support those decisions.

The initial version will use a simple route optimization heuristic. More advanced optimization can be added later.

---

## 7. Dynamic Delivery Pricing

The pricing module will calculate delivery charges using configurable rules.

Possible factors include:
- Base delivery charge.
- Total road distance.
- Estimated delivery time.
- Number of pharmacy pickups.
- Number of delivery personnel required.
- Optional peak-time surcharge.

The system will keep customer delivery charges separate from estimated operational delivery costs.

---

## 8. Database Architecture

MySQL will be the primary database and source of truth.

Planned database tables include:

| Table | Purpose |
|---|---|
| users | Customer, pharmacy, and admin accounts |
| pharmacies | Pharmacy details and locations |
| medicines | Medicine catalogue |
| pharmacy_inventory | Pharmacy-specific stock and prices |
| search_requests | Customer medicine search requests |
| search_request_items | Medicines and quantities in a search |
| search_results | Pharmacy matching results |
| orders | Customer orders |
| order_items | Medicines included in orders |
| delivery_persons | Simulated delivery personnel |
| deliveries | Delivery assignments |
| delivery_stops | Pharmacy pickup and customer stops |
| delivery_status_history | Delivery status history |
| pricing_rules | Configurable delivery pricing |

The final schema will be refined during database design.

---

## 9. Redis Caching

Redis will be used to improve performance for frequently requested data.

Planned caching areas:
- Common medicine searches.
- Medicine catalogue information.
- Frequently accessed pharmacy information.

MySQL remains the source of truth. Inventory updates must invalidate or refresh related cached data to avoid displaying outdated stock.

---

## 10. Security

Planned security features:

- JWT-based authentication.
- Access and refresh tokens.
- BCrypt password hashing.
- Role-based authorization.
- Separate permissions for customers, pharmacies, and administrators.
- Input validation.
- Centralized exception handling.
- Secure API configuration.

Prescription-only medicines will require appropriate prescription verification before an order can be accepted. The project will not provide a way to bypass prescription requirements.

---

## 11. Project Architecture

MediFind will follow a **Modular Monolith** architecture.

The backend will be one Spring Boot application with separate business modules. The React frontend will be maintained as a separate application in the same GitHub repository.

Planned backend modules:

```text
com.medifind
├── auth
├── user
├── pharmacy
├── medicine
├── inventory
├── search
│   └── algorithm
├── order
├── delivery
│   ├── assignment
│   ├── simulation
│   └── routing
├── pricing
├── config
├── security
└── common
    └── exception
```

---

## 12. Repository Structure

The project will use a single GitHub repository.

```text
medifind/
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   ├── package.json
│   └── Dockerfile
│
├── docker-compose.yml
├── .gitignore
└── README.md
```

---

## 13. Deployment Architecture

The frontend and backend will be deployed separately while remaining in the same GitHub repository.

### Frontend – Netlify
- Connect the GitHub repository.
- Set the base directory to `frontend`.
- Build command: `npm run build`.
- Publish directory: `dist`.

### Backend – Render
- Connect the same GitHub repository.
- Set the root directory to `backend`.
- Build the Spring Boot application.
- Configure the service to run the generated JAR file.

### Database and Cache
- Use cloud-hosted MySQL and Redis.
- Store credentials and connection details in environment variables.
- Never commit passwords, tokens, or production secrets to GitHub.

### Local Development
Docker Compose will be used to run the backend dependencies and local development environment.

---

## 14. Development Roadmap

| Phase | Work |
|---|---|
| 1 | Project setup and documentation |
| 2 | Spring Boot setup and MySQL configuration |
| 3 | Database design and entity relationships |
| 4 | JWT authentication and authorization |
| 5 | Pharmacy management |
| 6 | Medicine catalogue |
| 7 | Pharmacy inventory |
| 8 | Multi-medicine search APIs |
| 9 | Pharmacy matching algorithm |
| 10 | Order management |
| 11 | Simulated delivery personnel |
| 12 | Delivery assignment algorithm |
| 13 | OSRM-based route optimization |
| 14 | Dynamic delivery pricing |
| 15 | Redis caching |
| 16 | React frontend |
| 17 | Docker and Docker Compose |
| 18 | Testing and optimization |
| 19 | Cloud deployment |

---

## 15. Project Scope

This is an educational and portfolio project.

The initial version will use sample pharmacy data, simulated delivery personnel, and test orders. It will not connect to real pharmacy inventory systems or process real medicine deliveries.

The goal is to demonstrate backend engineering, database design, algorithm development, API security, caching, frontend integration, testing, and deployment.

---

## 16. Future Improvements

- More advanced pharmacy selection algorithms.
- Improved multi-stop route optimization.
- Better inventory availability predictions.
- Search performance optimization.
- Advanced analytics for pharmacy administrators.
- More detailed delivery simulation.

---

## 17. Learning Goals

Through MediFind, the project aims to demonstrate practical experience with:

- Java and Spring Boot backend development.
- REST API design.
- Spring Security and JWT.
- MySQL database design and JPA relationships.
- Redis caching.
- Algorithm design and optimization.
- React frontend development.
- Docker-based development.
- Automated testing.
- Cloud deployment.