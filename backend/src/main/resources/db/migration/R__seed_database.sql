INSERT INTO users (username, password) VALUES
                                           ('anna',  '$2a$10$q/YZmCbwU51.1nzs7W61h.vgNJpnu1zri/npngyYeVelprMfJVsYe'),
                                           ('jan',   '$2a$10$q/YZmCbwU51.1nzs7W61h.vgNJpnu1zri/npngyYeVelprMfJVsYe'),
                                           ('piotr', '$2a$10$q/YZmCbwU51.1nzs7W61h.vgNJpnu1zri/npngyYeVelprMfJVsYe')
    ON CONFLICT (username) DO NOTHING;