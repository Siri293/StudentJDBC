# 🎓 Student Management System — JDBC Demo

A simple Java application that demonstrates how **JDBC (Java Database Connectivity)** works with MySQL database. Built for classroom demonstration purposes.

---

## 📸 Preview

```
┌─────────────────────────────────┐
│        Student JDBC             │
│  Name:  [_________________]     │
│  Roll:  [_________________]     │
│  Dept:  [_________________]     │
│                                 │
│ [Insert][View][Update][Delete]  │
│                                 │
│  Name | Roll | Dept             │
│  ─────────────────────          │
│  Alice | CS101 | CSE            │
└─────────────────────────────────┘
```

---

## 📌 What is JDBC?

**JDBC (Java Database Connectivity)** is a Java API that connects Java programs to databases like MySQL.

```
Java App  →  JDBC API  →  MySQL Driver  →  MySQL Database
```

---

## ⚙️ The 6-Step JDBC Workflow

| Step | Code |
|------|------|
| 1. Load Driver | `Class.forName("com.mysql.cj.jdbc.Driver")` |
| 2. Connect | `DriverManager.getConnection(URL, USER, PASS)` |
| 3. Prepare SQL | `con.prepareStatement(sql)` |
| 4. Execute | `ps.executeUpdate()` or `ps.executeQuery()` |
| 5. Process Result | `rs.next()` → `rs.getString()` |
| 6. Close | Auto-closed by `try-with-resources` |

---

## 🛠️ Prerequisites

| Tool | Version | Download |
|------|---------|----------|
| JDK  | 25 or above | [adoptium.net](https://adoptium.net) |
| MySQL | 8.0 | [mysql.com](https://mysql.com) |
| MySQL Connector/J | 9.6.0 | [dev.mysql.com](https://dev.mysql.com/downloads/connector/j/) |
| VS Code | Latest | [code.visualstudio.com](https://code.visualstudio.com) |

---

## 📁 Project Structure

```
StudentJDBC/
├── src/
│   └── StudentForm.java      ← Main Java source code
├── lib/
│   └── mysql-connector-j-9.6.0.jar  ← Download & place here
├── out/                      ← Compiled files go here
├── database_setup.sql        ← Run this in MySQL first
└── README.md
```

---

## 🚀 Setup & Run

### Step 1 — Database Setup
Open MySQL terminal and run:
```bash
mysql -u root -p < database_setup.sql
```
Or paste this manually in MySQL Workbench:
```sql
CREATE DATABASE IF NOT EXISTS school_db;
USE school_db;
CREATE TABLE IF NOT EXISTS students (
    id         INT          AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    rollno     VARCHAR(20)  NOT NULL UNIQUE,
    department VARCHAR(100) NOT NULL
);
```

### Step 2 — Download MySQL Connector JAR
- Go to: https://dev.mysql.com/downloads/connector/j/
- Select **Platform Independent** → Download **ZIP**
- Extract and copy `mysql-connector-j-9.6.0.jar` into `lib/` folder

### Step 3 — Update Your Password
Open `src/StudentForm.java` and update line:
```java
final String P = "your_password";  // ← change this
```

### Step 4 — Compile
```powershell
javac -cp "lib\mysql-connector-j-9.6.0.jar" -d out src\StudentForm.java
```

### Step 5 — Run
```powershell
# Windows
java -cp "out;lib\mysql-connector-j-9.6.0.jar" StudentForm

# Mac / Linux
java -cp "out:lib/mysql-connector-j-9.6.0.jar" StudentForm
```

---

## 💡 How to Use the App

| Button | What to fill | What it does |
|--------|-------------|--------------|
| **Insert** | Name + Roll + Dept | Adds new student |
| **View** | Nothing needed | Shows all students |
| **Update** | Roll + new Name/Dept | Updates that record |
| **Delete** | Roll No only | Deletes that record |

---

## 🧠 Key Concepts Demonstrated

- ✅ JDBC 6-step workflow
- ✅ PreparedStatement (prevents SQL Injection)
- ✅ ResultSet processing
- ✅ try-with-resources (auto close connection)
- ✅ All 4 CRUD operations (Insert, View, Update, Delete)
- ✅ Java Swing GUI

---

## 👩‍💻 Author

**M. Siri Chandana**  
GitHub: [@Siri293](https://github.com/Siri293)

---

## 📝 License
This project is open source and free to use for educational purposes.
