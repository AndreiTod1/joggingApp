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
    user_id  INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    distance DOUBLE PRECISION NOT NULL,
    duration INTEGER NOT NULL,
    date     TIMESTAMP NOT NULL DEFAULT NOW()
);
/**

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
        RAISE EXCEPTION 'Not found id=% in users table', NEW.user_id;
    END IF;

    RETURN NEW;

EXCEPTION
    WHEN OTHERS THEN
        RAISE EXCEPTION 'Fatal err: %', SQLERRM;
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
        RAISE EXCEPTION 'Can''t delete saved_routes_locations for route_id=%: %', OLD.id, SQLERRM;
END;
$$
    LANGUAGE plpgsql;

CREATE TRIGGER trg_saved_routes_before_delete
    BEFORE DELETE
    ON saved_routes
    FOR EACH ROW
EXECUTE FUNCTION trg_before_delete_saved_route();

 */