🎓 Student Attendance Management System

A web-based Student Attendance Management System developed using Java and Spring Boot to simplify and automate attendance management in educational institutions.

The application provides separate dashboards for Admin, Staff, and Students, along with attendance monitoring, reporting, and analytical features. It helps institutions manage academic data efficiently while maintaining data security and reliability.

🚀 Features

👨‍💼 Admin Module

- Admin authentication and dashboard
- Department management
- Class management
- Student management
- Staff management
- Announcement management
- Academic year promotion and semester-wise attendance reset

👨‍🏫 Staff Module

- Staff authentication and dashboard
- Daily and period-wise attendance marking
- Attendance submission with locking mechanism
- Class-wise student attendance monitoring
- Overall attendance percentage calculation
- Daily attendance summary
- Excel and PDF report generation for assigned classes

🎓 Student Module

- Secure student login
- Personal attendance dashboard
- Overall attendance percentage
- Month-wise attendance report
- Day-wise attendance details
- Attendance visualization using graphs
- View announcements

🔐 Security & Reliability

- Role-Based Access Control (Admin, Staff, Student)
- Spring Security authentication
- CSRF protection
- Session management
- Forgot password and OTP-based recovery
- Protection against SQL injection through parameterized database operations
- Application logging using SLF4J
- Automatic database backup and recovery

📊 Attendance Analytics

- Overall attendance percentage calculation
- Daily attendance statistics
- Month-wise attendance analysis
- Period-wise attendance monitoring
- Attendance trend visualization
- Attendance records locked after submission to maintain data reliability

🛠️ Technologies Used

Category| Technologies
Programming Language| Java 21
Backend Framework| Spring Boot
Security| Spring Security
ORM| Spring Data JPA, Hibernate
Database| MySQL
Frontend| Thymeleaf, HTML, CSS, Bootstrap
Build Tool| Maven
Logging| SLF4J
Version Control| Git, GitHub
IDE| IntelliJ IDEA / Spring Tool Suite

📂 Project Structure

src/
├── main/
│   ├── java/
│   │   └── [application package]/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── entity/
│   │       ├── exception/
│   │       ├── repository/
│   │       └── service/
│   │
│   └── resources/
│       ├── static/
│       ├── templates/
│       └── application.properties

⚙️ Installation & Setup

Prerequisites

- Java 21
- MySQL
- Maven
- IntelliJ IDEA or Spring Tool Suite

Steps

1. Clone the repository:
   
   git clone https://github.com/Akash03ak/Student-Attendance.git

2. Open the project in IntelliJ IDEA or Spring Tool Suite.

3. Create a MySQL database for the application.

4. Configure the database connection using environment variables required by "application.properties".

5. Make sure the required database credentials and email configuration are available in your environment.

6. Run the Spring Boot application.

7. Open the application in your browser.

🔒 Configuration & Security Notes

- Do not commit database passwords, email credentials, OTP secrets, or other sensitive configuration values.
- Configure environment variables before running the application.
- Keep backup files and application logs out of version control.

👨‍💻 Author

Akash Mathiyarasu

Aspiring Java Backend Developer

- GitHub: "Akash03ak" (https://github.com/Akash03ak)

---

⭐ If you find this project useful, consider giving it a star!
