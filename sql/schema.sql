-- Projet Bibliothèque · script à exécuter dans la base « bibliotheque »
-- (pgAdmin : clic droit sur la base > Query Tool, coller ce script, puis Execute ou F5)

DROP TABLE IF EXISTS livre;

CREATE TABLE livre (
    id          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    isbn        VARCHAR(20)  NOT NULL UNIQUE,
    titre       VARCHAR(200) NOT NULL,
    auteur      VARCHAR(120) NOT NULL,
    annee       INTEGER      NOT NULL CHECK (annee BETWEEN 1450 AND 2100),
    disponible  BOOLEAN      NOT NULL DEFAULT TRUE
);

INSERT INTO livre (isbn, titre, auteur, annee, disponible) VALUES
    ('978-0132350884', 'Clean Code', 'Robert C. Martin', 2008, TRUE),
    ('978-0134685991', 'Effective Java', 'Joshua Bloch', 2018, TRUE),
    ('978-0201633610', 'Design Patterns', 'Gamma, Helm, Johnson, Vlissides', 1994, FALSE),
    ('978-1491910771', 'Head First Java', 'Kathy Sierra, Bert Bates', 2022, TRUE),
    ('978-2070612758', 'Le Petit Prince', 'Antoine de Saint-Exupéry', 1943, TRUE),
    ('978-2070360024', 'L''Étranger', 'Albert Camus', 1942, FALSE);

SELECT * FROM livre ORDER BY titre;
