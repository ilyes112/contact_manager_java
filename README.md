# Contact Manager

A desktop contact management application built with **Java Swing** and **PostgreSQL**. It provides a clean interface for managing contacts while following the **MVC architecture** and **DAO design pattern** to separate application logic, data access, and presentation.

## Screenshots
<img width="1327" height="860" alt="image" src="https://github.com/user-attachments/assets/1c144a6b-c385-4a3e-87a0-4e94339eddda" />
<img width="1327" height="860" alt="image" src="https://github.com/user-attachments/assets/f517d3e8-2a4f-461b-908b-d983304520ea" />
<img width="1327" height="860" alt="image" src="https://github.com/user-attachments/assets/67d0e5bd-ec2b-4401-bd08-00dd2c3219d3" />
<img width="1327" height="860" alt="image" src="https://github.com/user-attachments/assets/465b2852-51de-4b4b-bee7-3c90990306c6" />

## Features

- **Contact Management:** Create, view, update, and delete contacts (CRUD).
- **PostgreSQL Integration:** Persistent data storage using JDBC.
- **DAO Pattern:** Separates database operations from application logic.
- **MVC Architecture:** Separates the Model, View, and Controller layers.
- **SQL Injection Protection:** Uses JDBC PreparedStatements for database operations.
- **Timestamp Tracking:** Stores contact creation and modification timestamps.
- **Contact Information:** Manage first names, last names, phone numbers, emails, and descriptions.

## Application Preview

### Contacts List
![Contacts List](screenshots/contacts-list.png)

### Add Contact
![Add Contact](screenshots/add-contact.png)

### Edit Contact
![Edit Contact](screenshots/edit-contact.png)

## Tech Stack

| Technology | Purpose |
|---|---|
| Java | Application development |
| Java Swing | Desktop GUI |
| PostgreSQL | Relational database |
| JDBC | Database connectivity |
| Maven | Dependency management |

## Architecture

The application follows a simple MVC structure combined with the DAO pattern.

```text
com.example.contactmanager
│
├── controller/
│   └── ContactController.java
│
├── database/
│   └── DBConnection.java
│
├── model/
│   ├── Contact.java
│   └── ContactDAO.java
│
├── view/
│   └── MainFrame.java
│
└── Main.java
```

- **Model:** Represents contact entities and handles database operations through the DAO.
- **View:** Provides the graphical user interface using Java Swing.
- **Controller:** Handles application logic and coordinates communication between the View and Model.
- **Database:** Manages the PostgreSQL connection through JDBC.

## Database Schema

The application uses PostgreSQL with the following table:

```sql
CREATE TABLE contact (
    id SERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(255),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Getting Started

### Prerequisites

- Java JDK
- Apache Maven
- PostgreSQL

### 1. Clone the repository

```bash
git clone git@github.com:ilyes112/contact_manager_java.git
cd contact_manager_java
```

### 2. Create the database

Create a PostgreSQL database, then execute the SQL schema above to create the `contacts` table.

### 3. Configure the database connection

Configure `DBConnection.java` with your PostgreSQL database credentials:

- Database URL
- Username
- Password

**Note:** Keep your database credentials private. Do not commit your actual connection configuration to GitHub.

### 4. Build and run

Build the project using Maven:

```bash
mvn clean package
```

Run the application using your IDE or the appropriate Maven execution configuration.

## Future Improvements

- Search and filter contacts.
- Input validation.
- Contact profile pictures.
- Export contacts to CSV.

## Author

**Ilyes**

GitHub: [@ilyes112](https://github.com/ilyes112)
