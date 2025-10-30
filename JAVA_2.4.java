import java.sql.*;
import java.util.*;

public class Main {

// Database connection details
private static final String URL = "jdbc:mysql://localhost:3306/testdb";
private static final String USER = "root";
private static final String PASSWORD = "root";

// ---------- PART (a): Fetch Employee Data ----------
public static void fetchEmployees() {
System.out.println("\n=== Employee Table Data ===");
try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
Statement stmt = con.createStatement();
ResultSet rs = stmt.executeQuery("SELECT * FROM Employee")) {

while (rs.next()) {
int id = rs.getInt("EmpID");
String name = rs.getString("Name");
double salary = rs.getDouble("Salary");
System.out.println("EmpID: " + id + ", Name: " + name + ", Salary: " + salary);
}

} catch (Exception e) {
System.out.println("Error fetching employees: " + e.getMessage());
}
}

// ---------- PART (b): CRUD on Product Table ----------
public static void productMenu() {
Scanner sc = new Scanner(System.in);
try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
con.setAutoCommit(false);
int choice;

do {
System.out.println("\n=== Product CRUD Menu ===");
System.out.println("1. Insert Product");
System.out.println("2. View Products");
System.out.println("3. Update Product");
System.out.println("4. Delete Product");
System.out.println("0. Exit");
System.out.print("Enter choice: ");
choice = sc.nextInt();
sc.nextLine();

switch (choice) {
case 1:
System.out.print("Enter Product Name: ");
String name = sc.nextLine();
System.out.print("Enter Price: ");
double price = sc.nextDouble();
System.out.print("Enter Quantity: ");
int qty = sc.nextInt();

PreparedStatement ps1 = con.prepareStatement(
"INSERT INTO Product (ProductName, Price, Quantity) VALUES (?, ?, ?)");
ps1.setString(1, name);
ps1.setDouble(2, price);
ps1.setInt(3, qty);
ps1.executeUpdate();
con.commit();
System.out.println("Product added successfully!");
break;

case 2:
Statement stmt = con.createStatement();
ResultSet rs = stmt.executeQuery("SELECT * FROM Product");
System.out.println("\n--- Product List ---");
while (rs.next()) {
System.out.println(rs.getInt("ProductID") + " | " +
rs.getString("ProductName") + " | " +
rs.getDouble("Price") + " | " +
rs.getInt("Quantity"));
}
break;

case 3:
System.out.print("Enter ProductID to update: ");
int pid = sc.nextInt();
sc.nextLine();
System.out.print("Enter new Product Name: ");
String newName = sc.nextLine();
System.out.print("Enter new Price: ");
double newPrice = sc.nextDouble();
System.out.print("Enter new Quantity: ");
int newQty = sc.nextInt();

PreparedStatement ps2 = con.prepareStatement(
"UPDATE Product SET ProductName=?, Price=?, Quantity=? WHERE ProductID=?");
ps2.setString(1, newName);
ps2.setDouble(2, newPrice);
ps2.setInt(3, newQty);
ps2.setInt(4, pid);
int updated = ps2.executeUpdate();
if (updated > 0) {
con.commit();
System.out.println("Product updated successfully!");
} else {
System.out.println("Product not found!");
}
break;

case 4:
System.out.print("Enter ProductID to delete: ");
int delId = sc.nextInt();

PreparedStatement ps3 = con.prepareStatement(
"DELETE FROM Product WHERE ProductID=?");
ps3.setInt(1, delId);
int deleted = ps3.executeUpdate();
if (deleted > 0) {
con.commit();
System.out.println("Product deleted successfully!");
} else {
System.out.println("Product not found!");
}
break;

case 0:
System.out.println("Exiting Product Menu...");
break;

default:
System.out.println("Invalid choice!");
}

} while (choice != 0);

} catch (Exception e) {
System.out.println("Error in Product CRUD: " + e.getMessage());
}
}

// ---------- PART (c): Student Management (MVC) ----------

// Model
static class Student {
int studentID;
String name, department;
double marks;

public Student(int studentID, String name, String department, double marks) {
this.studentID = studentID;
this.name = name;
this.department = department;
this.marks = marks;
}
}

// Controller (Database operations)
static class StudentController {

public void addStudent(Student s) {
try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
PreparedStatement ps = con.prepareStatement(
"INSERT INTO Student (StudentID, Name, Department, Marks) VALUES (?, ?, ?, ?)")) {
ps.setInt(1, s.studentID);
ps.setString(2, s.name);
ps.setString(3, s.department);
ps.setDouble(4, s.marks);
ps.executeUpdate();
System.out.println("Student added successfully!");
} catch (Exception e) {
System.out.println("Error adding student: " + e.getMessage());
}
}

public void viewStudents() {
try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
Statement stmt = con.createStatement();
ResultSet rs = stmt.executeQuery("SELECT * FROM Student")) {
System.out.println("\n=== Student List ===");
while (rs.next()) {
System.out.println(rs.getInt("StudentID") + " | " +
rs.getString("Name") + " | " +
rs.getString("Department") + " | " +
rs.getDouble("Marks"));
}
} catch (Exception e) {
System.out.println("Error viewing students: " + e.getMessage());
}
}

public void updateStudent(int id, double newMarks) {
try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
PreparedStatement ps = con.prepareStatement(
"UPDATE Student SET Marks=? WHERE StudentID=?")) {
ps.setDouble(1, newMarks);
ps.setInt(2, id);
int updated = ps.executeUpdate();
if (updated > 0)
System.out.println("Student updated successfully!");
else
System.out.println("Student not found!");
} catch (Exception e) {
System.out.println("Error updating student: " + e.getMessage());
}
}

public void deleteStudent(int id) {
try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
PreparedStatement ps = con.prepareStatement(
"DELETE FROM Student WHERE StudentID=?")) {
ps.setInt(1, id);
int deleted = ps.executeUpdate();
if (deleted > 0)
System.out.println("Student deleted successfully!");
else
System.out.println("Student not found!");
} catch (Exception e) {
System.out.println("Error deleting student: " + e.getMessage());
}
}
}

// View (Menu)
public static void studentMenu() {
Scanner sc = new Scanner(System.in);
StudentController controller = new StudentController();
int choice;

do {
System.out.println("\n=== Student Management Menu ===");
System.out.println("1. Add Student");
System.out.println("2. View Students");
System.out.println("3. Update Student Marks");
System.out.println("4. Delete Student");
System.out.println("0. Exit");
System.out.print("Enter choice: ");
choice = sc.nextInt();

switch (choice) {
case 1:
System.out.print("Enter Student ID: ");
int id = sc.nextInt();
sc.nextLine();
System.out.print("Enter Name: ");
String name = sc.nextLine();
System.out.print("Enter Department: ");
String dept = sc.nextLine();
System.out.print("Enter Marks: ");
double marks = sc.nextDouble();
Student s = new Student(id, name, dept, marks);
controller.addStudent(s);
break;
case 2:
controller.viewStudents();
break;
case 3:
System.out.print("Enter Student ID to update: ");
int sid = sc.nextInt();
System.out.print("Enter new Marks: ");
double newMarks = sc.nextDouble();
controller.updateStudent(sid, newMarks);
break;
case 4:
System.out.print("Enter Student ID to delete: ");
int delId = sc.nextInt();
controller.deleteStudent(delId);
break;
case 0:
System.out.println("Exiting Student Menu...");
break;
default:
System.out.println("Invalid choice!");
}
} while (choice != 0);
}

// ---------- MAIN ----------
public static void main(String[] args) throws Exception {
Class.forName("com.mysql.cj.jdbc.Driver");
Scanner sc = new Scanner(System.in);
int mainChoice;

do {
System.out.println("\n==== MAIN MENU ====");
System.out.println("1. Fetch Employees (Part A)");
System.out.println("2. Product CRUD (Part B)");
System.out.println("3. Student MVC App (Part C)");
System.out.println("0. Exit");
System.out.print("Enter choice: ");
mainChoice = sc.nextInt();

switch (mainChoice) {
case 1:
fetchEmployees();
break;
case 2:
productMenu();
break;
case 3:
studentMenu();
break;
case 0:
System.out.println("Program terminated.");
break;
default:
System.out.println("Invalid choice!");
}

} while (mainChoice != 0);
}
}
