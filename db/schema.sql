-- Library System
-- banco: library_data

CREATE TABLE Books (
    Id            BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    Isbn          VARCHAR(30) UNIQUE,
    Title         VARCHAR(255),
    Author        VARCHAR(255),
    Publisher     VARCHAR(255),
    ReleaseDate   DATE,
    RecommendAge  TINYINT,
    BookGenre     VARCHAR(255),
    BookStatus    VARCHAR(255),
    BookQuantity  TINYINT
);

CREATE TABLE Users (
    Id          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    Name        VARCHAR(255),
    Birthday    DATE,
    Email       VARCHAR(255) UNIQUE NOT NULL,
    Password    VARCHAR(255) NOT NULL,
    UserStatus  VARCHAR(255),
    UserLevel   VARCHAR(255)
);

CREATE TABLE RentOrders (
    Id            BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    UserId        BIGINT UNSIGNED NOT NULL,
    BookId        BIGINT UNSIGNED NOT NULL,
    StartRent     DATE,
    Deadline      DATE,
    BookQuantity  TINYINT UNSIGNED,
    RentalStatus  VARCHAR(255),
    Price         DECIMAL(10,2),
    FOREIGN KEY (UserId) REFERENCES Users(Id),
    FOREIGN KEY (BookId) REFERENCES Books(Id)
);
