CREATE TABLE articles (
    id  INTEGER PRIMARY KEY AUTOINCREMENT,
    name    VARCHAR(255) NOT NULL,
    preview_image VARCHAR(255),
    full_image  VARCHAR(255),
    short_desc  VARCHAR(500),
    description  TEXT,
    date    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);