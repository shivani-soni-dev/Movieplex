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



## 🚀 Getting Started

### Prerequisites

Make sure you have the following installed:

- Java 17
- Node.js and npm
- PostgreSQL
- Redis
- Git

### 1. Backend Setup

**Clone the Repository**

```bash
git clone https://github.com/shivani-soni-dev/Movieplex.git
cd Movieplex/backend
```

**Configure Application Properties**

Configure your database, Redis and AWS S3 settings in your local application configuration.

Example `application-local-payment.yml`:

```yaml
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

Set the required environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

Configure AWS credentials securely using your AWS credentials profile or environment variables.

**Run the Backend**

```bash
./gradlew bootRun
```

The backend will start at `http://localhost:8080`.

### 2. Frontend Setup

Open a new terminal.

**Navigate to the Frontend Directory**

If you have already cloned the repository, run:

```bash
cd Movieplex/frontend
```

Otherwise, clone the repository first:

```bash
git clone https://github.com/shivani-soni-dev/Movieplex.git
cd Movieplex/frontend
```

**Install Dependencies**

```bash
npm install
```

**Configure Environment Variables**

Create a `.env` file in the frontend root directory:

```env
VITE_API_BASE_URL=http://localhost:8080
```

**Run the Frontend**

```bash
npm run dev
```

The frontend will be available at the local URL displayed by Vite, usually `http://localhost:5173`.

---

**Important:** Never commit database passwords, JWT secrets, AWS access keys or other credentials to GitHub. Add your local environment files to `.gitignore`.

## 📸 Screenshots

Add application screenshots here to demonstrate:

- Home page
<img width="1918" height="958" alt="image" src="https://github.com/user-attachments/assets/2f41f02e-025a-4037-b9ac-cbd04ebf75f0" />

- Movie details

  <img width="1919" height="971" alt="image" src="https://github.com/user-attachments/assets/df92046d-f165-437e-8f4e-34d75cf50436" />

- Cinema and showtime selection

<img width="1363" height="905" alt="image" src="https://github.com/user-attachments/assets/1f5dad5d-6390-43b4-9fad-228af8dd28d8" />


- Seat selection
  <img width="853" height="867" alt="image" src="https://github.com/user-attachments/assets/70fd234b-acad-4703-b42d-00b0298781c9" />

- Booking details

- <img width="600" height="657" alt="image" src="https://github.com/user-attachments/assets/d173fb58-0b52-4829-a82e-6d3570cc8f6b" />

- <img width="637" height="647" alt="image" src="https://github.com/user-attachments/assets/4de7ff2b-c46c-425c-a766-ee7fe35ccffb" />

- <img width="679" height="677" alt="image" src="https://github.com/user-attachments/assets/556a38b1-dde6-4317-a08e-7eadcda84ae1" />

- <img width="1698" height="838" alt="image" src="https://github.com/user-attachments/assets/63518275-7423-48be-8ff9-6ed0a571eeec" />

- PDF ticket

  <img width="1099" height="819" alt="image" src="https://github.com/user-attachments/assets/e52d0df8-5c8b-46fd-ae34-a732546fde2b" />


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

