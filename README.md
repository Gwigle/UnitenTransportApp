# UnitenTransportApp

## Project Information
| Field              | Details |
|--------------------|---------|
| **Project Title**  | Uniten Transport App |
| **Course**         | Java Programming (CSEB5113) |
| **Programme**      | Bachelor of Software Engineering (Hons.) |
| **Semester**       | 2 (2025/2026) |
| **Campus**         | Putrajaya |
| **Lecturer**       | TS. Dr. Lim Kok Cheng |
| **Section**        | 01AT |

---

## Team Members
| No. | Full Name                                | Student ID   |
|-----|------------------------------------------|--------------|
| 1   | Arifah Nur Iman Binti Mohd Fadzilah      | BSW01085214  |
| 2   | Reyhana Marsya Binti Ahmad Saifullizan   | BSW01085069  |
| 3   | Deshini A/P Selvakumar                   | SW01083593   |

---

## Problem Statement
Students at Universiti Tenaga Nasional (UNITEN) face challenges with inter-campus and off-campus transportation:
- Commercial e-hailing services are too expensive for short trips.
- Current reliance on Telegram groups lacks identity verification and structured booking.
- Ride offers are scattered across chats, making comparison difficult.
- No organized system to manage requests, bookings, or completed trips.

---

## Objectives
- Develop a functional Android app using **Java** and **Firebase**.
- Implement secure **Authentication System** for student access.
- Enable real-time **Ride Requests & Bidding (CRUD operations)**.
- Provide a user-friendly interface for both **Passenger** and **Driver** roles.

---

## Tech Stack
| Component              | Tools / Technologies Used | Purpose |
|------------------------|---------------------------|---------|
| **Front End / UI**     | Android Studio, XML, Material Design | Mobile interface |
| **Programming**        | Java | Core logic & functionality |
| **Backend / Logic**    | Java Activities, Adapters, Helpers | Processing & navigation |
| **Local Database**     | SharedPreferences | Session tracking & last login |
| **Cloud Database**     | Firebase Firestore | Real-time ride & bid management |
| **Authentication**     | Firebase Authentication | Secure login & registration |
| **API Testing**        | Postman | Connectivity & security testing |
| **UI Prototype**       | Canva | Mockups & design planning |
| **Version Control**    | GitHub | Collaboration & source management |
| **Documentation**      | Microsoft Word | Final project report |
| **Presentation**       | YouTube | Demo video |

---

## Project Structure
```text
app/src/main/java/com/example/unitentransportapp/
├── MainActivity.java        # Entry point of the application
├── LoginActivity.java       # User authentication (Login)
├── RegisterActivity.java    # User registration
├── DriverActivity.java      # Dashboard for drivers to post rides
├── PassengerActivity.java   # Dashboard for passengers to find rides
├── ListingsActivity.java    # Displays available rides
├── RideDetailActivity.java  # Detailed view of a specific ride
├── ProfileActivity.java     # User profile management
├── NavigationHelper.java    # Utility class for app navigation
├── Ride.java                # Data model for Ride objects
└── RideAdapter.java         # RecyclerView adapter for listings
