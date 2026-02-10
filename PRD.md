## **Product Requirements Document — LeetQuery**

### **1. Product Overview**

**LeetQuery** is an interactive SQL learning platform where users practice **real SQL queries** on a live database instead of solving MCQs or static puzzles.

The system uses:

* **Supabase (PostgreSQL)** as a **metadata engine** to store scenarios, steps, questions, and progress.
* A **Spring Boot service** that reads this metadata and dynamically creates a **real MySQL lab database** where user queries are executed and validated.

Users learn SQL through **guided tutorials** and then test their knowledge in **LeetCode-style problems**.

---

### **2. Problem Statement**

Most SQL learning platforms:

* Use MCQs or fake consoles
* Do not teach debugging real SQL errors
* Do not provide scenario-based learning
* Do not track realistic SQL practice

LeetQuery solves this by providing a **real SQL lab environment** with structured learning and practical problem solving.

---

### **3. Target Users**

* Students learning DBMS / SQL
* Placement preparation candidates
* Beginners in backend development
* Anyone who wants hands-on SQL practice

---

### **4. Core Features (MVP)**

#### **A. Tutorial Mode (Scenario Based Learning)**

Users learn SQL through real-world scenarios like:

* Student
* Employee
* Hospital
* Library
* etc.

Each scenario follows a strict flow:

> CREATE → INSERT → SELECT → UPDATE → DELETE → DROP

* Step-by-step guided questions
* Proper hints (enough to think, not full answers)
* Clear SQL outputs and understandable error messages
* Relational algebra mapping after solving

---

#### **B. Problems Mode (LeetCode Style)**

* Standalone SQL problems
* Separate from tutorial scenarios
* 6–7 queries per problem set
* Minimal hints
* Difficulty levels: Easy / Medium / Hard
* Progress tracking like LeetCode

---

#### **C. Real SQL Execution**

* User queries run on a **real MySQL lab database**
* Database is rebuilt dynamically based on metadata
* No simulations, no fake console

---

#### **D. Dynamic Naming Practice**

Tutorials intentionally change table names across scenarios (e.g., `student`, `std_table`, `emp_data`) so users learn adaptable SQL, not memorized queries.

---

### **5. Hints Philosophy**

* **Tutorial Mode**: Helpful hints to start thinking
* **Problems Mode**: Only for complex questions
* Encourage users to read and fix real SQL errors

---

### **6. Architecture**

| Component             | Role                                                    |
| --------------------- | ------------------------------------------------------- |
| Supabase (PostgreSQL) | Metadata engine (scenarios, steps, questions, progress) |
| Spring Boot           | Orchestrates lab creation and query validation          |
| MySQL                 | Real execution database for user queries                |

---

### **7. Non Goals**

* No MCQs
* No fake SQL console
* No spoon-feeding answers

---

### **8. Future Scope**

* Leaderboard
* Timed challenges
* More scenarios
* Interview mode
