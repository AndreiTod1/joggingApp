-- schema.sql

CREATE TABLE IF NOT EXISTS users
(
    id             SERIAL,
    username       VARCHAR(50) NOT NULL,
    password       VARCHAR(256) NOT NULL,
    total_distance NUMERIC(12, 2)       DEFAULT 0,
    created_at     DATE        NOT NULL DEFAULT NOW(),
    role           VARCHAR(20) NOT NULL DEFAULT 'USER',
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_nickname UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS cities
(
    id   SERIAL,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT pk_cities PRIMARY KEY (id),
    CONSTRAINT uq_cities_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS locations
(
    id        SERIAL,
    name      VARCHAR(100)   NOT NULL,
    city_id   INTEGER        NOT NULL,
    latitude  NUMERIC(10, 8) NOT NULL,
    longitude NUMERIC(11, 8) NOT NULL,
    CONSTRAINT pk_locations PRIMARY KEY (id),
    CONSTRAINT fk_locations_city FOREIGN KEY (city_id) REFERENCES cities (id)
);

CREATE INDEX IF NOT EXISTS idx_locations_city ON locations (city_id);

CREATE TABLE IF NOT EXISTS saved_routes
(
    id           SERIAL,
    user_id      INTEGER        NOT NULL,
    name         VARCHAR(200)   NOT NULL,
    total_length NUMERIC(10, 2) NOT NULL,
    created_at   DATE           NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_saved_routes PRIMARY KEY (id),
    CONSTRAINT fk_saved_routes_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX IF NOT EXISTS idx_saved_routes_user ON saved_routes (user_id);

CREATE TABLE IF NOT EXISTS saved_routes_locations
(
    route_id    INTEGER NOT NULL,
    seq         INTEGER NOT NULL,
    location_id INTEGER NOT NULL,
    CONSTRAINT pk_saved_routes_locations PRIMARY KEY (route_id, seq),
    CONSTRAINT fk_srl_saved_route FOREIGN KEY (route_id) REFERENCES saved_routes (id) ON DELETE CASCADE,
    CONSTRAINT fk_srl_location FOREIGN KEY (location_id) REFERENCES locations (id)
);

CREATE INDEX IF NOT EXISTS idx_saved_routes_locations_route_seq ON saved_routes_locations (route_id, seq);

CREATE TABLE IF NOT EXISTS leaderboard_distance
(
    user_id        INTEGER,
    total_distance NUMERIC(14, 2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_leaderboard_distance PRIMARY KEY (user_id),
    CONSTRAINT fk_leaderboard_distance_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS graph_node
(
    location_id INTEGER NOT NULL,
    is_active   BOOLEAN DEFAULT TRUE,
    CONSTRAINT pk_graph_node PRIMARY KEY (location_id),
    CONSTRAINT fk_graph_node_location FOREIGN KEY (location_id) REFERENCES locations (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS graph_edge
(
    id        SERIAL,
    source_id INTEGER       NOT NULL,
    target_id INTEGER       NOT NULL,
    distance  NUMERIC(8, 2) NOT NULL,
    CONSTRAINT pk_graph_edge PRIMARY KEY (id),
    CONSTRAINT fk_graph_edge_source FOREIGN KEY (source_id) REFERENCES graph_node (location_id) ON DELETE CASCADE,
    CONSTRAINT fk_graph_edge_target FOREIGN KEY (target_id) REFERENCES graph_node (location_id) ON DELETE CASCADE,
    CONSTRAINT uq_graph_edge_pair UNIQUE (source_id, target_id)
);

CREATE INDEX IF NOT EXISTS idx_graph_edge_source ON graph_edge (source_id);
CREATE INDEX IF NOT EXISTS idx_graph_edge_target ON graph_edge (target_id);

CREATE TABLE IF NOT EXISTS workout
(
    id       SERIAL,
    user_id  INTEGER        NOT NULL,
    route_id INTEGER        NOT NULL,
    distance NUMERIC(10, 2) NOT NULL,
    duration INTEGER        NOT NULL,
    date     DATE           NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_workout PRIMARY KEY (id),
    CONSTRAINT fk_workout_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_workout_route FOREIGN KEY (route_id) REFERENCES saved_routes (id) ON DELETE CASCADE
);

CREATE OR REPLACE FUNCTION trg_workout_update_user_leaderboard()
    RETURNS TRIGGER AS
'
    BEGIN
        UPDATE users
        SET total_distance = total_distance + NEW.distance
        WHERE id = NEW.user_id;

        INSERT INTO leaderboard_distance(user_id, total_distance)
        VALUES (NEW.user_id, NEW.distance)
        ON CONFLICT (user_id)
            DO UPDATE
            SET total_distance = leaderboard_distance.total_distance + EXCLUDED.total_distance;

        RETURN NEW;
    END;
'
    LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_workout_after_insert
    AFTER INSERT
    ON workout
    FOR EACH ROW
EXECUTE FUNCTION trg_workout_update_user_leaderboard();
