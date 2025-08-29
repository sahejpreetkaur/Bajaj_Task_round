BFH Qualifier - Java (Spring Boot)

This is a Spring Boot application built with Java 17, designed as part of the BFH Qualifier.
It integrates with an H2 in-memory database using JPA/Hibernate to persist logs of submissions, including details like registration number, question, final query, and webhook status.

🚀 Features

Spring Boot (v3.3.3) application with embedded Netty server (runs on port 8081)

Uses H2 in-memory database (jdbc:h2:mem:testdb) for quick setup (no external DB required)

JPA entity submission_log with auto table creation and persistence

Webhook integration to log and process submissions with status tracking

Clean shutdown with HikariCP connection pooling

⚙ Tech Stack

Java 17

Spring Boot 3.3.3

Spring Data JPA (Hibernate 6.5.2.Final)

H2 Database (in-memory)

Netty Embedded Server

▶ Running the Application

Clone this repository

git clone https://github.com/your-username/bfh-qualifier-java.git
cd bfh-qualifier-java


Build the project

mvn clean package


Run the JAR

java -jar target/bfh-qualifier-java-0.0.1-SNAPSHOT.jar


The server will start on:

http://localhost:8081

🗄 Database (H2 Console)

H2 Console: http://localhost:8081/h2-console

JDBC URL: jdbc:h2:mem:testdb

User: sa

Password: (empty)

📌 Example Log Entry

Each submission gets stored in the submission_log table with fields:

id (auto-generated)

reg_no

question

final_query

submission_status

webhook_url

created_at
