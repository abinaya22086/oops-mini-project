/* 
------------------------------------------------------------
EMPLOYEE LEAVE MANAGEMENT SYSTEM
------------------------------------------------------------
Covers All 5 Modules:
MODULE 1 – OOP Concepts
MODULE 2 – Exception Handling & File I/O
MODULE 3 – Generics & Multithreading
MODULE 4 – JDBC Simulation (File DB)
MODULE 5 – GUI (Swing)
------------------------------------------------------------
*/

import java.io.*;
import java.util.*;
import javax.swing.*;

// ==========================================================
// MODULE 1: OOP CONCEPTS
// ==========================================================
class Employee {
    private int empId;
    private String name;
    private int leaveBalance;

    public Employee(int empId, String name, int leaveBalance) {
        this.empId = empId;
        this.name = name;
        this.leaveBalance = leaveBalance;
    }

    public int getEmpId() { return empId; }
    public String getName() { return name; }
    public int getLeaveBalance() { return leaveBalance; }
    public void setLeaveBalance(int leaveBalance) { this.leaveBalance = leaveBalance; }

    public void deductLeave(int days) { this.leaveBalance -= days; }

    @Override
    public String toString() {
        return empId + "," + name + "," + leaveBalance;
    }
}

abstract class LeaveRequest {
    protected int requestId;
    protected int empId;
    protected int days;
    protected String status = "Pending";

    public LeaveRequest(int requestId, int empId, int days) {
        this.requestId = requestId;
        this.empId = empId;
        this.days = days;
    }

    public abstract void processRequest(boolean approve);

    public String getStatus() { return status; }

    @Override
    public String toString() {
        return requestId + "," + empId + "," + days + "," + status;
    }
}

class CasualLeave extends LeaveRequest {
    public CasualLeave(int requestId, int empId, int days) {
        super(requestId, empId, days);
    }

    @Override
    public void processRequest(boolean approve) {
        status = approve ? "Approved" : "Rejected";
    }
}

// ==========================================================
// MODULE 2: EXCEPTION HANDLING & FILE I/O
// ==========================================================
class InvalidLeaveException extends Exception {
    public InvalidLeaveException(String message) {
        super(message);
    }
}

class LeaveService {
    public void applyLeave(Employee emp, LeaveRequest lr) throws InvalidLeaveException {
        if (lr.days <= 0)
            throw new InvalidLeaveException("Leave days must be positive!");
        if (lr.days > emp.getLeaveBalance())
            throw new InvalidLeaveException("Not enough leave balance for " + emp.getName());
        emp.deductLeave(lr.days);
        lr.processRequest(true);
        System.out.println("Leave " + lr.getStatus() + " for " + emp.getName() +
                ". Remaining balance: " + emp.getLeaveBalance());
    }
}

class FileUtil {
    private static final String EMP_FILE = "employees.txt";
    private static final String LEAVE_FILE = "leaves.txt";

    public static void saveEmployees(List<Employee> employees) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(EMP_FILE))) {
            for (Employee e : employees) {
                bw.write(e.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving employees: " + e.getMessage());
        }
    }

    public static List<Employee> loadEmployees() {
        List<Employee> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(EMP_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                list.add(new Employee(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2])));
            }
        } catch (IOException e) {
            System.out.println("No employee file found, creating new list.");
        }
        return list;
    }

    public static void appendLeaveRecord(String record) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LEAVE_FILE, true))) {
            bw.write(record);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error writing leave record: " + e.getMessage());
        }
    }
}

// ==========================================================
// MODULE 3: GENERICS & MULTITHREADING
// ==========================================================
class GenericLeaveManager<T> {
    private List<T> list = new ArrayList<>();
    public void add(T obj) { list.add(obj); }
    public List<T> getAll() { return list; }
}

class LeaveProcessor extends Thread {
    private LeaveRequest lr;
    private LeaveService service;
    private Employee emp;
    private List<Employee> employees;

    public LeaveProcessor(LeaveRequest lr, LeaveService service, Employee emp, List<Employee> employees) {
        this.lr = lr;
        this.service = service;
        this.emp = emp;
        this.employees = employees;
    }

    @Override
    public void run() {
        synchronized (employees) {
            try {
                Thread.sleep(500);
                service.applyLeave(emp, lr);
                FileUtil.saveEmployees(employees);
                FileUtil.appendLeaveRecord(lr.toString());
            } catch (Exception e) {
                System.out.println("Error in thread: " + e.getMessage());
            }
        }
    }
}

// ==========================================================
// MODULE 4: JDBC SIMULATION (using File DB)
// ==========================================================
class LeaveDB {
    public List<Employee> getAll() {
        return FileUtil.loadEmployees();
    }

    public void save(List<Employee> employees) {
        FileUtil.saveEmployees(employees);
    }
}

// ==========================================================
// MODULE 5: GUI (SWING)
// ==========================================================
class EmployeeUI {
    private List<Employee> employees;
    private LeaveService service;

    public EmployeeUI() {
        employees = FileUtil.loadEmployees();
        if (employees.isEmpty()) {
            employees.add(new Employee(101, "Abi", 10));
            employees.add(new Employee(102, "Varun", 5));
            FileUtil.saveEmployees(employees);
        }
        service = new LeaveService();
        createUI();
    }

    private void createUI() {
        JFrame frame = new JFrame("Employee Leave Management - GUI");
        frame.setSize(400, 300);
        frame.setLayout(null);

        JLabel lblName = new JLabel("Employee Name:");
        lblName.setBounds(30, 30, 120, 25);
        JTextField txtName = new JTextField();
        txtName.setBounds(160, 30, 150, 25);

        JLabel lblDays = new JLabel("Leave Days:");
        lblDays.setBounds(30, 70, 120, 25);
        JTextField txtDays = new JTextField();
        txtDays.setBounds(160, 70, 150, 25);

        JButton btnApply = new JButton("Apply Leave");
        btnApply.setBounds(120, 110, 150, 30);

        JTextArea area = new JTextArea();
        area.setBounds(30, 160, 330, 80);
        area.setEditable(false);

        frame.add(lblName); frame.add(txtName);
        frame.add(lblDays); frame.add(txtDays);
        frame.add(btnApply); frame.add(area);

        btnApply.addActionListener(e -> {
            String name = txtName.getText();
            int days;
            try { days = Integer.parseInt(txtDays.getText()); }
            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Enter valid number!");
                return;
            }
            Employee emp = null;
            for (Employee ee : employees)
                if (ee.getName().equalsIgnoreCase(name))
                    emp = ee;
            if (emp == null) {
                JOptionPane.showMessageDialog(frame, "Employee not found!");
                return;
            }
            CasualLeave lr = new CasualLeave(new Random().nextInt(1000), emp.getEmpId(), days);
            try {
                service.applyLeave(emp, lr);
                FileUtil.saveEmployees(employees);
                FileUtil.appendLeaveRecord(lr.toString());
                area.append("Leave " + lr.getStatus() + " for " + emp.getName() +
                        ". Remaining: " + emp.getLeaveBalance() + "\n");
            } catch (InvalidLeaveException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}

// ==========================================================
// MAIN CLASS – RUN MODULES OR FULL SYSTEM
// ==========================================================
public class EmployeeLeaveSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=================================================");
        System.out.println(" EMPLOYEE LEAVE MANAGEMENT SYSTEM ");
        System.out.println("=================================================");
        System.out.println("1. Module 1 - OOP Demo");
        System.out.println("2. Module 2 - Exception & File Handling");
        System.out.println("3. Module 3 - Generics & Multithreading");
        System.out.println("4. Module 4 - Simulated JDBC");
        System.out.println("5. Module 5 - GUI Application");
        System.out.println("Enter module number to run:");
        int choice = sc.nextInt();

        switch (choice) {
            case 1 -> runModule1();
            case 2 -> runModule2();
            case 3 -> runModule3();
            case 4 -> runModule4();
            case 5 -> new EmployeeUI();
            default -> System.out.println("Invalid choice!");
        }
    }

    // ---- MODULE 1 ----
    public static void runModule1() {
        System.out.println("\n[MODULE 1: OOP]");
        Employee e1 = new Employee(101, "Abi", 10);
        Employee e2 = new Employee(102, "Varun", 5);
        System.out.println("Created Employees:");
        System.out.println(e1);
        System.out.println(e2);

        CasualLeave cl = new CasualLeave(1, 101, 3);
        cl.processRequest(true);
        System.out.println("Leave processed: " + cl);
    }

    // ---- MODULE 2 ----
    public static void runModule2() {
        System.out.println("\n[MODULE 2: Exception & File Handling]");
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee(101, "Abi", 10));
        employees.add(new Employee(102, "Varun", 3));
        FileUtil.saveEmployees(employees);

        LeaveService service = new LeaveService();
        try {
            CasualLeave lr = new CasualLeave(1, 101, 2);
            service.applyLeave(employees.get(0), lr);
            FileUtil.appendLeaveRecord(lr.toString());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ---- MODULE 3 ----
    public static void runModule3() {
        System.out.println("\n[MODULE 3: Generics & Multithreading]");
        List<Employee> employees = FileUtil.loadEmployees();
        if (employees.isEmpty()) {
            employees.add(new Employee(101, "Abi", 10));
            employees.add(new Employee(102, "Varun", 5));
        }

        GenericLeaveManager<LeaveRequest> manager = new GenericLeaveManager<>();
        manager.add(new CasualLeave(11, 101, 2));
        manager.add(new CasualLeave(12, 102, 1));

        LeaveService service = new LeaveService();
        for (LeaveRequest lr : manager.getAll()) {
            Employee emp = employees.stream().filter(e -> e.getEmpId() == lr.empId).findFirst().orElse(null);
            if (emp != null) {
                new LeaveProcessor(lr, service, emp, employees).start();
            }
        }
    }

    // ---- MODULE 4 ----
    public static void runModule4() {
        System.out.println("\n[MODULE 4: Simulated JDBC]");
        LeaveDB db = new LeaveDB();
        List<Employee> employees = db.getAll();
        if (employees.isEmpty()) {
            employees.add(new Employee(101, "Abi", 10));
            employees.add(new Employee(102, "Varun", 5));
            db.save(employees);
        }
        System.out.println("Employees from DB (file):");
        for (Employee e : employees)
            System.out.println(e);
    }
}
