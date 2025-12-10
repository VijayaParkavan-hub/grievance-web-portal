# Modern Grievance Portal

A comprehensive Java-based grievance management system with support for students, resolvers, and administrators.

## Features

- **Student Portal**: Submit and track complaints with priority levels
- **Resolver Portal**: View and resolve complaints with chat support
- **Admin Dashboard**: Monitor system statistics and complaint status
- **Real-time Updates**: Chat functionality for communication between students and resolvers
- **Data Persistence**: CSV-based storage for complaint data
- **Modern UI**: Built with Java AWT for a user-friendly interface

## Getting Started

### Prerequisites
- Java 8 or higher
- Compiled `.class` files or compile from source

### Running the Application
```bash
java ModernGrievancePortal
```

## File Structure
- `ModernGrievancePortal.java` - Main application class
- `complaints_data.csv` - Data storage for complaints

## User Roles

### Student
- Submit new complaints
- Track complaint status
- Chat with resolvers
- Close resolved issues

### Resolver
- View pending complaints
- Send replies to students
- Chat with students
- Update complaint status

### Admin
- View system statistics
- Monitor total, resolved, and pending complaints
- Oversee system performance

## Default Credentials

### Students
- User ID: 1001, Password: pass1
- User ID: 1002, Password: pass2

### Resolvers
- User ID: res1, Password: 123

### Admins
- User ID: admin, Password: admin123

## License
This project is open source and available for educational purposes.
