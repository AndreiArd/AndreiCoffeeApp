#  Andrei's Coffee App

[![Watch the Demo](https://img.shields.io/badge/YouTube-Watch_Video_Demo-FF0000?style=for-the-badge&logo=youtube)](https://youtu.be/KMpwGg6weqw)

A JavaFX desktop application designed to manage a modern coffee shop. 


The app has two distinct interfaces that are in sync:
a **Client Dashboard** for ordering and interacting with the shop,
and an **Admin Dashboard** for realtime management of the cofee orders, reviews and so on.

##  Key Features

* **Architecture:** Secure, separate workflows for Clients and Administrators using a centralized database.
* **Live Operations Management:** Orders placed by clients appear instantly in the Admin dashboard. The system uses an Observer pattern and database polling to ensure realtime updates without UI freezing.
* **Master-Detail Data Views:** Admins can select orders from a master table to view specific products, totals that are automatically calculated, and update the order status in realtime.
* **Loyalty System :** Includes a built-in game called "Coffee Snake". High scores grant loyalty points, which clients can apply as discounts during checkout.
* **Live Customer Reviews:** Clients can leave ratings and feedback that immediately show up on the Admin's dashboard.
* **Interactive background animation** All the windows have a background animation with random particles that continuously move on the screen and react to the cursor clicks.

## Technologies & Patterns

* **Java 17+**
* **JavaFX** (FXML & CSS for styling)
* **PostgreSQL** (Relational Database)
* **JDBC** (Custom Repository Pattern)
* **Design Patterns:** MVC (Model-View-Controller), Observer Pattern, DTOs (Data Transfer Objects) for optimized SQL Joins

##  Setup & Installation

### 1. Database Configuration
1. Open pgAdmin and create a new database named `andreis_coffee_db`.
2. In the project folder `src/main/resources/`, locate the file `database-example.properties`.
3. Rename this file to `database.properties` and update it with your local PostgreSQL credentials:
   ```properties
   db.url=jdbc:postgresql://localhost:5432/andreis_coffee_db
   db.user=postgres
   db.password=YOUR_PASSWORD_HERE


### 2. SQL initial query 

Run the following query in your database to create the required tables and relationships:
```sql
DROP TABLE IF EXISTS activity_log, order_products, orders, reviews, gameplays, products, users, categories CASCADE;

CREATE TABLE categories (
id SERIAL PRIMARY KEY,
name VARCHAR(100) NOT NULL,
description TEXT
);

CREATE TABLE users (
id SERIAL PRIMARY KEY,
username VARCHAR(50) UNIQUE NOT NULL,
password VARCHAR(255) NOT NULL,
role VARCHAR(20) NOT NULL CHECK (role IN ('CLIENT', 'ADMIN')),
highscore INT DEFAULT 0 CHECK (highscore >= 0),
loyalty_points_balance INT DEFAULT 0 CHECK (loyalty_points_balance >= 0),
created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE products (
id SERIAL PRIMARY KEY,
id_category INT REFERENCES categories(id) ON DELETE SET NULL,
name VARCHAR(100) NOT NULL,
description TEXT,
price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
calories INT CHECK (calories >= 0),
quantity INT CHECK (quantity >= 0),
measure_unit VARCHAR(20),
stock INT DEFAULT 0 CHECK (stock >= 0),
image_url VARCHAR(255)
);

CREATE TABLE gameplays (
id SERIAL PRIMARY KEY,
game VARCHAR(50) NOT NULL,
points_earned INT DEFAULT 0 CHECK (points_earned >= 0),
id_user INT REFERENCES users(id) ON DELETE CASCADE,
game_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reviews (
id SERIAL PRIMARY KEY,
id_user INT REFERENCES users(id) ON DELETE CASCADE,
stars INT CHECK (stars >= 1 AND stars <= 5),
message TEXT
);

CREATE TABLE orders (
id SERIAL PRIMARY KEY,
id_user INT REFERENCES users(id) ON DELETE CASCADE,
additional_details TEXT,
points_used INT DEFAULT 0 CHECK (points_used >= 0),
order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
status VARCHAR(30) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'PREPARING', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE order_products (
id SERIAL PRIMARY KEY,
id_order INT REFERENCES orders(id) ON DELETE CASCADE,
id_product INT REFERENCES products(id) ON DELETE RESTRICT,
quantity INT NOT NULL CHECK (quantity > 0),
purchase_price DECIMAL(10, 2) NOT NULL CHECK (purchase_price >= 0)
);

CREATE TABLE activity_log (
id SERIAL PRIMARY KEY,
event_type VARCHAR(100) NOT NULL,
message TEXT NOT NULL,
entity_id INTEGER NOT NULL,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- the first Admin account
-- username: admin@coffee.ro
-- password: FirstAdmin2026 (the password is hashed )

INSERT INTO users (username, password, role)
VALUES ('admin@coffee.ro', 'f645e22dcf5e017c173730913e3cf60468499575ebfe824c204daa360528b91c', 'ADMIN');
```
### 3. Run the app 

Launch the application by running the `Launcher.java` file.
* **Testing as a Client:** Simply register a new account from the login screen.
* **Testing as an Admin:** Use the default administrator account provided in the initial database setup:
    * **Username:** `admin@coffee.ro`
    * **Password:** `FirstAdmin2026`
      *(Once logged in, this Admin can create more administrator accounts from the dashboard).*

