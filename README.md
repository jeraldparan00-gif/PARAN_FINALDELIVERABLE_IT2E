# Pet Grooming Appointment and Billing System

Java 17 + Maven + SQLite console application.

## Included roles

- **Administrator / Shop Owner:** approve and manage accounts, view user activity logs, and view monthly appointment/revenue reports.
- **Receptionist / Cashier:** register and edit clients and pets, deactivate client records, schedule/search/update/cancel appointments, view client history, record payments, and display receipts.
- **Groomer / Staff:** view appointments assigned to their login username, update grooming status, and add service notes. Groomers can only update their own assigned appointments.

## First login

The database initializer creates the first administrator account automatically:

- Username: `admin`
- Password: `admin123`

Log in as the administrator first. Register receptionist and groomer accounts, then approve them through **View Pending Registrations**. After approval, each user can log in with their assigned role.

For this school project, passwords follow the original project's plain-text storage approach. This is not suitable for a real production business; a deployed system should use salted password hashing and stronger account controls.

## Run in IntelliJ IDEA

1. Extract the ZIP file.
2. Open the `PetGroomingSystem_Completed` folder (the one containing `pom.xml`) in IntelliJ IDEA.
3. Set the project SDK to Java 17 or later.
4. Allow Maven to load the SQLite JDBC dependency.
5. Open `src/main/java/Main.java` and run `Main`.

## Run from terminal

Install Java 17+ and Maven, then run from the folder containing `pom.xml`:

```bash
mvn clean compile
mvn exec:java
```

The SQLite database `petgrooming.db` is created in the application's current working directory on first run.

## Appointment workflow

1. The receptionist registers a client.
2. The receptionist registers the client's pet using the client ID.
3. The receptionist schedules an appointment, selects the pet, enters date/time and service, and assigns a groomer using that groomer's **login username**.
4. The groomer logs in and views their assigned appointments.
5. The groomer updates the status to `IN_PROGRESS` or `COMPLETED` and records notes.
6. The receptionist records payment and displays the receipt.
7. The administrator can view the monthly appointment and revenue report and activity logs.

## Database tables

`users`, `clients`, `pets`, `appointments`, `payments`, and `activity_logs`.

SQLite foreign-key enforcement is enabled on every database connection. Existing database files from earlier versions are retained by SQLite; new tables are added automatically.
