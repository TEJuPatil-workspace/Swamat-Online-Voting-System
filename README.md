# SWAMAT – Online Voting System

## Project Overview

SWAMAT is a web-based Online Voting System developed to provide a convenient, organized, and secure digital voting platform. It is designed with three separate modules: Admin, Candidate, and Voter.

The system helps administrators manage elections, parties, and candidate applications while allowing registered voters to participate in online elections.

## Technologies Used

- **Backend:** Java, Spring Boot
- **Frontend:** HTML, CSS, JavaScript, Thymeleaf, Bootstrap
- **Database:** MySQL
- **ORM:** Hibernate
- **Build Tool:** Maven
- **Development Environment:** Visual Studio Code

## Main Modules

### 1. Admin Module
- Admin dashboard
- Election management
- Party management
- Candidate application management
- Voter management
- Election results management

### 2. Candidate Module
- Candidate registration
- Candidate profile management
- Election application
- Party selection based on election availability

### 3. Voter Module
- Voter registration and login
- Voter dashboard
- View available elections and candidates
- Online voting
- Voting history
- Voting receipt

## Key Features

- Separate modules for Admin, Candidate, and Voter
- Election and party management
- Candidate application management
- Party symbol management
- Online voting functionality
- Election result management
- User-friendly interface

## Project Structure

```text
Swamat-Online-Voting-System/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application-example.properties
│   └── test/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Installation and Setup

### Prerequisites

- Java JDK 24
- MySQL Server
- Visual Studio Code
- Git

### Steps to Run the Project

1. Clone the repository:

```bash
git clone https://github.com/YOUR-USERNAME/Swamat-Online-Voting-System.git
```

2. Open the project folder in VS Code.

3. Create a MySQL database:

```sql
CREATE DATABASE swamat;
```

4. Configure your database credentials in `src/main/resources/application.properties`.

5. Run the application using Maven Wrapper:

```bash
.\mvnw.cmd spring-boot:run
```

6. Open your browser and visit:

```text
http://localhost:8080
```

## Future Enhancements

- Improved security and authentication
- Enhanced election monitoring
- Advanced reporting and analytics
- Additional security measures for online voting

## Author

**Tejaswini Patil**

MCA Student

---

*SWAMAT – Making the voting process simpler through technology.*
