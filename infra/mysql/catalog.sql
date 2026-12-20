CREATE TABLE shelves(id INT PRIMARY KEY, label VARCHAR(40) NOT NULL);
CREATE TABLE books(id INT PRIMARY KEY, title VARCHAR(80) NOT NULL, shelf INT NOT NULL, FOREIGN KEY(shelf) REFERENCES shelves(id));
INSERT INTO shelves VALUES (1,'自然'),(2,'工程');
INSERT INTO books VALUES (1,'森林与湖泊',1),(2,'夜航星图',1),(3,'桥梁手记',2);
