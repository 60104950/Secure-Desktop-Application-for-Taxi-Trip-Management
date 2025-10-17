# Public Transportation System

A JavaFX-based desktop application for managing a public transportation system with separate interfaces for administrators and customers.

## Overview

This application provides a comprehensive solution for managing drivers, cars, customer bookings, and reports in a transportation system. It features secure authentication, role-based access control, and database integration for persistent data storage.

## Features

### Authentication & Security
- Secure user registration and login using SHA-256 password hashing with salt
- Role-based access control (Admin/Customer)
- Password encryption handled by `SecurityUtils`
- User validation through `DatabaseUtil`

### Admin Features
- **Driver Management**: Add and view drivers with their assigned cars and revenue
- **Car Management**: Add new cars to the fleet with condition tracking
- **Request Monitoring**: View active booking requests with driver, car, and cost details
- **Report Management**: Review customer-submitted reports (complaints, lost and found)
- Dashboard view in `AdminPage.fxml` controlled by `AdminController`

### Customer Features
- **Car Booking**: Browse and book available cars from the fleet
- **Report Submission**: Submit complaints or lost and found reports
- **View Reports**: Track submitted reports in a table view
- **Real-time Availability**: See only available cars for booking
- Interface defined in `CustomerPage.fxml` controlled by `CustomerController`

## Project Structure

### Core Files
- `App.java` - Application entry point
- `MainController.java` - Handles login, registration, and navigation between pages

### View Files (FXML)
- `LoginPage.fxml` - User login interface
- `RegisterPage.fxml` - New user registration form
- `AdminPage.fxml` - Administrator dashboard
- `CustomerPage.fxml` - Customer booking and reporting interface

### Controller Files
- `AdminController.java` - Admin page logic
- `CustomerController.java` - Customer page logic
- `LoginPage.java` - Login page initialization

### Model Classes
- `Car.java` - Car entity with driver, condition, and revenue
- `Driver.java` - Driver entity with assigned car and revenue tracking
- `Report.java` - Customer report entity
- `Request.java` - Booking request entity

### Utility Classes
- `DatabaseUtil.java` - Database connection and operations
- `SecurityUtils.java` - Password hashing and salt generation

## Database Configuration

The application connects to a MySQL database with the following configuration in `DatabaseUtil.java`:

```java
URL: jdbc:mysql://localhost:3306/assignment3
USER: root
PASSWORD: (empty)
```

### Required Database Tables

**users**
- `username` (VARCHAR, PRIMARY KEY)
- `password` (VARCHAR) - Hashed password
- `salt` (VARCHAR) - Password salt
- `phone_number` (VARCHAR)
- `role` (VARCHAR) - 'admin' or 'customer'

**drivers**
- `driver` (VARCHAR)
- `car` (VARCHAR)
- `revenue` (DOUBLE)
- `status` (VARCHAR) - 'available' or 'unavailable'

**cars**
- `car` (VARCHAR)
- `driver` (VARCHAR)
- `condition` (VARCHAR)

**reports**
- `customer_username` (VARCHAR)
- `report_type_id` (INT)
- `report` (TEXT)

**report_types**
- `id` (INT, PRIMARY KEY)
- `type_name` (VARCHAR) - 'complaint' or 'lost and found'

**requests**
- `driver` (VARCHAR)
- `car` (VARCHAR)
- `customer` (VARCHAR)
- `cost` (DOUBLE)

## Prerequisites

- Java 11 or higher
- JavaFX SDK
- MySQL Server
- MySQL JDBC Driver (Connector/J)

## Setup Instructions

1. **Database Setup**
   - Install MySQL Server
   - Create database named `assignment3`
   - Create required tables (see Database Configuration section)
   - Ensure MySQL service is running on `localhost:3306`

2. **Project Setup**
   - Clone or download the project
   - Add JavaFX libraries to your project classpath
   - Add MySQL JDBC driver to project dependencies

3. **Running the Application**
   - Compile all Java files
   - Run `App.java` as the main class
   - The login page will appear

## Usage

### First Time Setup
1. Launch the application
2. Click "Register" to create a new account
3. Enter username, phone number, and password
4. Login with your credentials

### Customer Workflow
1. Login with customer credentials
2. Select a car from the available dropdown
3. Click "Book Car" to make a reservation
4. Submit reports using the report form
5. View your submitted reports in the table

### Admin Workflow
1. Login with admin credentials
2. View all drivers and their revenue in the drivers table
3. Add new drivers and cars using the respective buttons
4. Monitor active booking requests
5. Review customer reports

## Security Features

- Passwords are never stored in plain text
- SHA-256 hashing with unique salt per user
- Input sanitization to prevent SQL injection
- Prepared statements for all database queries

## Known Limitations

- Fixed booking cost of $10 per trip
- No edit/delete functionality for drivers or cars
- Reports cannot be resolved or closed by admins
- Single database connection without connection pooling

## Future Enhancements

- Add driver schedule management
- Implement trip history tracking
- Add payment processing integration
- Include real-time car location tracking
- Add email notifications for bookings and reports
- Implement report status workflow (open/in-progress/resolved)

## Technical Notes

- Uses JavaFX TableView for data display
- ObservableList for dynamic UI updates
- Alert dialogs for user feedback
- Scene switching for page navigation

## Troubleshooting

**Cannot connect to database**
- Verify MySQL is running on port 3306
- Check database name is `assignment3`
- Confirm username/password in `DatabaseUtil.java`

**JavaFX runtime errors**
- Ensure JavaFX SDK is properly configured
- Add VM arguments: `--module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml`

**Login fails**
- Check if user exists in database
- Verify password was properly hashed during registration
- Ensure `salt` field is not null in users table

## Contributing

When contributing to this project:
1. Follow existing code style and conventions
2. Add comments for complex logic
3. Test all database operations
4. Validate input fields to prevent errors

