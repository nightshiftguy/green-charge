CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE chargers (
                          id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          public_id UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE,
                          code      VARCHAR(20)  NOT NULL UNIQUE,
                          name      VARCHAR(100) NOT NULL,
                          location  VARCHAR(200) NOT NULL
);

CREATE TABLE reservations (
                              id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              public_id UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE,
                              charger_id  BIGINT      NOT NULL REFERENCES chargers (id),
                              user_id     BIGINT      NOT NULL,
                              start_time  TIMESTAMPTZ NOT NULL,
                              end_time    TIMESTAMPTZ NOT NULL,
                              status      VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
                              created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),

                              CONSTRAINT chk_status CHECK (status IN ('ACTIVE', 'CANCELLED')),

    -- 1 do 6 full hours
                              CONSTRAINT chk_duration CHECK (
                                  end_time - start_time IN (
                                      INTERVAL '1 hour', INTERVAL '2 hours', INTERVAL '3 hours',
                                      INTERVAL '4 hours', INTERVAL '5 hours', INTERVAL '6 hours')
                                  ),

    -- same charger can't have overlapping reservations
                              CONSTRAINT no_overlap EXCLUDE USING gist (
                                    charger_id WITH =,
                                    tstzrange(start_time, end_time) WITH &&
                              ) WHERE (status = 'ACTIVE')
);

CREATE INDEX idx_reservations_user ON reservations (user_id);