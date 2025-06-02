-- orase
INSERT INTO cities(name)
VALUES ('Bucharest'),
       ('Cluj-Napoca'),
       ('Timisoara'),
       ('Iași') ON CONFLICT (name) DO NOTHING;