COMP3005 Database Management Systems: Final Project (Health & Fitness Club Management System)

Teodor Ristic 101336978 (solo group #187)

This is a java program that connects to postgres w/ JDBC and runs a health and fitness club.
There are 3 types of users (members, trainers and admins) and each one gets their own menu after logging in with their email.

Demo Video: https://youtu.be/t20KdXXyVz4

FILES:
- "sql/DDL.sql" creates all the tables, the view (class_schedule), the trigger and the index
- "sql/DML.sql" inserts the sample data (5+ rows in every table)
- "app/Main.java" the login screen, the menus for each user and reading the input
- "app/DBConnection.java" database url/user/password
- "app/MemberOperations.java" member functions
- "app/TrainerOperations.java" trainer functions
- "app/AdminOperations.java" admin functions
- "lib/postgresql-42.7.14.jar" the PostgreSQL JDBC driver
- "docs/ERD.pdf" ER diagram, assumptions, mapping and normalization

SETUP:
1. In pgAdmin, create a database called "fitness_club_db" or something fitness related (make sure to rename the URL in DBConnection.java)
2. Open a Query Tool on, for example, "fitness_club_db" and run DDL.sql, then DML.sql
3. In DBConnection.java, set value for password to your PostgreSQL password

(running DDL.sql and DML.sql again resets everything back to the sample data) 

COMPILING PROG.:

Terminal (MacOS):
1. javac -d out app/*.java
2. java -cp "out:lib/postgresql-42.7.14.jar" Main

Windows OS: out;lib/postgresql-42.7.14.jar (for second command)

IDE:
1. Open the project in an IDE
2. Add the jar in lib as an external library
3. Run Main.java.

LOGINS (from the sample data, no passwords):
- Member: teo.r@gmail.com, drilon.s@gmail.com, eva.m@gmail.com
- Trainer: danko.m@gmail.com, luka.m@gmail.com, harun.z@gmail.com
- Admin: option 4 on the main menu (no login)
- New members can register with option 2 on the main menu

Dates are typed like 2027-01-15 and times like 2027-01-15 14:30.
The classes and trainer availability in the sample data are in January 2027.

FUNCTIONS (8):

Member
1. User Registration (main menu 2): new member with a unique email
2. Profile Management (member 1, 2): update name, email and phone, and set a goal weight
3. Health History (member 3, 4): log new metrics (always a new entry with the time) and see the history
4. Group Class Registration (member 5): cant register if the class is full (trigger) or if already registered

Trainer

5. Set Availability (trainer 1): add a time slot, it cant overlap with one the trainer already has
6. Schedule View (trainer 2): the classes the trainer is teaching (uses the class_schedule view)

Admin

7. Room Booking (admin 3): move a class to a different room, no double booking and the room has to fit the class
8. Class Management (admin 1, 2): create a class or change its time, the trainer has to be available and not teaching another class at that time

TEST CASES (failures, if wanting to test the program when grading):
- Register with teo.r@gmail.com (email already used)
- As Teo, set the goal weight to -5 (CHECK constraint)
- As Eva, register for class 4 Spin Cycle (class is full)
- As Teo, register for class 1 Super Strength (already registered)
- As Danko, add availability from 2027-01-11 11:00 to 2027-01-11 14:00 (overlaps his 08:00 to 12:00 slot)
- As an admin, create a class with trainer 5 (Adel) from 2027-01-16 20:00 to 2027-01-16 21:00 (Adel isnt available)
- As an admin, create a class with trainer 1 (Danko) from 2027-01-11 09:30 to 2027-01-11 10:30 (Danko is teaching Super Strength)
- As an admin, move class 2 Zen Yoga to room 1 (Main Room is already booked at that time)
- As an admin, move class 3 HIIT Workout (15 spots) to room 3 (Spin Room only fits 12)
