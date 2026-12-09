# EV Charging Planner
Web app for EV drivers: UK energy mix overview, best charging window finder, charger reservations.

**Live app:** https://app.green-charge.nightguys-projects.top

## Tech stack
- Frontend: React + TypeScript, Vite
- Backend: Spring Boot (Java), Maven
- Database: PostgreSQL on Supabase
- Deployment: Render

# Running project locally #
To run project on your machine clone the repo and follow below instructions for backend and frontend
### Set up Backend ###
1. Copy env.sample and name it .env then link it as enviroment variables file in your IDE
2. Download and run Docker to enable easy database setup
3. Download and use JDK 27+ (Liberica preffered)
4. To run the application locally create run configuration for Spring Boot app or use commands below in backend folder:
```
./mvnw spring-boot:run       # macOS/Linux
mvnw.cmd spring-boot:run     # Windows
```
### Set up Frontend ###
1. Copy env.sample and name it .env
2. Install node and npm to check installation run:
```
node -v
npm -v
```
3. Install js modules (npm packages):
```
npm install -D
```
4. Run Frontend locally:
```
npm run dev
```
Frontend should be hosted on `localhost:5173` by default

# Test data #
Usernames avaliable for testing: jan, anna, piotr
with password: password123
App uses 3 predefined chargers
App don't have any reservations created

# Design decisions #

Reservations can be only done on full hours (eg. 12:00 not 12:30 or 12:34)
Start and end of the day is measured using backend TIME_ZONE (Europe/Warsaw) that is hardcoded into app.
It can be moved into .env file after abstracting date parsing from Interval record to parser

Users don't have limits of number of reservation or how much further they can place them

Frontend uses recharts library for showing data and shows reservation time in Europe/Warsaw time zone

# Tests #
Backend:
tests for services focused mostly on correct time boundaries according to Europe/Warsaw time zone and project requirements including edge cases
Frontend:
test if time util uses correct date and time types and works with edge cases
test if reservation form correctly validates user input