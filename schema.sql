CREATE SEQUENCE IF NOT EXISTS dragon_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS app_users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(80) UNIQUE NOT NULL,
    password_hash CHAR(128) NOT NULL
);

CREATE TABLE IF NOT EXISTS dragons (
    id BIGINT PRIMARY KEY DEFAULT nextval('dragon_id_seq'),
    owner_id INTEGER NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    coordinates_x DOUBLE PRECISION NOT NULL CHECK (coordinates_x <= 155),
    coordinates_y INTEGER NOT NULL,
    creation_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    age INTEGER NOT NULL CHECK (age > 0),
    description TEXT,
    weight BIGINT NOT NULL CHECK (weight > 0),
    character VARCHAR(20) NOT NULL,
    killer_name TEXT,
    killer_height INTEGER,
    killer_eye_color VARCHAR(20),
    CHECK (
        (killer_name IS NULL AND killer_height IS NULL AND killer_eye_color IS NULL)
        OR (killer_name IS NOT NULL AND killer_height IS NOT NULL AND killer_height > 0)
    )
);
