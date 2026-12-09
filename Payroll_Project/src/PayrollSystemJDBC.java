import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.util.Scanner;

class InsufficientLeaveException extends Exception {
    public InsufficientLeaveException(String message) {
        super(message);
    }
}

public class PayrollSystemJDBC {
    // Database Credentials (Unga local MySQL details podunga)
    private static final String URL = "jdbc:mysql://localhost:3306/cognizant_payroll";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password";

    private static Scanner sc = new Scanner(System.in);

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static double calculateNetSalary(double basicSalary) {
        double hra = basicSalary * 0.20;
        double da = basicSalary * 0.10;
        double pf = basicSalary * 0.08;
        return (basicSalary + hra + da) - pf;
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Employee Payroll & Leave System (MySQL + JDBC) ===");
            System.out.println("1. Add New Employee");
            System.out.println("2. View All Employees & Net Salary");
            System.out.println("3. Apply for Leave");
            System.out.println("4. Export Payroll Report to File");
            System.out.println("5. Exit");
            System.out.print("Option select pannunga: ");

            int choice = sc.nextInt();
            switch (choice) {
                case 1 -> addEmployee();
                case 2 -> viewEmployees();
                case 3 -> applyLeave();
                case 4 -> exportToFile();
                case 5 -> {
                    System.out.println("System exit aagudhu. All the best for Cognizant!");
                    return;
                }
                default -> System.out.println("Invalid option! 1 to 5 kulla select pannunga.");
            }
        }
    }

    private static void addEmployee() {
        System.out.print("Enter Employee ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Role: ");
        String role = sc.nextLine();
        System.out.print("Enter Basic Salary (Rs.): ");
        double salary = sc.nextDouble();

        String sql = "INSERT INTO employees (emp_id, name, role, basic_salary, leave_balance) VALUES (?, ?, ?, ?, 12)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.setString(2, name);
            pstmt.setString(3, role);
            pstmt.setDouble(4, salary);

            pstmt.executeUpdate();
            System.out.println("Employee MySQL database-la save aayittaanga!");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Error: Indha Employee ID already database-la irukku!");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void viewEmployees() {
        String sql = "SELECT * FROM employees";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- Employee Payroll List (From MySQL) ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                int id = rs.getInt("emp_id");
                String name = rs.getString("name");
                String role = rs.getString("role");
                double basic = rs.getDouble("basic_salary");
                int leaves = rs.getInt("leave_balance");

                System.out.printf("ID: %d | Name: %s | Role: %s | Net Salary: Rs.%.2f | Leaves Left: %d%n",
                        id, name, role, calculateNetSalary(basic), leaves);
            }
            if (!found) {
                System.out.println("Database-la innum entha records-um illa.");
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void applyLeave() {
        System.out.print("Enter Employee ID: ");
        int id = sc.nextInt();
        System.out.print("Evlo naal leave venum?: ");
        int days = sc.nextInt();

        String selectSql = "SELECT leave_balance FROM employees WHERE emp_id = ?";
        String updateSql = "UPDATE employees SET leave_balance = ? WHERE emp_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {

            selectStmt.setInt(1, id);
            ResultSet rs = selectStmt.executeQuery();

            if (!rs.next()) {
                System.out.println("Employee ID kandupudikka mudiyala!");
                return;
            }

            int currentBalance = rs.getInt("leave_balance");
            if (days > currentBalance) {
                throw new InsufficientLeaveException("Leave balance podhala! Available: " + currentBalance + " days.");
            }

            int newBalance = currentBalance - days;
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, newBalance);
                updateStmt.setInt(2, id);
                updateStmt.executeUpdate();
                System.out.println("Leave approved & DB updated! Remaining balance: " + newBalance);
            }

        } catch (InsufficientLeaveException e) {
            System.out.println("Validation Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void exportToFile() {
        String sql = "SELECT * FROM employees";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql);
             FileWriter writer = new FileWriter("payroll_report.txt")) {

            while (rs.next()) {
                String line = String.format("ID: %d | Name: %s | Role: %s | Net Salary: Rs.%.2f | Leaves Left: %d%n",
                        rs.getInt("emp_id"),
                        rs.getString("name"),
                        rs.getString("role"),
                        calculateNetSalary(rs.getDouble("basic_salary")),
                        rs.getInt("leave_balance"));
                writer.write(line);
            }
            System.out.println("MySQL records 'payroll_report.txt'-la export aayiduchu!");

        } catch (SQLException | IOException e) {
            System.out.println("Export Error: " + e.getMessage());
        }
    }
}
