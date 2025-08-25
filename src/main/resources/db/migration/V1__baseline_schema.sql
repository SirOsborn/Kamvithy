-- Baseline schema for Kamvithy.
-- If the DB was already initialized (e.g., via docker exec), Flyway will baseline and skip this.
-- This file mirrors src/main/resources/db/postgresql/kamvithy_schema.sql without psql-specific commands.

BEGIN;

DROP TABLE IF EXISTS registrations CASCADE;
DROP TABLE IF EXISTS events CASCADE;
DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE users (
	id               BIGSERIAL PRIMARY KEY,
	full_name        VARCHAR(100) NOT NULL,
	email            VARCHAR(255) NOT NULL UNIQUE,
	password         VARCHAR(255) NOT NULL,
	phone_number     VARCHAR(50),
	role             VARCHAR(20) NOT NULL,
	is_verified      BOOLEAN NOT NULL DEFAULT FALSE,
	created_at       TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
	updated_at       TIMESTAMP WITHOUT TIME ZONE
);

ALTER TABLE users
	ADD CONSTRAINT users_role_chk CHECK (role IN ('USER','ADMIN','ORGANIZER'));

CREATE TABLE events (
	id                     BIGSERIAL PRIMARY KEY,
	title                  VARCHAR(200) NOT NULL,
	description            TEXT NOT NULL,
	location               VARCHAR(255) NOT NULL,
	start_time             TIMESTAMP WITHOUT TIME ZONE NOT NULL,
	end_time               TIMESTAMP WITHOUT TIME ZONE NOT NULL,
	max_participants       INTEGER,
	registration_deadline  TIMESTAMP WITHOUT TIME ZONE,
	organizer_id           BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
	status                 VARCHAR(20) NOT NULL,
	type                   VARCHAR(30) NOT NULL,
	created_at             TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
	updated_at             TIMESTAMP WITHOUT TIME ZONE,
	cover_image_url        VARCHAR(1024),
	cover_image_name       VARCHAR(255)
);

ALTER TABLE events
	ADD CONSTRAINT events_status_chk CHECK (status IN (
		'ACTIVE','OPEN','CLOSED','FULL','IN_PROGRESS','COMPLETED','CANCELLED','DRAFT'
	));

ALTER TABLE events
	ADD CONSTRAINT events_type_chk CHECK (type IN (
		'WORKSHOP','CONFERENCE','TRAINING','SEMINAR','NETWORKING','COMPETITION','CULTURAL','BUSINESS','EDUCATION','OTHER'
	));

ALTER TABLE events
	ADD CONSTRAINT events_time_chk CHECK (end_time > start_time);
ALTER TABLE events
	ADD CONSTRAINT events_capacity_chk CHECK (max_participants IS NULL OR max_participants > 0);
ALTER TABLE events
	ADD CONSTRAINT events_deadline_chk CHECK (registration_deadline IS NULL OR registration_deadline <= start_time);

CREATE INDEX idx_events_start_time ON events(start_time);
CREATE INDEX idx_events_type ON events(type);
CREATE INDEX idx_events_status ON events(status);
CREATE INDEX idx_events_organizer ON events(organizer_id);

CREATE TABLE registrations (
	id             BIGSERIAL PRIMARY KEY,
	user_id        BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
	event_id       BIGINT NOT NULL REFERENCES events(id) ON DELETE CASCADE,
	status         VARCHAR(20) NOT NULL,
	registered_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
	confirmed_at   TIMESTAMP WITHOUT TIME ZONE,
	cancelled_at   TIMESTAMP WITHOUT TIME ZONE,
	notes          TEXT,
	CONSTRAINT uk_reg_user_event UNIQUE (user_id, event_id)
);

ALTER TABLE registrations
	ADD CONSTRAINT registrations_status_chk CHECK (status IN (
		'PENDING','CONFIRMED','CANCELLED','WAITLISTED','ATTENDED','NO_SHOW'
	));

CREATE INDEX idx_reg_event ON registrations(event_id);
CREATE INDEX idx_reg_user ON registrations(user_id);
CREATE INDEX idx_reg_event_status ON registrations(event_id, status);
CREATE INDEX idx_reg_event_status_registered ON registrations(event_id, status, registered_at);

CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
	NEW.updated_at := NOW();
	RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_set_updated_at
BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_events_set_updated_at
BEFORE UPDATE ON events
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE OR REPLACE FUNCTION registration_set_status_timestamps()
RETURNS TRIGGER AS $$
BEGIN
	IF TG_OP = 'UPDATE' THEN
		IF NEW.status = 'CONFIRMED' AND (OLD.status IS DISTINCT FROM 'CONFIRMED') THEN
			IF NEW.confirmed_at IS NULL THEN NEW.confirmed_at := NOW(); END IF;
		ELSIF NEW.status = 'CANCELLED' AND (OLD.status IS DISTINCT FROM 'CANCELLED') THEN
			IF NEW.cancelled_at IS NULL THEN NEW.cancelled_at := NOW(); END IF;
		END IF;
	END IF;
	RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_reg_before_upd_ts
BEFORE UPDATE ON registrations
FOR EACH ROW EXECUTE FUNCTION registration_set_status_timestamps();

CREATE OR REPLACE FUNCTION registration_enforce_capacity()
RETURNS TRIGGER AS $$
DECLARE
	v_max INTEGER;
	v_confirmed_count INTEGER;
BEGIN
	IF NEW.status = 'CONFIRMED' THEN
		SELECT max_participants INTO v_max FROM events WHERE id = NEW.event_id FOR UPDATE;
		IF v_max IS NOT NULL THEN
			SELECT COUNT(*) INTO v_confirmed_count FROM registrations 
			  WHERE event_id = NEW.event_id AND status = 'CONFIRMED';
			IF v_confirmed_count >= v_max THEN
				NEW.status := 'WAITLISTED';
				NEW.confirmed_at := NULL;
			END IF;
		END IF;
	END IF;
	RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_reg_before_ins_upd_capacity
BEFORE INSERT OR UPDATE ON registrations
FOR EACH ROW EXECUTE FUNCTION registration_enforce_capacity();

CREATE OR REPLACE FUNCTION registration_promote_waitlist(p_event_id BIGINT)
RETURNS VOID AS $$
DECLARE
	v_max INTEGER;
	v_confirmed_count INTEGER;
	v_to_promote BIGINT;
BEGIN
	SELECT max_participants INTO v_max FROM events WHERE id = p_event_id;
	IF v_max IS NULL THEN
		SELECT id INTO v_to_promote
		FROM registrations
		WHERE event_id = p_event_id AND status = 'WAITLISTED'
		ORDER BY registered_at ASC
		LIMIT 1;
		IF v_to_promote IS NOT NULL THEN
			UPDATE registrations
			   SET status = 'CONFIRMED', confirmed_at = NOW()
			 WHERE id = v_to_promote;
		END IF;
	ELSE
		SELECT COUNT(*) INTO v_confirmed_count FROM registrations 
		  WHERE event_id = p_event_id AND status = 'CONFIRMED';
		IF v_confirmed_count < v_max THEN
			SELECT id INTO v_to_promote
			FROM registrations
			WHERE event_id = p_event_id AND status = 'WAITLISTED'
			ORDER BY registered_at ASC
			LIMIT 1;
			IF v_to_promote IS NOT NULL THEN
				UPDATE registrations
				   SET status = 'CONFIRMED', confirmed_at = NOW()
				 WHERE id = v_to_promote;
			END IF;
		END IF;
	END IF;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION registration_after_update_promote()
RETURNS TRIGGER AS $$
BEGIN
	IF OLD.status = 'CONFIRMED' AND NEW.status <> 'CONFIRMED' THEN
		PERFORM registration_promote_waitlist(NEW.event_id);
	END IF;
	RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_reg_after_upd_promote
AFTER UPDATE ON registrations
FOR EACH ROW EXECUTE FUNCTION registration_after_update_promote();

CREATE OR REPLACE FUNCTION registration_after_delete_promote()
RETURNS TRIGGER AS $$
BEGIN
	IF OLD.status = 'CONFIRMED' THEN
		PERFORM registration_promote_waitlist(OLD.event_id);
	END IF;
	RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_reg_after_del_promote
AFTER DELETE ON registrations
FOR EACH ROW EXECUTE FUNCTION registration_after_delete_promote();

CREATE OR REPLACE FUNCTION registration_guard_window()
RETURNS TRIGGER AS $$
DECLARE
	v_start TIMESTAMP;
	v_deadline TIMESTAMP;
	v_status VARCHAR(20);
BEGIN
	SELECT start_time, registration_deadline, status
	  INTO v_start, v_deadline, v_status
	  FROM events WHERE id = NEW.event_id;
	IF v_start IS NULL THEN
		RAISE EXCEPTION 'Registration failed: event % not found', NEW.event_id;
	END IF;
	IF v_status NOT IN ('ACTIVE','OPEN') THEN
		RAISE EXCEPTION 'Registration not allowed: event status is %', v_status;
	END IF;
	IF NOW() >= v_start THEN
		RAISE EXCEPTION 'Registration closed: event already started';
	END IF;
	IF v_deadline IS NOT NULL AND NOW() > v_deadline THEN
		RAISE EXCEPTION 'Registration closed: deadline has passed';
	END IF;
	RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_reg_before_insert_guard
BEFORE INSERT ON registrations
FOR EACH ROW EXECUTE FUNCTION registration_guard_window();

CREATE OR REPLACE VIEW event_registration_stats AS
SELECT e.id AS event_id,
	   COUNT(r.id) FILTER (WHERE r.status IN ('PENDING','CONFIRMED','CANCELLED','WAITLISTED','ATTENDED','NO_SHOW')) AS total_registrations,
	   COUNT(r.id) FILTER (WHERE r.status = 'CONFIRMED') AS confirmed_count,
	   COUNT(r.id) FILTER (WHERE r.status = 'WAITLISTED') AS waitlisted_count,
	   e.max_participants,
	   CASE WHEN e.max_participants IS NULL THEN NULL
			ELSE GREATEST(e.max_participants - COUNT(r.id) FILTER (WHERE r.status = 'CONFIRMED'), 0)
	   END AS available_spots
  FROM events e
  LEFT JOIN registrations r ON r.event_id = e.id
 GROUP BY e.id;

COMMIT;
