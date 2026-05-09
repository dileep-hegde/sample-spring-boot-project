INSERT INTO genres (id, name) VALUES (1, 'Sci-Fi');
INSERT INTO genres (id, name) VALUES (2, 'Thriller');
INSERT INTO genres (id, name) VALUES (3, 'Drama');
INSERT INTO genres (id, name) VALUES (4, 'Action');

INSERT INTO movies (id, title, description, release_year, duration_minutes, rating, language, created_at)
VALUES (1, 'Inception', 'A thief who steals corporate secrets through dream-sharing.', 2010, 148, 9, 'English', CURRENT_TIMESTAMP);

INSERT INTO movies (id, title, description, release_year, duration_minutes, rating, language, created_at)
VALUES (2, 'The Dark Knight', 'Batman faces the Joker in Gotham.', 2008, 152, 10, 'English', CURRENT_TIMESTAMP);

INSERT INTO movies (id, title, description, release_year, duration_minutes, rating, language, created_at)
VALUES (3, 'Interstellar', 'A team travels through a wormhole in space.', 2014, 169, 9, 'English', CURRENT_TIMESTAMP);

INSERT INTO movie_genres (movie_id, genre_id) VALUES (1, 1);
INSERT INTO movie_genres (movie_id, genre_id) VALUES (1, 2);
INSERT INTO movie_genres (movie_id, genre_id) VALUES (2, 4);
INSERT INTO movie_genres (movie_id, genre_id) VALUES (2, 3);
INSERT INTO movie_genres (movie_id, genre_id) VALUES (3, 1);
INSERT INTO movie_genres (movie_id, genre_id) VALUES (3, 3);

INSERT INTO reviews (id, movie_id, reviewer_name, comment, score) VALUES (1, 1, 'Alice', 'Mind-blowing!', 10);
INSERT INTO reviews (id, movie_id, reviewer_name, comment, score) VALUES (2, 1, 'Bob', 'Loved the plot.', 9);
INSERT INTO reviews (id, movie_id, reviewer_name, comment, score) VALUES (3, 2, 'Carol', 'Heath Ledger is iconic.', 10);

ALTER TABLE genres ALTER COLUMN id RESTART WITH 5;
ALTER TABLE movies ALTER COLUMN id RESTART WITH 4;
ALTER TABLE reviews ALTER COLUMN id RESTART WITH 4;
