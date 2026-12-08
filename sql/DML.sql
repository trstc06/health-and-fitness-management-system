INSERT INTO member (first_name, last_name, email, date_of_birth, gender, phone, goal_weight) VALUES
('Teo', 'Ristic', 'teo.r@gmail.com', '1998-04-12', 'Male', '613-000-0001', 80.0),
('Drilon', 'Selani', 'drilon.s@gmail.com', '2001-09-23', 'Male', '613-000-0002', 58.0),
('Karim', 'Ghandour', 'karim.g@gmail.com', '1995-01-30', 'Male', '613-000-0003', 75.0),
('Ana', 'Milinkovic', 'ana.m@gmail.com', '2003-06-08', 'Female', '613-000-0004', 62.0),
('Eva', 'Milinkovic', 'eva.m@gmail.com', '1990-11-15', 'Female', '613-000-0005', 90.0);

INSERT INTO health_metric (member_id, recorded_at, weight_kg, height_cm, heart_rate) VALUES
(1, '2026-09-01 08:30', 88.5, 180.0, 74),
(1, '2026-10-01 08:30', 86.0, 180.0, 71),
(1, '2026-11-01 08:30', 84.2, 180.0, 69),
(2, '2026-09-03 17:00', 62.0, 165.0, 70),
(2, '2026-11-05 17:15', 60.4, 165.0, 68),
(3, '2026-09-10 07:45', 77.0, 175.5, 72),
(4, '2026-10-01 12:00', 65.3, 160.0, 76),
(5, '2026-10-15 18:20', 101.0, 188.0, 80);

INSERT INTO trainer (first_name, last_name, email) VALUES
('Danko', 'Misev', 'danko.m@gmail.com'),
('Luka', 'Misev', 'luka.m@gmail.com'),
('Harun', 'Zarrug', 'harun.z@gmail.com'),
('Jack', 'Levine', 'jack.l@gmail.com'),
('Adel', 'Yasin', 'adel.y@gmail.com');

INSERT INTO trainer_availability (trainer_id, start_time, end_time) VALUES
(1, '2027-01-11 08:00', '2027-01-11 12:00'),
(1, '2027-01-12 13:00', '2027-01-12 17:00'),
(2, '2027-01-11 09:00', '2027-01-11 13:00'),
(3, '2027-01-13 06:00', '2027-01-13 10:00'),
(3, '2027-01-14 17:00', '2027-01-14 21:00'),
(4, '2027-01-15 10:00', '2027-01-15 14:00'),
(5, '2027-01-16 15:00', '2027-01-16 19:00');

INSERT INTO room (room_name, capacity) VALUES
('Main Room', 20),
('Room A', 15),
('Spin Room', 12),
('Yoga Room', 10),
('Hot Room', 5);

INSERT INTO group_class (class_name, trainer_id, room_id, start_time, end_time, capacity) VALUES
('Super Strength', 1, 1, '2027-01-11 09:00', '2027-01-11 10:00', 15),
('Zen Yoga', 2, 4, '2027-01-11 09:00', '2027-01-11 10:00', 10),
('HIIT Workout', 3, 2, '2027-01-13 08:00', '2027-01-13 09:00', 15),
('Spin Cycle', 3, 3, '2027-01-14 18:00', '2027-01-14 18:45', 2),
('Hot Pilates', 4, 5, '2027-01-15 12:00', '2027-01-15 13:00', 5);

INSERT INTO class_registration (member_id, class_id) VALUES
(1, 1),
(5, 1),
(2, 2),
(3, 3),
(1, 4),
(2, 4),
(4, 5);


