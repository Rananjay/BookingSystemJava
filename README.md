# Vehicle Service Booking System

A JavaFX desktop application for booking vehicle service appointments. Data is stored in MySQL through JDBC. This is a plain Java project (no Maven, no Gradle).

## Features

- Booking form with customer, phone, registration (RC) number, car make/model, service type (radio buttons), date and time
- Input validation with clear error messages
- Rules: 2 service bays per time slot, one booking per vehicle per day, no past dates, no Sundays
- Database work (insert and view) runs on a background thread (Runnable) so the UI stays responsive
- PreparedStatement and try-with-resources for all JDBC code

## Requirements

- JDK 25
- JavaFX SDK 25
- MySQL Server 8+ (and MySQL Workbench or the mysql command line)
- MySQL Connector/J JAR
- Eclipse or IntelliJ IDEA

## Setup

1. Create the database: run `database.sql` in MySQL Workbench. It creates `vehicle_service_db` and the `service_booking` table.
2. Create your password file: copy `db.properties.example` to `db.properties` in the project root (the same folder as `src`). Then put your own MySQL username and password in it. `db.properties` is listed in `.gitignore`, so it is never uploaded.
3. Add the libraries:
   - JavaFX SDK `lib` JARs go on the Modulepath.
   - The MySQL Connector/J JAR goes on the Classpath.
4. Set the project JDK and compiler compliance to 25.

## How to run

### Eclipse

1. Import the project (File > Import > Existing Projects into Workspace).
2. Fix the library paths under Build Path > Configure Build Path if they point to another computer.
3. Right-click `src/application/Main.java` > Run As > Run Configurations > Arguments tab > VM arguments:

   `--module-path "PATH_TO_JAVAFX_SDK/lib" --add-modules javafx.controls`

4. Click Run.

### IntelliJ IDEA

1. Open the project and add the JavaFX SDK and MySQL JAR under File > Project Structure > Libraries.
2. Edit the Run Configuration for `application.Main` and add the same VM options as above.
3. Click Run.

## Project structure

```
src/
  module-info.java
  application/
    Main.java          JavaFX UI, validation and event handling
    Booking.java       Data model
    BookingTask.java   Runnable that saves a booking in the background
    DBConnection.java  JDBC connection (reads db.properties)
database.sql           Database and table creation script
db.properties.example  Template for your local credentials
```

## Security note

No passwords are stored in this repository. Database credentials are read at runtime from a local `db.properties` file that Git ignores.
