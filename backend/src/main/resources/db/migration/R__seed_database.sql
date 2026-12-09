INSERT INTO users (username, password) VALUES
                                           ('anna',  '$2a$10$q/YZmCbwU51.1nzs7W61h.vgNJpnu1zri/npngyYeVelprMfJVsYe'),
                                           ('jan',   '$2a$10$q/YZmCbwU51.1nzs7W61h.vgNJpnu1zri/npngyYeVelprMfJVsYe'),
                                           ('piotr', '$2a$10$q/YZmCbwU51.1nzs7W61h.vgNJpnu1zri/npngyYeVelprMfJVsYe')
    ON CONFLICT (username) DO NOTHING;

INSERT INTO chargers (code, name, location) VALUES
                                                ('CH-001', 'Charger Alpha', 'London, Westminster'),
                                                ('CH-002', 'Charger Beta',  'Manchester, Piccadilly'),
                                                ('CH-003', 'Charger Gamma', 'Edinburgh, Waverley')
    ON CONFLICT (code) DO UPDATE
                              SET name = EXCLUDED.name,
                              location = EXCLUDED.location;