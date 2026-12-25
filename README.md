# LifeLink Blood Bank (console application)

Java console application with a MySQL database. Customers register, donate blood and request blood; administrators approve, reject and report.
Data structures written by hand: Linked List, BST, Queue and Stack.

## Requirements
- JDK 17 or newer
- MySQL 8 (or MariaDB) running on `localhost:3306`
- MySQL Connector/J (included in `lib/`)

## Setup
1. Create the database: `CREATE DATABASE IF NOT EXISTS lifelink;` (or run `database.sql`).
2. Copy `config.properties.example` to `config.properties` and fill in your MySQL user, password and an `admin.key` of your choice.
3. Compile: `compile.bat` (Windows) or `./compile.sh` (Linux/macOS).
4. Run: `run.bat` or `./run.sh`.

The tables are created automatically on first start. Accounts created with the old plain-text version will not work; register again.

## Using the application
- **Customer:** register, log in, donate blood, request blood, search available blood, view own requests, accept or reject an offer.
- **Admin:** register with the admin key, log in, view inventory and requests, process the next request (first come, first served), search, view activity history, view the summary report.

## Request statuses
`PENDING` -> `APPROVED` (donation) | `OFFERED` -> `FULFILLED` or `CANCELLED` (blood request) | `REJECTED`

## Security notes
- Never commit `config.properties`.
- Use a dedicated MySQL user instead of `root` where possible.
