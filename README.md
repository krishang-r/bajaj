# Webhook SQL Submission App (Spring Boot)

This is a simple Spring Boot project for the Bajaj hiring test. It does everything automatically on startup—no need to click anything!

## What it does
- Registers for a webhook using your details
- Figures out which SQL question to answer (based on regNo)
- Submits the SQL query to the webhook with JWT auth

## How to build and run
1. Make sure you have Java 17+ and Maven.
2. Clone this repo:
   ```
   git clone https://github.com/your-username/your-repo.git
   cd your-repo
   ```
3. Build the JAR:
   ```
   mvn clean package -DskipTests
   ```
   The JAR will be in `target/bajaj-1.0.0.jar`.
4. Run it:
   ```
   java -jar target/bajaj-1.0.0.jar
   ```
   Check the console for output.

## Submission
- Push your code and the JAR to GitHub (make sure the JAR is not in .gitignore)
- Get the RAW link to the JAR from GitHub (right-click and copy link)
- Submit both the repo link and the JAR link

## Details used
- Name: Amit Sharma
- RegNo: REG12985
- Email: amit.sharma@example.com

---
Good luck! If you have any issues, just check the code comments or README.
