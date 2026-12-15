# MediFind – Smart Medicine Finder & Delivery Optimization Platform

MediFind is a full-stack application that helps customers find multiple medicines across nearby pharmacies.

Customers can search for several medicines in one request. The system checks pharmacy inventories, compares stock availability and prices, and recommends the best pharmacy or combination of pharmacies.

It also includes simulated delivery assignment, route optimization and dynamic delivery pricing.

> Project status: Under development.

## 1. Main Features

- Search for multiple medicines in one request.
- Compare medicine availability across pharmacies.
- Find the best single pharmacy for a medicine list.
- Find the best combination of pharmacies when one pharmacy cannot fulfil the complete request.
- Consider stock quantities, prices, distance and estimated travel time.
- Manage pharmacy inventory.
- Simulate delivery personnel and delivery assignments.
- Calculate delivery charges.
- Role-based dashboards for customers, pharmacies and administrators.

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

### Frontend
- React.js
- JavaScript
- Tailwind CSS
- React Router
- Axios

### Maps and Algorithms
- Greedy Set Cover Approximation
- Pharmacy Matching Algorithm
- Delivery Assignment Algorithm
- OpenStreetMap
- Leaflet
- OSRM

### Testing and DevOps
- JUnit 5
- Mockito
- Swagger / OpenAPI
- Docker
- Docker Compose
- Git and GitHub

## 3. Application Modules

### Customer Module
- Customer registration and login.
- Search multiple medicines.
- Enter medicine quantities.
- Compare pharmacy availability and prices.
- View distance and estimated travel time.
- Place orders.
- View order history.

### Pharmacy Module
- Pharmacy registration.
- Manage pharmacy profile.
- Add and update medicines.
- Manage inventory and stock.
- Set medicine prices.
- View incoming orders.

### Admin Module
- Manage users and pharmacies.
- Verify pharmacy registrations.
- Monitor inventory and orders.
- Manage simulated delivery personnel.
- Generate delivery assignments.
- Configure delivery pricing.
- Monitor delivery status.

## 4. Smart Medicine Search

The main feature is the multi-medicine search system.

Example customer request:

| Medicine | Required Quantity |
|---|---:|
| Medicine A | 2 |
| Medicine B | 1 |
| Medicine C | 3 |
| Medicine D | 1 |

The application checks multiple pharmacy inventories.

### Best Single Pharmacy

The system identifies the pharmacy that can fulfil the largest portion of the requested medicines.

Factors:
- Required quantities.
- Available stock.
- Distance.
- Estimated travel time.
- Medicine prices.

### Best Pharmacy Combination

If one pharmacy cannot fulfil the complete request, the system finds a suitable combination of pharmacies.

The initial implementation will use a Greedy Set Cover-based approximation. It will consider actual stock quantities rather than just medicine presence.

## 5. Delivery Simulation

The application will use dummy delivery personnel instead of real delivery workers.

There will be no live GPS tracking or real-time delivery tracking.

Each simulated delivery person will have:
- Name.
- Predefined location.
- Availability status.
- Maximum delivery capacity.

### Delivery Status

- AVAILABLE
- ASSIGNED
- GOING_TO_PHARMACY
- PICKED_UP
- GOING_TO_CUSTOMER
- DELIVERED
- OFFLINE

Administrators can simulate status changes through the dashboard.

### Delivery Assignment

The backend will consider:
- Delivery person availability.
- Delivery person location.
- Pharmacy pickup locations.
- Customer location.
- Estimated travel time.
- Delivery capacity.

Multiple delivery personnel can be assigned when the selected pharmacies are far apart or one person cannot handle the complete delivery efficiently.

## 6. Route Optimization

The application will use road-network information rather than relying only on straight-line distance.

Planned tools:

- OpenStreetMap for map data.
- Leaflet for map display.
- OSRM for road distance, travel time and routes.

The Java backend will make delivery assignment decisions. OSRM will provide routing information.

The initial implementation will use a simple route optimization algorithm.

## 7. Dynamic Delivery Pricing

Delivery charges will be calculated using configurable rules.

Possible factors:
- Base delivery charge.
- Total road distance.
- Estimated travel time.
- Number of pharmacy pickups.
- Number of delivery personnel.
- Optional peak-time surcharge.

Customer delivery charges and estimated operational costs will be tracked separately.

## 8. Database Design

MySQL will be the primary database.

Planned tables:

| Table | Responsibility |
|---|---|
| users | Customer and admin accounts |
| pharmacies | Pharmacy details |
| medicines | Medicine catalogue |
| pharmacy_inventory | Pharmacy stock and prices |
| search_requests | Customer search requests |
| search_request_items | Requested medicines and quantities |
| search_results | Pharmacy matching results |
| orders | Customer orders |
| order_items | Medicines in orders |
| delivery_persons | Simulated delivery personnel |
| deliveries | Delivery assignments |
| delivery_stops | Pharmacy and customer stops |
| delivery_status_history | Delivery status history |
| pricing_rules | Delivery pricing configuration |

The final database schema will be refined during implementation.

## 9. Redis Caching

Redis will improve performance for frequently accessed data.

Planned caching:
- Common medicine searches.
- Medicine catalogue.
- Frequently accessed pharmacy information.

MySQL remains the primary source of truth. Inventory updates must invalidate or refresh related cached data.

## 10. Security

- JWT-based authentication.
- Access and refresh tokens.
- BCrypt password hashing.
- Role-based authorization.
- Input validation.
- Centralized exception handling.
- Secure API configuration.

Prescription-only medicines will require appropriate prescription verification before an order can be accepted.

## 11. Architecture

MediFind will follow a **Modular Monolith Architecture**.

The backend will be one Spring Boot application divided into independent business modules.

The frontend will be a separate React application.

Planned backend package structure:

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

## 12. Repository Structure

```text
medifind/
│
├── backend/
├── frontend/
├── docker-compose.yml
├── .gitignore
└── README.md
```

Both applications will be maintained in one GitHub repository.

## 13. Deployment Plan

### Frontend
- Hosting: Netlify.
- Build command: `npm run build`.
- Publish directory: `dist`.

### Backend
- Hosting: Render or another suitable provider.
- Build using Maven.
- Run the generated Spring Boot JAR.

### Database and Cache
- Cloud-hosted MySQL.
- Cloud-hosted Redis.
- Credentials stored in environment variables.

### Local Development
Docker Compose will be used to manage the local development environment.

## 14. Development Roadmap

1. Project documentation and GitHub setup.
2. Spring Boot project setup.
3. MySQL configuration.
4. Database design and entities.
5. Authentication and authorization.
6. User and pharmacy management.
7. Medicine catalogue.
8. Pharmacy inventory.
9. Multi-medicine search APIs.
10. Pharmacy matching algorithm.
11. Order management.
12. Simulated delivery personnel.
13. Delivery assignment algorithm.
14. Route optimization and pricing.
15. Redis caching.
16. React frontend.
17. Docker configuration.
18. Testing and deployment.

## 15. Project Scope

MediFind is an educational and portfolio project.

The initial version will use sample pharmacy data, simulated delivery personnel and test orders.

It will not connect to real pharmacy inventory systems or process real medicine deliveries.

The goal is to demonstrate practical backend development, database design, algorithm implementation, security, caching, testing and deployment.

## 16. Future Improvements

- Advanced pharmacy matching algorithms.
- Improved multi-stop route optimization.
- Inventory availability predictions.
- Performance improvements.
- Pharmacy analytics.
- Advanced delivery simulation.