# Ocean View Resort Reservation System

## Project Overview
The Ocean View Resort Reservation System is a distributed hotel reservation management system developed using Java. The system allows hotel staff to manage reservations efficiently through a graphical user interface while communicating with a backend API server.

The application replaces manual booking processes and helps prevent reservation conflicts, calculation errors, and delays in retrieving guest information.

## System Architecture
The system follows a distributed architecture:

Swing Client Application → REST API Server → SQLite Database

- Client: Java Swing user interface
- Server: Java HTTP Server with REST API endpoints
- Database: SQLite database for reservation storage

## Main Features
- User Login Authentication
- Add New Reservation
- View Reservation Details
- Update Reservation
- Cancel Reservation
- Display All Reservations
- Generate Bill for Reservations
- Input Validation and Error Handling

## Technologies Used
- Java (JDK 22)
- Java Swing
- Java HTTP Server
- SQLite Database
- IntelliJ IDEA
- JUnit Testing Framework
- Git and GitHub for Version Control

## API Endpoints
POST /api/auth/login  
POST /api/reservations  
GET /api/reservations/{id}  
GET /api/reservations/all  
PUT /api/reservations/{id}  
DELETE /api/reservations/{id}  
GET /api/bills/{id}

## How to Run the System

1. Run the API Server:
   server.HotelApiServer

2. Verify server is running:
   http://localhost:8080/api/health

3. Run the Swing Client:
   ui.LoginUI

4. Login Credentials:
   Username: admin  
   Password: admin123

## Testing
Automated unit tests were implemented using JUnit to verify validation logic, billing calculations, and reservation functionality.

API endpoints were also tested using HTTP requests to ensure correct responses.

## Project Report
Add your report link here:

[Insert Google Drive / OneDrive report link here]

## Version Control
This project uses Git and GitHub for version control. Multiple commits were created during development to track feature additions, bug fixes, and system improvements.
