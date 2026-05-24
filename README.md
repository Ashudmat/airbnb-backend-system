# Airbnb Backend System

## Scalable Hotel Booking Backend using Spring Boot, PostgreSQL, JWT & Stripe

A production-grade backend system inspired by Airbnb, designed to simulate real-world hotel booking workflows with:

- Secure Authentication & Authorization
- Hotel & Room Management
- Dynamic Pricing Engine
- Inventory Management
- Booking Lifecycle Management
- Payment Processing
- Stripe Checkout Integration

This project demonstrates **enterprise backend architecture**, **business workflow orchestration**, and **strategy-driven pricing optimization**.

---

# System Architecture

```mermaid
flowchart TB

    Client([Client Applications])

    Controllers[[REST Controllers]]

    subgraph Business Layer
        Auth[Authentication Service]
        User[User Service]
        Hotel[Hotel Service]
        Room[Room Service]
        Inventory[Inventory Service]
        Booking[Booking Service]
        Checkout[Checkout Service]
        Pricing[Dynamic Pricing Engine]
    end

    subgraph Persistence Layer
        PostgreSQL[(PostgreSQL)]
    end

    Stripe{{Stripe Payment Gateway}}

    Client --> Controllers

    Controllers --> Auth
    Controllers --> User
    Controllers --> Hotel
    Controllers --> Room
    Controllers --> Inventory
    Controllers --> Booking
    Controllers --> Checkout

    Booking --> Pricing
    Inventory --> Pricing

    Checkout --> Stripe

    Auth --> PostgreSQL
    User --> PostgreSQL
    Hotel --> PostgreSQL
    Room --> PostgreSQL
    Inventory --> PostgreSQL
    Booking --> PostgreSQL
```

---

# Core Modules

## Authentication Module

Handles secure user access.

### Features

- User Signup
- User Login
- JWT Token Generation
- Role-Based Access Control
- Password Encryption

---

## User Module

Manages:

- User Profiles
- Profile Updates
- Access Control

---

## Hotel Management Module

Handles hotel administration.

### Features

- Hotel Creation
- Hotel Updates
- Hotel Information Management
- Hotel Ownership Controls

---

## Room Management Module

Responsible for room lifecycle.

### Features

- Room Creation
- Room Updates
- Capacity Management
- Pricing Assignment

---

## Inventory Management Module

Tracks room availability.

### Features

- Daily Inventory Updates
- Availability Tracking
- Reservation Blocking
- Availability Validation

---

## Booking Module

Implements reservation lifecycle.

### Features

- Booking Creation
- Reservation Validation
- Guest Mapping
- Booking Status Management

---

## Checkout Module

Handles payment workflow.

Integrated with:

**Stripe**

### Features

- Payment Session Creation
- Checkout Validation
- Webhook Processing
- Payment Confirmation

---

## Dynamic Pricing Engine

Implements **Strategy Design Pattern** for pricing optimization.

Pricing strategies include:

- Base Pricing Strategy
- Occupancy Pricing Strategy
- Surge Pricing Strategy
- Holiday Pricing Strategy
- Urgency Pricing Strategy

Final room pricing is dynamically calculated based on:

- Occupancy
- Demand
- Booking Urgency
- Seasonal Conditions

---

# Technology Stack

## Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA

## Database
- PostgreSQL

## Security
- JWT Authentication
- BCrypt Password Encryption

## Payment Integration
- Stripe API

---

# Design Patterns Implemented

## Strategy Pattern
Used for:

**Dynamic Pricing Calculation**

---

## Layered Architecture
Application is organized into:

- Controller Layer
- Service Layer
- Repository Layer
- Persistence Layer

---

# Booking Flow

```text
User Search
   ↓
Room Availability Validation
   ↓
Dynamic Price Calculation
   ↓
Booking Creation
   ↓
Stripe Checkout
   ↓
Payment Confirmation
   ↓
Booking Confirmation
```

---

# Security Architecture

Authentication flow:

```text
Login Request
   ↓
Credential Validation
   ↓
JWT Generation
   ↓
Protected API Access
```

---

# Key Engineering Concepts

- Enterprise Backend Design
- Strategy Pattern
- Payment Gateway Integration
- Booking Workflow Orchestration
- Inventory Synchronization
- Global Exception Handling
- Secure Authentication

---

# Local Setup

Configure:

`application-local.properties`

Add:

- PostgreSQL Credentials
- JWT Secret
- Stripe Secret Key
- Stripe Webhook Secret

Run:

```bash
mvn spring-boot:run
```

---

# Future Enhancements

- Redis Caching
- Notification Service
- Booking Cancellation Workflow
- Docker Deployment
- Microservices Migration

---

# Author

**Ashutosh Sharma**

Java Backend Engineer  
Spring Boot • Distributed Systems • System Design