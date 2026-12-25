-- LifeLink database. The application also creates these tables automatically on start-up.
CREATE DATABASE IF NOT EXISTS lifelink;
USE lifelink;

CREATE TABLE IF NOT EXISTS Admins (
    adminId INT AUTO_INCREMENT PRIMARY KEY,
    adminName VARCHAR(100) NOT NULL,
    adminUsername VARCHAR(60) NOT NULL UNIQUE,
    adminPassword VARCHAR(255) NOT NULL          -- salted PBKDF2 hash (salt:hash)
);

CREATE TABLE IF NOT EXISTS Customers (
    custId INT AUTO_INCREMENT PRIMARY KEY,
    custName VARCHAR(100) NOT NULL,
    custCity VARCHAR(100) NOT NULL,
    custAge INT NOT NULL,
    custUsername VARCHAR(60) NOT NULL UNIQUE,
    custPassword VARCHAR(255) NOT NULL           -- salted PBKDF2 hash (salt:hash)
);

CREATE TABLE IF NOT EXISTS Requests (
    requestId INT AUTO_INCREMENT PRIMARY KEY,
    customerId INT NOT NULL,
    requestType VARCHAR(10) NOT NULL,            -- DONATION or BLOOD
    bloodGroup VARCHAR(3) NOT NULL,
    city VARCHAR(100) NOT NULL,
    units INT NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, OFFERED, FULFILLED, REJECTED, CANCELLED
    createdAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customerId) REFERENCES Customers(custId)
) AUTO_INCREMENT=1001;

CREATE TABLE IF NOT EXISTS Inventory (
    bloodGroup VARCHAR(3) NOT NULL,
    city VARCHAR(100) NOT NULL,
    units INT NOT NULL,
    PRIMARY KEY (bloodGroup, city)
);

CREATE TABLE IF NOT EXISTS ActivityLog (
    logId INT AUTO_INCREMENT PRIMARY KEY,
    message VARCHAR(255) NOT NULL,
    createdAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
