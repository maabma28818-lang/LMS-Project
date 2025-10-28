# 📚 ShelfWise – Library Management System

> A simple, elegant, and standalone library management web application built using **Java**, **HTML**, **CSS**, **JavaScript**, and **MySQL (JDBC)**.  
> Designed for managing books, borrower records, and administrative operations efficiently — all without complex frameworks like Tomcat.

---

## 👨‍💻 Developer  
**Md. Abdullah Mahmood**  
**Ratan Tata Maharashtra State Skills University**

---

## 🏫 Project Overview  

**ShelfWise** is a lightweight and beginner-friendly **Java + MySQL-based Library Management System**.  
It allows the admin to manage books, record borrowers, and maintain library data seamlessly through a clean, modern web interface.

The project uses Java’s built-in HTTP server (`com.sun.net.httpserver`) instead of Apache Tomcat or other frameworks, keeping it simple and easy to set up for academic or small-scale use.

---

## ✨ Key Features  

- 🗂️ **Book Management** — Add, update, or delete books from the library database  
- 👥 **Borrower Management** — Record and manage book borrowings (borrower name, book, date, copies)  
- 🧾 **About Section** — Includes project and college information  
- 💾 **MySQL Database Integration** via JDBC  
- ⚙️ **Standalone Java Web Server** — No Tomcat required  
- 🎨 **Responsive Modern UI** — Built using HTML, CSS, and JavaScript  

---

## 🏗️ Technologies Used  

| Layer | Technology |
|-------|-------------|
| Frontend | HTML, CSS, JavaScript |
| Backend | Java (JDK 24) |
| Database | MySQL |
| Connectivity | JDBC |
| Server | Java’s built-in `HttpServer` (no external frameworks) |

---

## 🗃️ Database Structure  

**Database Name:** `shelfwise_db`

**Tables:**
- `books` — stores book information (title, author, genre, year, quantity, available)
- `borrow_records` — stores borrower details (borrower name, book id, date/time, copies)
- `users` — stores admin credentials (for login)

---

## ⚙️ How to Run the Project  

### 1️⃣ Prerequisites
- JDK 24 or later installed  
- MySQL installed and running  
- VS Code or any preferred IDE  

### 2️⃣ Import Database
1. Open MySQL Workbench  
2. Run the following command:
   ```bash
   mysql -u root -p < shelfwise.sql
