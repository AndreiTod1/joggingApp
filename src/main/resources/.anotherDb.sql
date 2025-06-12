CREATE TABLE IF NOT EXISTS users
(
    id             SERIAL PRIMARY KEY,
    username       VARCHAR(50)      NOT NULL UNIQUE,
    password       VARCHAR(60)      NOT NULL,
    total_distance DOUBLE PRECISION NOT NULL DEFAULT 0,
    created_at     TIMESTAMP        NOT NULL DEFAULT NOW(),
    role           VARCHAR(20)      NOT NULL DEFAULT 'USER'
);

CREATE TABLE IF NOT EXISTS cities
(
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS locations
(
    id        SERIAL PRIMARY KEY,
    name      VARCHAR(100)     NOT NULL,
    city_id   INTEGER          NOT NULL REFERENCES cities (id),
    latitude  DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_locations_city ON locations (city_id);

CREATE TABLE IF NOT EXISTS saved_routes
(
    id           SERIAL PRIMARY KEY,
    user_id      INTEGER          NOT NULL REFERENCES users (id),
    name         VARCHAR(200)     NOT NULL,
    total_length DOUBLE PRECISION NOT NULL,
    created_at   TIMESTAMP        NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_saved_routes_user ON saved_routes (user_id);

CREATE TABLE IF NOT EXISTS saved_routes_locations
(
    route_id    INTEGER NOT NULL REFERENCES saved_routes (id),
    seq         INTEGER NOT NULL,
    location_id INTEGER NOT NULL REFERENCES locations (id),
    PRIMARY KEY (route_id, seq)
);

CREATE INDEX IF NOT EXISTS idx_saved_routes_locations_route_seq ON saved_routes_locations (route_id, seq);
CREATE INDEX IF NOT EXISTS idx_srl_location ON saved_routes_locations (location_id);

CREATE TABLE IF NOT EXISTS graph_node
(
    location_id INTEGER PRIMARY KEY REFERENCES locations (id) ON DELETE CASCADE,
    is_active   BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS graph_edge
(
    id        SERIAL PRIMARY KEY,
    source_id INTEGER          NOT NULL REFERENCES graph_node (location_id) ON DELETE CASCADE,
    target_id INTEGER          NOT NULL REFERENCES graph_node (location_id) ON DELETE CASCADE,
    distance  DOUBLE PRECISION NOT NULL,
    UNIQUE (source_id, target_id)
);

CREATE INDEX IF NOT EXISTS idx_graph_edge_source ON graph_edge (source_id);
CREATE INDEX IF NOT EXISTS idx_graph_edge_target ON graph_edge (target_id);

CREATE TABLE IF NOT EXISTS workout
(
    id       SERIAL PRIMARY KEY,
    user_id  INTEGER          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    distance DOUBLE PRECISION NOT NULL,
    duration INTEGER          NOT NULL,
    date     TIMESTAMP        NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION trg_workout_update_user_on_insert()
    RETURNS TRIGGER AS
$$
DECLARE
    dist DOUBLE PRECISION := NEW.distance;
BEGIN
    UPDATE users
    SET total_distance = total_distance + dist
    WHERE id = NEW.user_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Utilizatorul cu id=% nu există în tabela users', NEW.user_id;
    END IF;

    RETURN NEW;

EXCEPTION
    WHEN OTHERS THEN
        RAISE EXCEPTION 'Eroare neașteptată în trg_workout_update_user_on_insert: %', SQLERRM;
END;
$$
    LANGUAGE plpgsql;

CREATE TRIGGER trg_workout_after_insert
    AFTER INSERT
    ON workout
    FOR EACH ROW
EXECUTE FUNCTION trg_workout_update_user_on_insert();


CREATE OR REPLACE FUNCTION trg_before_delete_saved_route()
    RETURNS TRIGGER AS
$$
BEGIN
    DELETE
    FROM saved_routes_locations
    WHERE route_id = OLD.id;

    RETURN OLD;
EXCEPTION
    WHEN OTHERS THEN
        RAISE EXCEPTION 'Nu am putut sterge saved_routes_locations pentru route_id=%: %', OLD.id, SQLERRM;
END;
$$
    LANGUAGE plpgsql;

CREATE TRIGGER trg_saved_routes_before_delete
    BEFORE DELETE
    ON saved_routes
    FOR EACH ROW
EXECUTE FUNCTION trg_before_delete_saved_route();



CREATE OR REPLACE FUNCTION find_cycle_with_margin(
    p_target_dist DOUBLE PRECISION,
    p_city_id INTEGER
)
    RETURNS TABLE
            (
                cycle_path INTEGER[],
                total_dist DOUBLE PRECISION
            )
    LANGUAGE plpgsql
AS
$$
BEGIN
    RETURN QUERY
        WITH RECURSIVE
            city_nodes AS (SELECT id
                           FROM locations
                           WHERE city_id = p_city_id),
            walk(path, start_id, current_id, acc_dist) AS (SELECT ARRAY [ge.source_id, ge.target_id],
                                                                  ge.source_id,
                                                                  ge.target_id,
                                                                  ge.distance
                                                           FROM graph_edge ge
                                                                    JOIN city_nodes cn1 ON ge.source_id = cn1.id
                                                                    JOIN city_nodes cn2 ON ge.target_id = cn2.id
                                                           WHERE ge.distance <= p_target_dist * 1.15

                                                           UNION ALL

                                                           SELECT w.path || ge.target_id,
                                                                  w.start_id,
                                                                  ge.target_id,
                                                                  w.acc_dist + ge.distance
                                                           FROM walk w
                                                                    JOIN graph_edge ge
                                                                         ON ge.source_id = w.current_id
                                                                    JOIN city_nodes cn ON ge.target_id = cn.id
                                                           WHERE w.acc_dist + ge.distance <= p_target_dist * 1.15
                                                             AND (
                                                               (ge.target_id = w.start_id
                                                                   AND
                                                                w.acc_dist + ge.distance BETWEEN p_target_dist * 0.85
                                                                    AND p_target_dist * 1.15
                                                                   )
                                                                   OR (
                                                                   ge.target_id != w.start_id
                                                                       AND NOT ge.target_id = ANY (w.path)
                                                                   )
                                                               ))
        SELECT path,
               ROUND(acc_dist::NUMERIC, 2)::DOUBLE PRECISION AS total_dist
        FROM walk
        WHERE current_id = start_id

          AND acc_dist BETWEEN p_target_dist * 0.85 AND p_target_dist * 1.15
        LIMIT 20;

END;
$$;



WITH all_cities AS (SELECT *
                    FROM (VALUES ('Bucharest', 44.4268, 26.1025),
                                 ('Cluj-Napoca', 46.7712, 23.6236),
                                 ('Timisoara', 45.7489, 21.2087),
                                 ('Iasi', 47.1585, 27.6014),
                                 ('Constanta', 44.1598, 28.6348),
                                 ('Brasov', 45.6560, 25.6012),
                                 ('Craiova', 44.3302, 23.7949),
                                 ('Galati', 45.4353, 28.0074),
                                 ('Ploiesti', 44.9467, 26.0361),
                                 ('Oradea', 47.0722, 21.9211),
                                 ('Sibiu', 45.7932, 24.1371),
                                 ('Arad', 46.1866, 21.3123)) AS t(name, lat_c, lon_c)),
     random_cities AS (SELECT *
                       FROM all_cities
                       ORDER BY random()
                       LIMIT 4),
     inserted_cities AS (
         INSERT INTO cities (name)
             SELECT name FROM random_cities
             ON CONFLICT (name) DO NOTHING
             RETURNING id, name),
     city_centers AS (SELECT c.id, rc.name, rc.lat_c, rc.lon_c
                      FROM inserted_cities c
                               JOIN random_cities rc ON c.name = rc.name)
INSERT
INTO locations(name, city_id, latitude, longitude)
SELECT cc.name || ' ' || gs,
       cc.id,
       (cc.lat_c + (random() * 0.02 - 0.01)),
       (cc.lon_c + (random() * 0.02 - 0.01))
FROM city_centers cc
         CROSS JOIN generate_series(1, 200) AS gs
ON CONFLICT DO NOTHING;

INSERT INTO graph_node(location_id)
SELECT id
FROM locations
ON CONFLICT DO NOTHING;

TRUNCATE TABLE graph_edge;

DO
$$
    DECLARE
        rec   RECORD;
        neigh RECORD;
    BEGIN
        FOR rec IN
            SELECT id, city_id, latitude AS lat1, longitude AS lon1
            FROM locations
            ORDER BY id
            LOOP
                FOR neigh IN
                    SELECT id2, dist
                    FROM (SELECT l2.id       AS id2,
                                 6371000 * acos(
                                         cos(radians(rec.lat1))
                                             * cos(radians(l2.latitude))
                                             * cos(radians(l2.longitude) - radians(rec.lon1))
                                             + sin(radians(rec.lat1))
                                             * sin(radians(l2.latitude))
                                           ) AS dist
                          FROM locations l2
                          WHERE l2.city_id = rec.city_id
                            AND l2.id != rec.id) AS sub
                    WHERE sub.dist BETWEEN 200 AND 1200
                    ORDER BY random()
                    LIMIT 4
                    LOOP
                        IF EXISTS (SELECT 1
                                   FROM graph_edge
                                   WHERE source_id = neigh.id2
                                     AND target_id = rec.id) THEN
                            CONTINUE;
                        END IF;

                        INSERT INTO graph_edge(source_id, target_id, distance)
                        VALUES (rec.id, neigh.id2, ROUND(neigh.dist::NUMERIC, 2)::DOUBLE PRECISION)
                        ON CONFLICT (source_id, target_id) DO NOTHING;
                    END LOOP;
            END LOOP;
    END;
$$;

