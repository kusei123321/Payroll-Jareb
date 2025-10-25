package main;

import config.Config;
import java.util.*;

public class Main {

    // ===================== VIEW METHODS ===========================
    public static void viewDepartments() {
        String query = "SELECT dept_id, dept_name, dept_head FROM departments";
        String[] headers = {"ID", "Department", "Head"};
        String[] cols = {"dept_id", "dept_name", "dept_head"};
        new Config().viewRecords(query, headers, cols);
    }

    public static void viewEmployees() {
        String query = "SELECT emp_id, emp_name,  emp_email, emp_gender, emp_position FROM employees";
        String[] headers = {"ID", "Name", "Email", "Gender", "Position"};
        String[] cols = {"emp_id", "emp_name", "emp_email", "emp_gender", "emp_position"};  
        new Config().viewRecords(query, headers, cols);
    }

    public static void viewPayroll() {
        String query = "SELECT payroll.pay_id, employees.emp_name, departments.dept_name, payroll.basic_salary, payroll.allowance, payroll.deductions, payroll.net_salary " +
                       "FROM payroll " +
                       "JOIN employees ON payroll.emp_id = employees.emp_id " +
                       "JOIN departments ON payroll.dept_id = departments.dept_id";
        String[] headers = {"ID", "Employee", "Department", "Basic", "Allowance", "Deductions", "Net"};
        String[] cols = {"pay_id", "emp_name", "dept_name", "basic_salary", "allowance", "deductions", "net_salary"};
        new Config().viewRecords(query, headers, cols);
    }

    // ===================== MAIN ===========================
    public static void main(String[] args) {
        Config db = new Config();
        db.connectDB();
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            System.out.println("\n===== PAYROLL INFORMATION SYSTEM =====");
            System.out.println("1. Register User");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter name: ");
                    sc.nextLine();
                    String name = sc.nextLine();
                    System.out.print("Enter email: ");
                    String email = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pass = sc.nextLine();
                    System.out.print("Enter type (Admin/HR/Employee): ");
                    String type = sc.nextLine();
                    db.addRecord("INSERT INTO users(u_name, u_email, u_pass, u_type, u_status) VALUES (?, ?, ?, ?, ?)", 
                                 name, email, pass, type, "Active");
                    System.out.println("User registered successfully!");
                    break;

                case 2:
                    System.out.print("Enter email: ");
                    sc.nextLine();
                    String em = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pw = sc.nextLine();

                    List<Map<String, Object>> result = db.fetchRecords("SELECT * FROM users WHERE u_email = ? AND u_pass = ?", em, pw);

                    if (result.isEmpty()) {
                        System.out.println("Invalid credentials!");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String role = (String) user.get("u_type");
                        String uname = (String) user.get("u_name");
                        System.out.println("Welcome, " + uname + " (" + role + ")");

                        if (role.equalsIgnoreCase("Admin")) adminMenu(db, sc);
                        else if (role.equalsIgnoreCase("HR")) hrMenu(db, sc);
                        else if (role.equalsIgnoreCase("Employee")) employeeMenu(db, sc, em);
                    }
                    break;

                case 0:
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nDo you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Program Ended. Goodbye!");
    }

    // ===================== ADMIN MENU ===========================
    public static void adminMenu(Config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Manage Departments");
            System.out.println("2. Manage Employees");
            System.out.println("3. Manage Payroll");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: manageDepartments(db, sc); break;
                case 2: manageEmployees(db, sc); break;
                case 3: managePayroll(db, sc); break;
                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== HR MENU ===========================
    public static void hrMenu(Config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- HR MENU ---");
            System.out.println("1. View Employees");
            System.out.println("2. Manage Payroll");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: viewEmployees(); break;
                case 2: managePayroll(db, sc); break;
                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== EMPLOYEE MENU ===========================
    public static void employeeMenu(Config db, Scanner sc, String email) {
        int choice;
        do {
            System.out.println("\n--- EMPLOYEE MENU ---");
            System.out.println("1. View My Info");
            System.out.println("2. View My Payroll");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    String infoQuery = "SELECT u_name, u_email, u_type FROM users WHERE u_email = ?";
                    List<Map<String, Object>> info = db.fetchRecords(infoQuery, email);
                    if (info.isEmpty()) {
                        System.out.println("No info found.");
                    } else {
                        Map<String, Object> i = info.get(0);
                        System.out.println("\n--- My Information ---");
                        System.out.println("Name  : " + i.get("u_name"));
                        System.out.println("Email : " + i.get("u_email"));
                        System.out.println("Type  : " + i.get("u_type"));
                    }
                    break;

                case 2:
                    String payQuery = "SELECT departments.dept_name AS Department, payroll.basic_salary AS Basic, payroll.allowance AS Allowance, payroll.deductions AS Deductions, payroll.net_salary AS Net " +
                                      "FROM payroll " +
                                      "JOIN employees ON payroll.emp_id = employees.emp_id " +
                                      "JOIN departments ON payroll.dept_id = departments.dept_id " +
                                      "JOIN users ON employees.emp_email = users.u_email " +
                                      "WHERE users.u_email = ?";
                    List<Map<String, Object>> pays = db.fetchRecords(payQuery, email);
                    if (pays.isEmpty()) {
                        System.out.println("No payroll record found.");
                    } else {
                        for (Map<String, Object> row : pays) {
                            System.out.println("\n--- Payroll Info ---");
                            System.out.println("Department : " + row.get("Department"));
                            System.out.println("Basic Salary: " + row.get("Basic"));
                            System.out.println("Allowance   : " + row.get("Allowance"));
                            System.out.println("Deductions  : " + row.get("Deductions"));
                            System.out.println("Net Salary  : " + row.get("Net"));
                        }
                    }
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== MANAGE DEPARTMENTS ===========================
    public static void manageDepartments(Config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- MANAGE DEPARTMENTS ---");
            System.out.println("1. Add Department");
            System.out.println("2. View Departments");
            System.out.println("3. Update Department");
            System.out.println("4. Delete Department");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Department Name: ");
                    String dname = sc.nextLine();
                    System.out.print("Department Head: ");
                    String head = sc.nextLine();
                    db.addRecord("INSERT INTO departments(dept_name, dept_head) VALUES (?, ?)", dname, head);
                    break;

                case 2: viewDepartments(); break;

                case 3:
                    System.out.print("Enter Department ID to update: ");
                    int did = sc.nextInt(); sc.nextLine();
                    System.out.print("New Department Name: ");
                    String ndname = sc.nextLine();
                    System.out.print("New Head: ");
                    String nhead = sc.nextLine();
                    db.updateRecord("UPDATE departments SET dept_name = ?, dept_head = ? WHERE dept_id = ?", ndname, nhead, did);
                    break;

                case 4:
                    System.out.print("Enter Department ID to delete: ");
                    int delid = sc.nextInt();
                    db.deleteRecord("DELETE FROM departments WHERE dept_id = ?", delid);
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== MANAGE EMPLOYEES ===========================
    public static void manageEmployees(Config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- MANAGE EMPLOYEES ---");
            System.out.println("1. Add Employee");
            System.out.println("2. View Employees");
            System.out.println("3. Update Employee");
            System.out.println("4. Delete Employee");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Name: ");
                    String ename = sc.nextLine();
                    System.out.print("Position: ");
                    String pos = sc.nextLine();
                    System.out.print("Email: ");
                    String eml = sc.nextLine();
                    System.out.print("Gender: ");
                    String gd = sc.nextLine();
                    db.addRecord("INSERT INTO employees(emp_name, emp_position, emp_email, emp_gender) VALUES (?, ?, ?, ?)", ename, pos, eml, gd);
                    break;

                case 2: viewEmployees(); break;

                case 3:
                    System.out.print("Enter Employee ID to update: ");
                    int eid = sc.nextInt(); sc.nextLine();
                    System.out.print("New Name: ");
                    String newN = sc.nextLine();
                    System.out.print("New Position: ");
                    String newP = sc.nextLine();
                    db.updateRecord("UPDATE employees SET emp_name = ?, emp_position = ? WHERE emp_id = ?", newN, newP, eid);
                    break;

                case 4:
                    System.out.print("Enter Employee ID to delete: ");
                    int deid = sc.nextInt();
                    db.deleteRecord("DELETE FROM employees WHERE emp_id = ?", deid);
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== MANAGE PAYROLL ===========================
    public static void managePayroll(Config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- MANAGE PAYROLL ---");
            System.out.println("1. Add Payroll");
            System.out.println("2. View Payroll");
            System.out.println("3. Update Payroll");
            System.out.println("4. Delete Payroll");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewEmployees();
                    System.out.print("Enter Employee ID: ");
                    int empId = sc.nextInt();

                    viewDepartments();
                    System.out.print("Enter Department ID: ");
                    int deptId = sc.nextInt();

                    System.out.print("Enter Basic Salary: ");
                    double basic = sc.nextDouble();
                    System.out.print("Enter Allowance: ");
                    double allowance = sc.nextDouble();
                    System.out.print("Enter Deductions: ");
                    double deduction = sc.nextDouble();

                    double net = basic + allowance - deduction;
                    db.addRecord("INSERT INTO payroll(emp_id, dept_id, basic_salary, allowance, deductions, net_salary) VALUES (?, ?, ?, ?, ?, ?)",
                                 empId, deptId, basic, allowance, deduction, net);
                    System.out.println("Payroll added successfully!");
                    break;

                case 2: viewPayroll(); break;

                case 3:
                    System.out.print("Enter Payroll ID to update: ");
                    int pid = sc.nextInt();
                    System.out.print("Enter new Basic Salary: ");
                    double nbasic = sc.nextDouble();
                    System.out.print("Enter new Allowance: ");
                    double nallow = sc.nextDouble();
                    System.out.print("Enter new Deductions: ");
                    double nded = sc.nextDouble();
                    double nnet = nbasic + nallow - nded;
                    db.updateRecord("UPDATE payroll SET basic_salary = ?, allowance = ?, deductions = ?, net_salary = ? WHERE pay_id = ?",
                                    nbasic, nallow, nded, nnet, pid);
                    break;

                case 4:
                    System.out.print("Enter Payroll ID to delete: ");
                    int delP = sc.nextInt();
                    db.deleteRecord("DELETE FROM payroll WHERE pay_id = ?", delP);
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }
}
