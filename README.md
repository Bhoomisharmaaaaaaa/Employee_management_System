# Employee Management System

## Description
Employee Management System is a desktop-based application with role-based access control, developed using Java Swing and MySQL.

## Features
- Role-based login (Admin, HR, Employee)
- Add, update, and delete employee records
- Leave and resignation request management
- Login tracking system

## Technologies Used
- Java Swing
- MySQL
- JDBC

## How to Run

1. Compile the project:
javac -cp "lib/*" -d bin src/employee/management/system/*.java

2. Run the project (Windows):
java -cp "bin;lib/*;." employee.management.system.Splash

For Linux/Mac:
java -cp "bin:lib/*:." employee.management.system.Splash

## Folder Structure
- src → Java source code
- lib → Required libraries (JAR files)
- icons → Images used in UI

## Demo Login Credentials

### Admin
Username: Bhoomi0  
Password: 123456789  

### HR
Username: hr001  
Password: hr123  

### Employee
Employee ID: 342445  
Password: 342445  

## Note
- Default password for employees is their Employee ID.
- You can add new employees using the Admin login.

## Documentation

- Software Requirement Specification (SRS) is included in the repository.
