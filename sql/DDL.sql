DROP TABLE IF EXISTS class_registration CASCADE;
DROP TABLE IF EXISTS group_class CASCADE;
DROP TABLE IF EXISTS trainer_availability CASCADE;
DROP TABLE IF EXISTS health_metric CASCADE;
DROP TABLE IF EXISTS room CASCADE;
DROP TABLE IF EXISTS trainer CASCADE;
DROP TABLE IF EXISTS member CASCADE;

CREATE TABLE member (
    member_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE, 
    date_of_birth DATE NOT NULL,
    gender VARCHAR(10) NOT NULL CHECK (gender IN ('Male', 'Female', 'Other')),
    phone VARCHAR(20) NOT NULL,
    goal_weight NUMERIC(5,1) CHECK (goal_weight > 0)
);

CREATE TABLE health_metric (
    member_id INT NOT NULL,
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    weight_kg NUMERIC(5,1) NOT NULL CHECK (weight_kg > 0),
    height_cm NUMERIC(5,1) NOT NULL CHECK (height_cm > 0),
    heart_rate INT NOT NULL CHECK (heart_rate > 0),
    PRIMARY KEY (member_id, recorded_at),
    FOREIGN KEY (member_id) REFERENCES member (member_id)
);

CREATE TABLE trainer (
    trainer_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE trainer_availability (
    availability_id SERIAL PRIMARY KEY,
    trainer_id INT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    CHECK (end_time > start_time),
    FOREIGN KEY (trainer_id) REFERENCES trainer (trainer_id)
);

CREATE TABLE room (
    room_id SERIAL PRIMARY KEY,
    room_name VARCHAR(50) NOT NULL UNIQUE,
    capacity INT NOT NULL CHECK (capacity > 0)
);

CREATE TABLE group_class (
    class_id SERIAL PRIMARY KEY,
    class_name VARCHAR(50) NOT NULL,
    trainer_id INT NOT NULL,
    room_id INT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0),
    CHECK (end_time > start_time),
    FOREIGN KEY (trainer_id) REFERENCES trainer (trainer_id),
    FOREIGN KEY (room_id) REFERENCES room (room_id)
);

CREATE TABLE class_registration (
    member_id INT NOT NULL,
    class_id INT NOT NULL,
    PRIMARY KEY (member_id, class_id),
    FOREIGN KEY (member_id) REFERENCES member (member_id),
    FOREIGN KEY (class_id) REFERENCES group_class (class_id)
);

--each class with its trainer, room and how many members signed up (the count isnt stored anywhere)
--used for the member's class list, the trainer's schedule and the admin's class list
CREATE VIEW class_schedule AS
SELECT c.class_id, c.class_name, c.trainer_id, t.first_name, t.last_name, r.room_name, c.start_time, c.end_time, c.capacity, COUNT(cr.member_id) AS registered
FROM group_class c
JOIN trainer t ON c.trainer_id = t.trainer_id
JOIN room r ON c.room_id = r.room_id
LEFT OUTER JOIN class_registration cr ON c.class_id = cr.class_id
GROUP BY c.class_id, c.class_name, c.trainer_id, t.first_name, t.last_name, r.room_name, c.start_time, c.end_time, c.capacity;

--stops a registration if the class already has as many members as its capacity
CREATE OR REPLACE FUNCTION check_class_capacity()
returns TRIGGER
language plpgsql
AS
$$
begin
IF (SELECT COUNT(*) FROM class_registration WHERE class_id = NEW.class_id) >= (SELECT capacity FROM group_class WHERE class_id = NEW.class_id)
THEN
RAISE EXCEPTION 'This class is full';
END IF;
RETURN NEW;
end;
$$;

CREATE TRIGGER class_capacity
BEFORE INSERT
ON class_registration
FOR EACH ROW
EXECUTE PROCEDURE check_class_capacity();

--the app looks up a trainer's classes a lot (trainer schedule and the checks when an admin makes or moves a class)
CREATE INDEX group_class_trainer_index
ON group_class (trainer_id);

