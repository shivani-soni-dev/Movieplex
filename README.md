# 🎬 Moviplex – Full-Stack Movie Ticket Booking Platform

Moviplex is a full-stack movie ticket booking application built with **Java, Spring Boot, React, and PostgreSQL**. It allows users to explore movies, view cinemas and showtimes, select seats, book tickets, complete the payment workflow, and download booking tickets as PDFs.

## ✨ Features

### 🔐 Authentication & Security
- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based authorization.

### 🎥 Movie Management
- Movie listing and movie details.
- Movie management through REST APIs.
- Movie poster storage using AWS S3.
- Redis caching for faster movie fetching.

### 🏢 Cinema & Show Management
- Cinema management.
- Screen management.
- Configurable seat layouts.
- ShowTime management.
- Movie show availability.

### 💺 Seat Booking
- Interactive seat selection.
- Real-time seat availability through backend APIs.
- Booking creation with a temporary seat hold.
- Database locking to prevent conflicting seat bookings.
- Automatic booking expiry and seat release.

### 💳 Payment & Tickets
- Payment initiation and confirmation workflow.
- Booking status management.
- Booking history and booking details.
- Booking cancellation.
- Downloadable PDF tickets.

### ⚡ Performance Testing
- Redis caching to improve movie-fetching performance.
- Apache JMeter for concurrency testing.

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| Frontend | React, JavaScript, Vite |
| Styling | Tailwind CSS |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Authentication | Spring Security, JWT |
| Password Security | BCrypt |
| Caching | Redis |
| Cloud Storage | AWS S3 |
| Build Tool | Gradle |
| Performance Testing | Apache JMeter |
| API Testing | Postman |
| Version Control | Git, GitHub |

## 🏗️ Application Architecture

```text
                 ┌─────────────────────┐
                 │     React Frontend  │
                 │   Vite + Tailwind   │
                 └──────────┬──────────┘
                            │ REST APIs
                 ┌──────────▼──────────┐
                 │   Spring Boot API   │
                 │                     │
                 │  Authentication     │
                 │  Movie Management   │
                 │  Cinema & Shows     │
                 │  Seat Booking       │
                 │  Payment Workflow   │
                 │  PDF Ticket         │
                 └─────┬─────────┬─────┘
                       │         │
              ┌────────▼───┐ ┌───▼────────┐
              │ PostgreSQL │ │   Redis    │
              │            │ │   Cache    │
              └────────────┘ └────────────┘

                       │
                 ┌─────▼─────┐
                 │  AWS S3   │
                 │  Posters  │
                 └───────────┘
```

## 🔄 Booking Workflow

1. User explores available movies.
2. User selects a movie, cinema and showtime.
3. Available seats are displayed.
4. User selects seats and creates a booking.
5. Selected seats are temporarily held for 10 minutes.
6. User completes the payment workflow.
7. Booking status is updated after payment confirmation.
8. User can view booking details and download the PDF ticket.

If a pending booking expires, the scheduled process releases its reserved seats.

## 🧪 Performance Testing

Apache JMeter is used to perform concurrency testing on the application.

Redis caching is implemented for movie fetching to reduce repeated database queries and improve response performance.

## 🚀 Getting Started

### Prerequisites

- Java 17
- Node.js and npm
- PostgreSQL
- Redis
- Gradle
- Git

### 1. Clone the repositories

**Backend**

```bash
git clone https://github.com/shivani-soni-dev/Movieplex.git
cd Movieplex/backend
```

**Frontend**

```bash
git clone https://github.com/shivani-soni-dev/Movieplex.git
cd Movieplex/frontend
```

### 2. Configure the Backend

Configure your database, Redis and AWS S3 credentials through environment variables or your local configuration.

Example configuration:

```properties
server:
  port: 8080

spring:
  profiles:
    active: local-payment

  application:
    name: movieplex

  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

  data:
    redis:
      host: localhost
      port: 6379

  cache:
    type: redis
    redis:
      time-to-live: 10m
      cache-null-values: false

jwt:
  secret: ${JWT_SECRET}
  expiration: 86400000

aws:
  s3:
    bucket: movieplex-movie-posters-594079133992-ap-south-1-an
    region: ap-south-1

movieplex:
  showtime:
    schedule-days: 15
    opening-time: "10:00"
    closing-time: "23:30"
    cleaning-gap-minutes: 30


```

Do not commit real credentials or secrets to GitHub.

Run the backend:

```bash
./gradlew bootRun
```

### 3. Configure the Frontend

Install dependencies:

```bash
npm install
```

Configure the backend API base URL in your frontend environment configuration.

Example:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Start the frontend:

```bash
npm run dev
```

## 📸 Screenshots

Add application screenshots here to demonstrate:

- Home page
- Movie details
- Cinema and showtime selection
- Seat selection
- Booking details
- PDF ticket

## 🔮 Future Enhancements

- Real payment gateway integration.
- WebSocket-based live seat availability.
- Deployment to cloud infrastructure.
- Additional monitoring and observability.
- AI-powered movie recommendations.

## 👩‍💻 Developer

**Shivani Soni**

BCA Final Year Student | Java Backend Developer

Interested in building scalable backend applications and full-stack software solutions.

- GitHub: [[Your GitHub Profile](https://github.com/shivani-soni-dev)]
- LinkedIn: [Your LinkedIn Profile](https://www.linkedin.com/in/shivani-soni-29676b322/)

---

⭐ If you find this project interesting, consider giving it a star!

