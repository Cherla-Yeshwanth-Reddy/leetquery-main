package com.leetquery.services

import com.leetquery.models.QueryType
import com.leetquery.models.Scenario
import com.leetquery.models.TutorialStage

object TutorialService {
    
    val scenarios = listOf(
        // Scenario 1: Hospital Database
        Scenario(
            id = "hospital_db",
            name = "Hospital Management",
            description = "Learn SQL by managing patients, doctors, appointments, and medical records in a hospital system.",
            schemaInfo = """
                Tables:
                • patients (id INT, name TEXT, age INT, diagnosis TEXT)
                • doctors (id INT, name TEXT, specialty TEXT, department_id INT)
                • appointments (id INT, patient_id INT, doctor_id INT, date TEXT)
            """.trimIndent(),
            stages = createHospitalStages()
        ),
        
        // Scenario 2: Employee Database
        Scenario(
            id = "employee_db",
            name = "Employee Management",
            description = "Practice SQL with an HR system managing employees, departments, salaries, and projects.",
            schemaInfo = """
                Tables:
                • employees (id INT, name TEXT, position TEXT, salary REAL, department_id INT)
                • departments (id INT, name TEXT, location TEXT, budget REAL)
                • projects (id INT, name TEXT, deadline TEXT, employee_id INT)
            """.trimIndent(),
            stages = createEmployeeStages()
        ),
        
        // Scenario 3: E-commerce Database
        Scenario(
            id = "ecommerce_db",
            name = "E-commerce Platform",
            description = "Master SQL by managing products, customers, orders, and inventory for an online store.",
            schemaInfo = """
                Tables:
                • products (id INT, name TEXT, price REAL, stock INT, category_id INT)
                • customers (id INT, name TEXT, email TEXT, city TEXT)
                • orders (id INT, customer_id INT, product_id INT, quantity INT, total REAL)
            """.trimIndent(),
            stages = createEcommerceStages()
        ),
        
        // Scenario 4: Library Database
        Scenario(
            id = "library_db",
            name = "Library System",
            description = "Learn SQL by managing books, members, borrowing records, and library operations.",
            schemaInfo = """
                Tables:
                • books (id INT, title TEXT, author TEXT, isbn TEXT, available INT)
                • members (id INT, name TEXT, email TEXT, join_date TEXT)
                • borrowings (id INT, book_id INT, member_id INT, borrow_date TEXT, return_date TEXT)
            """.trimIndent(),
            stages = createLibraryStages()
        ),
        
        // Scenario 5: Banking Database
        Scenario(
            id = "banking_db",
            name = "Banking System",
            description = "Practice SQL with accounts, transactions, customers, and financial operations.",
            schemaInfo = """
                Tables:
                • accounts (id INT, account_number TEXT, customer_id INT, balance REAL, type TEXT)
                • customers (id INT, name TEXT, phone TEXT, address TEXT)
                • transactions (id INT, account_id INT, amount REAL, type TEXT, date TEXT)
            """.trimIndent(),
            stages = createBankingStages()
        ),
        
        // Scenario 6: Restaurant Database
        Scenario(
            id = "restaurant_db",
            name = "Restaurant Management",
            description = "Master SQL by managing menu items, orders, customers, and restaurant operations.",
            schemaInfo = """
                Tables:
                • menu_items (id INT, name TEXT, price REAL, category TEXT, available INT)
                • customers (id INT, name TEXT, phone TEXT, loyalty_points INT)
                • orders (id INT, customer_id INT, item_id INT, quantity INT, total REAL, date TEXT)
            """.trimIndent(),
            stages = createRestaurantStages()
        ),
        
        // Scenario 7: Fitness Center Database
        Scenario(
            id = "fitness_db",
            name = "Fitness Center",
            description = "Learn SQL by managing members, trainers, classes, and fitness center operations.",
            schemaInfo = """
                Tables:
                • members (id INT, name TEXT, membership_type TEXT, join_date TEXT, expiry_date TEXT)
                • trainers (id INT, name TEXT, specialty TEXT, hourly_rate REAL)
                • classes (id INT, name TEXT, trainer_id INT, schedule TEXT, capacity INT)
            """.trimIndent(),
            stages = createFitnessStages()
        )
    )
    
    // Helper functions to create stages for each scenario
    
    private fun createHospitalStages() = listOf(
        TutorialStage(1, "View All Patients", "Select all records from 'patients' table.", "", "SELECT * FROM patients;", QueryType.SELECT, null, "π[*](patients)", "Use SELECT * FROM patients;"),
        TutorialStage(2, "Patient Names", "Select only patient names.", "", "SELECT name FROM patients;", QueryType.SELECT, null, "π[name](patients)", "Select the 'name' column."),
        TutorialStage(3, "Find Patient", "Find patient with ID 5.", "", "SELECT * FROM patients WHERE id = 5;", QueryType.SELECT, null, "σ[id=5](patients)", "Use WHERE id = 5"),
        TutorialStage(4, "Name and Diagnosis", "Select name and diagnosis columns.", "", "SELECT name, diagnosis FROM patients;", QueryType.SELECT, null, "π[name, diagnosis](patients)", "List both columns separated by comma."),
        TutorialStage(5, "Sort by Age", "Select all patients ordered by age ascending.", "", "SELECT * FROM patients ORDER BY age ASC;", QueryType.SELECT, null, "τ[age ASC](patients)", "Use ORDER BY age ASC"),
        TutorialStage(6, "Create Nurses Table", "Create 'nurses' table with id (INT), name (TEXT), shift (TEXT).", "", "CREATE TABLE nurses (id INT, name TEXT, shift TEXT);", QueryType.CREATE, null, null, "Use CREATE TABLE syntax."),
        TutorialStage(7, "Add New Patient", "Insert patient: id=20, name='John', age=45, diagnosis='Flu'", "", "INSERT INTO patients (id, name, age, diagnosis) VALUES (20, 'John', 45, 'Flu');", QueryType.INSERT, null, null, "Use INSERT INTO with VALUES."),
        TutorialStage(8, "Update Diagnosis", "Update diagnosis to 'Recovered' for patient id=20.", "", "UPDATE patients SET diagnosis = 'Recovered' WHERE id = 20;", QueryType.UPDATE, null, null, "Use UPDATE SET WHERE."),
        TutorialStage(9, "Doctor Appointments", "Select patient names with their doctor names using JOIN.", "", "SELECT patients.name, doctors.name FROM appointments JOIN patients ON appointments.patient_id = patients.id JOIN doctors ON appointments.doctor_id = doctors.id;", QueryType.SELECT, null, null, "Join appointments with patients and doctors."),
        TutorialStage(10, "Average Age", "Calculate average age of patients.", "", "SELECT AVG(age) FROM patients;", QueryType.SELECT, null, "γ[AVG(age)](patients)", "Use AVG(age) function."),
        TutorialStage(11, "Patients per Diagnosis", "Count patients for each diagnosis.", "", "SELECT diagnosis, COUNT(*) FROM patients GROUP BY diagnosis;", QueryType.SELECT, null, "γ[diagnosis; COUNT(*)](patients)", "GROUP BY diagnosis with COUNT."),
        TutorialStage(12, "Remove Patient", "Delete patient with id=20.", "", "DELETE FROM patients WHERE id = 20;", QueryType.DELETE, null, null, "Use DELETE FROM WHERE.")
    )
    
    private fun createEmployeeStages() = listOf(
        TutorialStage(1, "All Employees", "Select all from 'employees' table.", "", "SELECT * FROM employees;", QueryType.SELECT, null, "π[*](employees)", "SELECT * FROM employees;"),
        TutorialStage(2, "Employee Names", "Select only employee names.", "", "SELECT name FROM employees;", QueryType.SELECT, null, "π[name](employees)", "Select 'name' column."),
        TutorialStage(3, "Find Employee", "Find employee with ID 3.", "", "SELECT * FROM employees WHERE id = 3;", QueryType.SELECT, null, "σ[id=3](employees)", "WHERE id = 3"),
        TutorialStage(4, "Name and Position", "Select name and position columns.", "", "SELECT name, position FROM employees;", QueryType.SELECT, null, "π[name, position](employees)", "List both columns."),
        TutorialStage(5, "Sort by Salary", "Select all employees ordered by salary descending.", "", "SELECT * FROM employees ORDER BY salary DESC;", QueryType.SELECT, null, "τ[salary DESC](employees)", "ORDER BY salary DESC"),
        TutorialStage(6, "Create Benefits Table", "Create 'benefits' with id (INT), employee_id (INT), type (TEXT).", "", "CREATE TABLE benefits (id INT, employee_id INT, type TEXT);", QueryType.CREATE, null, null, "CREATE TABLE syntax."),
        TutorialStage(7, "Hire Employee", "Insert: id=50, name='Sarah', position='Manager', salary=75000, department_id=2", "", "INSERT INTO employees (id, name, position, salary, department_id) VALUES (50, 'Sarah', 'Manager', 75000, 2);", QueryType.INSERT, null, null, "INSERT INTO with VALUES."),
        TutorialStage(8, "Salary Raise", "Update salary to 80000 for employee id=50.", "", "UPDATE employees SET salary = 80000 WHERE id = 50;", QueryType.UPDATE, null, null, "UPDATE SET WHERE."),
        TutorialStage(9, "Employee Departments", "Select employee names with department names using JOIN.", "", "SELECT employees.name, departments.name FROM employees JOIN departments ON employees.department_id = departments.id;", QueryType.SELECT, null, null, "JOIN employees and departments."),
        TutorialStage(10, "Average Salary", "Calculate average salary.", "", "SELECT AVG(salary) FROM employees;", QueryType.SELECT, null, "γ[AVG(salary)](employees)", "AVG(salary) function."),
        TutorialStage(11, "Employees per Department", "Count employees in each department.", "", "SELECT department_id, COUNT(*) FROM employees GROUP BY department_id;", QueryType.SELECT, null, "γ[department_id; COUNT(*)](employees)", "GROUP BY department_id."),
        TutorialStage(12, "Terminate Employee", "Delete employee with id=50.", "", "DELETE FROM employees WHERE id = 50;", QueryType.DELETE, null, null, "DELETE FROM WHERE.")
    )
    
    private fun createEcommerceStages() = listOf(
        TutorialStage(1, "All Products", "Select all from 'products' table.", "", "SELECT * FROM products;", QueryType.SELECT, null, "π[*](products)", "SELECT * FROM products;"),
        TutorialStage(2, "Product Names", "Select only product names.", "", "SELECT name FROM products;", QueryType.SELECT, null, "π[name](products)", "Select 'name' column."),
        TutorialStage(3, "Find Product", "Find product with ID 7.", "", "SELECT * FROM products WHERE id = 7;", QueryType.SELECT, null, "σ[id=7](products)", "WHERE id = 7"),
        TutorialStage(4, "Name and Price", "Select name and price columns.", "", "SELECT name, price FROM products;", QueryType.SELECT, null, "π[name, price](products)", "List both columns."),
        TutorialStage(5, "Sort by Price", "Select all products ordered by price ascending.", "", "SELECT * FROM products ORDER BY price ASC;", QueryType.SELECT, null, "τ[price ASC](products)", "ORDER BY price ASC"),
        TutorialStage(6, "Create Reviews Table", "Create 'reviews' with id (INT), product_id (INT), rating (INT), comment (TEXT).", "", "CREATE TABLE reviews (id INT, product_id INT, rating INT, comment TEXT);", QueryType.CREATE, null, null, "CREATE TABLE syntax."),
        TutorialStage(7, "Add Product", "Insert: id=100, name='Laptop', price=999.99, stock=50, category_id=1", "", "INSERT INTO products (id, name, price, stock, category_id) VALUES (100, 'Laptop', 999.99, 50, 1);", QueryType.INSERT, null, null, "INSERT INTO with VALUES."),
        TutorialStage(8, "Update Stock", "Update stock to 45 for product id=100.", "", "UPDATE products SET stock = 45 WHERE id = 100;", QueryType.UPDATE, null, null, "UPDATE SET WHERE."),
        TutorialStage(9, "Customer Orders", "Select customer names with product names from orders using JOIN.", "", "SELECT customers.name, products.name FROM orders JOIN customers ON orders.customer_id = customers.id JOIN products ON orders.product_id = products.id;", QueryType.SELECT, null, null, "JOIN orders, customers, products."),
        TutorialStage(10, "Average Price", "Calculate average product price.", "", "SELECT AVG(price) FROM products;", QueryType.SELECT, null, "γ[AVG(price)](products)", "AVG(price) function."),
        TutorialStage(11, "Products per Category", "Count products in each category.", "", "SELECT category_id, COUNT(*) FROM products GROUP BY category_id;", QueryType.SELECT, null, "γ[category_id; COUNT(*)](products)", "GROUP BY category_id."),
        TutorialStage(12, "Remove Product", "Delete product with id=100.", "", "DELETE FROM products WHERE id = 100;", QueryType.DELETE, null, null, "DELETE FROM WHERE.")
    )
    
    private fun createLibraryStages() = listOf(
        TutorialStage(1, "All Books", "Select all from 'books' table.", "", "SELECT * FROM books;", QueryType.SELECT, null, "π[*](books)", "SELECT * FROM books;"),
        TutorialStage(2, "Book Titles", "Select only book titles.", "", "SELECT title FROM books;", QueryType.SELECT, null, "π[title](books)", "Select 'title' column."),
        TutorialStage(3, "Find Book", "Find book with ID 12.", "", "SELECT * FROM books WHERE id = 12;", QueryType.SELECT, null, "σ[id=12](books)", "WHERE id = 12"),
        TutorialStage(4, "Title and Author", "Select title and author columns.", "", "SELECT title, author FROM books;", QueryType.SELECT, null, "π[title, author](books)", "List both columns."),
        TutorialStage(5, "Sort by Title", "Select all books ordered by title alphabetically.", "", "SELECT * FROM books ORDER BY title ASC;", QueryType.SELECT, null, "τ[title ASC](books)", "ORDER BY title ASC"),
        TutorialStage(6, "Create Fines Table", "Create 'fines' with id (INT), member_id (INT), amount (REAL), paid (INT).", "", "CREATE TABLE fines (id INT, member_id INT, amount REAL, paid INT);", QueryType.CREATE, null, null, "CREATE TABLE syntax."),
        TutorialStage(7, "Add Book", "Insert: id=200, title='SQL Mastery', author='John Doe', isbn='123-456', available=1", "", "INSERT INTO books (id, title, author, isbn, available) VALUES (200, 'SQL Mastery', 'John Doe', '123-456', 1);", QueryType.INSERT, null, null, "INSERT INTO with VALUES."),
        TutorialStage(8, "Mark Unavailable", "Update available to 0 for book id=200.", "", "UPDATE books SET available = 0 WHERE id = 200;", QueryType.UPDATE, null, null, "UPDATE SET WHERE."),
        TutorialStage(9, "Member Borrowings", "Select member names with book titles from borrowings using JOIN.", "", "SELECT members.name, books.title FROM borrowings JOIN members ON borrowings.member_id = members.id JOIN books ON borrowings.book_id = books.id;", QueryType.SELECT, null, null, "JOIN borrowings, members, books."),
        TutorialStage(10, "Available Books", "Count how many books are available.", "", "SELECT COUNT(*) FROM books WHERE available = 1;", QueryType.SELECT, null, "σ[available=1](books)", "COUNT with WHERE available = 1."),
        TutorialStage(11, "Books per Author", "Count books for each author.", "", "SELECT author, COUNT(*) FROM books GROUP BY author;", QueryType.SELECT, null, "γ[author; COUNT(*)](books)", "GROUP BY author."),
        TutorialStage(12, "Remove Book", "Delete book with id=200.", "", "DELETE FROM books WHERE id = 200;", QueryType.DELETE, null, null, "DELETE FROM WHERE.")
    )
    
    private fun createBankingStages() = listOf(
        TutorialStage(1, "All Accounts", "Select all from 'accounts' table.", "", "SELECT * FROM accounts;", QueryType.SELECT, null, "π[*](accounts)", "SELECT * FROM accounts;"),
        TutorialStage(2, "Account Numbers", "Select only account numbers.", "", "SELECT account_number FROM accounts;", QueryType.SELECT, null, "π[account_number](accounts)", "Select 'account_number' column."),
        TutorialStage(3, "Find Account", "Find account with ID 8.", "", "SELECT * FROM accounts WHERE id = 8;", QueryType.SELECT, null, "σ[id=8](accounts)", "WHERE id = 8"),
        TutorialStage(4, "Number and Balance", "Select account_number and balance columns.", "", "SELECT account_number, balance FROM accounts;", QueryType.SELECT, null, "π[account_number, balance](accounts)", "List both columns."),
        TutorialStage(5, "Sort by Balance", "Select all accounts ordered by balance descending.", "", "SELECT * FROM accounts ORDER BY balance DESC;", QueryType.SELECT, null, "τ[balance DESC](accounts)", "ORDER BY balance DESC"),
        TutorialStage(6, "Create Loans Table", "Create 'loans' with id (INT), customer_id (INT), amount (REAL), interest_rate (REAL).", "", "CREATE TABLE loans (id INT, customer_id INT, amount REAL, interest_rate REAL);", QueryType.CREATE, null, null, "CREATE TABLE syntax."),
        TutorialStage(7, "Open Account", "Insert: id=300, account_number='ACC123', customer_id=5, balance=5000, type='Savings'", "", "INSERT INTO accounts (id, account_number, customer_id, balance, type) VALUES (300, 'ACC123', 5, 5000, 'Savings');", QueryType.INSERT, null, null, "INSERT INTO with VALUES."),
        TutorialStage(8, "Update Balance", "Update balance to 5500 for account id=300.", "", "UPDATE accounts SET balance = 5500 WHERE id = 300;", QueryType.UPDATE, null, null, "UPDATE SET WHERE."),
        TutorialStage(9, "Customer Accounts", "Select customer names with account numbers using JOIN.", "", "SELECT customers.name, accounts.account_number FROM accounts JOIN customers ON accounts.customer_id = customers.id;", QueryType.SELECT, null, null, "JOIN accounts and customers."),
        TutorialStage(10, "Total Balance", "Calculate sum of all account balances.", "", "SELECT SUM(balance) FROM accounts;", QueryType.SELECT, null, "γ[SUM(balance)](accounts)", "SUM(balance) function."),
        TutorialStage(11, "Accounts per Type", "Count accounts for each type.", "", "SELECT type, COUNT(*) FROM accounts GROUP BY type;", QueryType.SELECT, null, "γ[type; COUNT(*)](accounts)", "GROUP BY type."),
        TutorialStage(12, "Close Account", "Delete account with id=300.", "", "DELETE FROM accounts WHERE id = 300;", QueryType.DELETE, null, null, "DELETE FROM WHERE.")
    )
    
    private fun createRestaurantStages() = listOf(
        TutorialStage(1, "All Menu Items", "Select all from 'menu_items' table.", "", "SELECT * FROM menu_items;", QueryType.SELECT, null, "π[*](menu_items)", "SELECT * FROM menu_items;"),
        TutorialStage(2, "Item Names", "Select only menu item names.", "", "SELECT name FROM menu_items;", QueryType.SELECT, null, "π[name](menu_items)", "Select 'name' column."),
        TutorialStage(3, "Find Item", "Find menu item with ID 15.", "", "SELECT * FROM menu_items WHERE id = 15;", QueryType.SELECT, null, "σ[id=15](menu_items)", "WHERE id = 15"),
        TutorialStage(4, "Name and Price", "Select name and price columns.", "", "SELECT name, price FROM menu_items;", QueryType.SELECT, null, "π[name, price](menu_items)", "List both columns."),
        TutorialStage(5, "Sort by Price", "Select all items ordered by price ascending.", "", "SELECT * FROM menu_items ORDER BY price ASC;", QueryType.SELECT, null, "τ[price ASC](menu_items)", "ORDER BY price ASC"),
        TutorialStage(6, "Create Tables Table", "Create 'tables' with id (INT), number (INT), capacity (INT), status (TEXT).", "", "CREATE TABLE tables (id INT, number INT, capacity INT, status TEXT);", QueryType.CREATE, null, null, "CREATE TABLE syntax."),
        TutorialStage(7, "Add Menu Item", "Insert: id=400, name='Pizza', price=12.99, category='Main', available=1", "", "INSERT INTO menu_items (id, name, price, category, available) VALUES (400, 'Pizza', 12.99, 'Main', 1);", QueryType.INSERT, null, null, "INSERT INTO with VALUES."),
        TutorialStage(8, "Update Price", "Update price to 13.99 for item id=400.", "", "UPDATE menu_items SET price = 13.99 WHERE id = 400;", QueryType.UPDATE, null, null, "UPDATE SET WHERE."),
        TutorialStage(9, "Customer Orders", "Select customer names with item names from orders using JOIN.", "", "SELECT customers.name, menu_items.name FROM orders JOIN customers ON orders.customer_id = customers.id JOIN menu_items ON orders.item_id = menu_items.id;", QueryType.SELECT, null, null, "JOIN orders, customers, menu_items."),
        TutorialStage(10, "Average Price", "Calculate average menu item price.", "", "SELECT AVG(price) FROM menu_items;", QueryType.SELECT, null, "γ[AVG(price)](menu_items)", "AVG(price) function."),
        TutorialStage(11, "Items per Category", "Count items in each category.", "", "SELECT category, COUNT(*) FROM menu_items GROUP BY category;", QueryType.SELECT, null, "γ[category; COUNT(*)](menu_items)", "GROUP BY category."),
        TutorialStage(12, "Remove Item", "Delete menu item with id=400.", "", "DELETE FROM menu_items WHERE id = 400;", QueryType.DELETE, null, null, "DELETE FROM WHERE.")
    )
    
    private fun createFitnessStages() = listOf(
        TutorialStage(1, "All Members", "Select all from 'members' table.", "", "SELECT * FROM members;", QueryType.SELECT, null, "π[*](members)", "SELECT * FROM members;"),
        TutorialStage(2, "Member Names", "Select only member names.", "", "SELECT name FROM members;", QueryType.SELECT, null, "π[name](members)", "Select 'name' column."),
        TutorialStage(3, "Find Member", "Find member with ID 25.", "", "SELECT * FROM members WHERE id = 25;", QueryType.SELECT, null, "σ[id=25](members)", "WHERE id = 25"),
        TutorialStage(4, "Name and Type", "Select name and membership_type columns.", "", "SELECT name, membership_type FROM members;", QueryType.SELECT, null, "π[name, membership_type](members)", "List both columns."),
        TutorialStage(5, "Sort by Join Date", "Select all members ordered by join_date ascending.", "", "SELECT * FROM members ORDER BY join_date ASC;", QueryType.SELECT, null, "τ[join_date ASC](members)", "ORDER BY join_date ASC"),
        TutorialStage(6, "Create Equipment Table", "Create 'equipment' with id (INT), name (TEXT), quantity (INT), condition (TEXT).", "", "CREATE TABLE equipment (id INT, name TEXT, quantity INT, condition TEXT);", QueryType.CREATE, null, null, "CREATE TABLE syntax."),
        TutorialStage(7, "Add Member", "Insert: id=500, name='Mike', membership_type='Premium', join_date='2024-01-01', expiry_date='2025-01-01'", "", "INSERT INTO members (id, name, membership_type, join_date, expiry_date) VALUES (500, 'Mike', 'Premium', '2024-01-01', '2025-01-01');", QueryType.INSERT, null, null, "INSERT INTO with VALUES."),
        TutorialStage(8, "Update Membership", "Update membership_type to 'VIP' for member id=500.", "", "UPDATE members SET membership_type = 'VIP' WHERE id = 500;", QueryType.UPDATE, null, null, "UPDATE SET WHERE."),
        TutorialStage(9, "Class Trainers", "Select class names with trainer names using JOIN.", "", "SELECT classes.name, trainers.name FROM classes JOIN trainers ON classes.trainer_id = trainers.id;", QueryType.SELECT, null, null, "JOIN classes and trainers."),
        TutorialStage(10, "Average Rate", "Calculate average hourly rate of trainers.", "", "SELECT AVG(hourly_rate) FROM trainers;", QueryType.SELECT, null, "γ[AVG(hourly_rate)](trainers)", "AVG(hourly_rate) function."),
        TutorialStage(11, "Members per Type", "Count members for each membership type.", "", "SELECT membership_type, COUNT(*) FROM members GROUP BY membership_type;", QueryType.SELECT, null, "γ[membership_type; COUNT(*)](members)", "GROUP BY membership_type."),
        TutorialStage(12, "Remove Member", "Delete member with id=500.", "", "DELETE FROM members WHERE id = 500;", QueryType.DELETE, null, null, "DELETE FROM WHERE.")
    )
    
    // In-memory progress tracking (will be replaced with Supabase in Phase 5)
    private var currentStageIndex = 0
    
    fun getCurrentStage(): TutorialStage = scenarios[0].stages[currentStageIndex]
    
    fun markStageComplete(stageId: Int) {
        if (stageId == scenarios[0].stages[currentStageIndex].id) {
            if (currentStageIndex < scenarios[0].stages.size - 1) {
                currentStageIndex++
            }
        }
    }
    
    fun resetProgress() {
        currentStageIndex = 0
    }
    
    fun getProgress(): Pair<Int, Int> {
        return Pair(currentStageIndex + 1, scenarios[0].stages.size)
    }
}
