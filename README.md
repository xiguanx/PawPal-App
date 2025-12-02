# PawPal Pet Sitter Booking App
An Android application that connects pet owners with pet sitters, built with Kotlin and Jetpack Compose.

## About The Project
PawPal is a mobile application designed to solve the challenge of finding reliable pet sitting services. Pet owners can search, book, and manage appointments through a user-friendly interface.

## Key Features
Secure Authentication: Email and password authentication via Firebase
Multi-Role System: Users can be pet owners, sitters, or both
Pet Management: Add and manage multiple pets
Location-Based Search: Find nearby pet sitters using geolocation
Booking: Date and time selection with validation and cost calculation
Appointment Tracking: View and filter bookings by status
Sitter Profiles: Ratings, pricing, and service type information

## Architecture
This project implements Clean Architecture with MVVM pattern
- UI Layer (Screens, Components, ViewModels)
- Domain Layer (Use Cases, Repository Interfaces)
- Data Layer Firebase (Repository Implementations, Data Models, Remote Data Sources)

## Tech Stack
Language: Kotlin 1.9.0
UI Framework: Jetpack Compose (Material 3)
Minimum SDK: API 24 (Android 7.0)
Target SDK: API 34 (Android 14)
Firebase Authentication
Cloud Firestore
Firebase Storage
Koin
Material Icons

## Getting Started
Android Studio Hedgehog (2023.1.1) or newer
JDK 17 or higher
Android SDK with API 34
Firebase

### Firebase Setup
Create a Firebase project at Firebase Console
Add an Android app to your project:

Package name: edu.northeastern.pawpal
Download google-services.json

Place google-services.json in app/ directory
Enable Firebase services:
Authentication → Email/Password
Cloud Firestore → Create database
Storage → Create default bucket

Create Firestore composite indexes:

   Collection: appointments
   Fields: ownerId (Ascending), startTime (Descending), __name__ (Desending)
   
   Collection: appointments
   Fields: sitterId (Ascending), startTime (Descending), __name__ (Desending)
   
   Collection: appointments
   Fields: sitterId (Ascending), status (Ascending), createdAt (Descending), __name__ (Desending)

   Collection: appointments
   Fields: sitterId (Ascending), createdAt (Descending), __name__ (Desending)

Clone the repository:
`git clone https://github.com/NEU-Roux/final-rep-xiguanx.git`
`cd final-rep-xiguanx`

Open project in Android Studio
Sync Gradle files
Run the app

Creating Test Data
For testing, you'll need to create test users in Firebase:

Test Owner Account:
Email: owner@test.com
Password: 123456
After registration, add pets in the app

Test Sitter Account:
Email: sitter@test.com
Password: 123456
Set up sitter profile with services and pricing

### Usage Guide
For Pet Owners

Register/Login: Create an account or sign in
Add Pets: Navigate to "My Pets" and add your pets
Search Sitters: Use the search feature to find nearby sitters
Book: Select a sitter, choose date/time, and confirm booking
Manage Bookings: View and track your appointments

For Pet Sitters

Register/Login: Create an account with sitter role
Set Up Profile: Add services, pricing, and availability
View Requests: See incoming booking requests
Manage Bookings: Accept, decline, or complete appointments
Track Earnings: Monitor completed services

## Key Screens
Authentication (Login/Register)
Search Sitters
Sitter Profile Details
Booking Creation
My Bookings (Owner view)
Booking Requests (Sitter view)
Pet Management

## Testing Approach
All features have been tested manually:
User registration and authentication
Pet CRUD operations
Sitter search with various filters
Booking creation with date/time validation
Appointment status updates
Role-based feature access

## Debugging Strategy
Implemented comprehensive logging throughout:
kotlinLog.d("ViewModel", "Operation started")
Log.e("Repository", "Error: ${error.message}")
Logging helped identify and fix:
Firebase query issues
Date/time validation problems
UI layout constraints
State management bugs

## Known Issues & Limitations
Payment processing not implemented
External API integration pending (Google Calendar & Google Maps)
No reported bugs in current version

## Future Extensions
Google Calendar and Google Maps integration
Payment integration
Real-time notifications
Review and rating system

## Key Takeaways
Throughout this project, I learnt MVVM patterns, Jetpack Compose's declarative UI, Firebase with authentication and firestore, and Kotlin features like Coroutines and Flow. The debugging process strengthened my problem-solving approach. 