SET NAMES utf8mb4;
CREATE TABLE shelves(id INT PRIMARY KEY, label VARCHAR(32) NOT NULL);
CREATE TABLE books(id INT PRIMARY KEY,shelf INT NOT NULL,title VARCHAR(64) NOT NULL,available INT NOT NULL,FOREIGN KEY(shelf) REFERENCES shelves(id));
INSERT INTO shelves VALUES (1,'自然'),(2,'工程');
INSERT INTO books VALUES (1,1,'山间植物图谱',3),(2,2,'桥梁手记',5),(3,1,'夜航星图',2);
