import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final StudentManagementSystem sms = new StudentManagementSystem("students.csv");
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    public static void main(String[] args) {
        boolean exit = false;
        
        while (!exit) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addStudent();
                    break;
                case "2":
                    removeStudent();
                    break;
                case "3":
                    searchStudent();
                    break;
                case "4":
                    editStudent();
                    break;
                case "5":
                    displayAllStudents();
                    break;
                case "6":
                    System.out.println("Exiting the application. Goodbye!");
                    exit = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please select a valid option (1-6).");
            }
        }
        
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n========================================");
        System.out.println("       STUDENT MANAGEMENT SYSTEM        ");
        System.out.println("========================================");
        System.out.println("1. Add a New Student");
        System.out.println("2. Remove a Student");
        System.out.println("3. Search for a Student");
        System.out.println("4. Edit Student Details");
        System.out.println("5. Display All Students");
        System.out.println("6. Exit");
        System.out.println("========================================");
        System.out.print("Enter your choice: ");
    }

    private static void addStudent() {
        System.out.println("\n--- Add New Student ---");
        String rollNumber = promptNonEmpty("Enter Roll Number: ");
        
        if (sms.searchStudent(rollNumber) != null) {
            System.out.println("Error: A student with roll number '" + rollNumber + "' already exists.");
            return;
        }

        String name = promptNonEmpty("Enter Name: ");
        String grade = promptNonEmpty("Enter Grade (e.g., A, B, C): ");
        String email = promptEmail("Enter Email: ");

        Student student = new Student(name, rollNumber, grade, email);
        if (sms.addStudent(student)) {
            System.out.println("Student added successfully!");
        } else {
            System.out.println("Error: Failed to add student.");
        }
    }

    private static void removeStudent() {
        System.out.println("\n--- Remove Student ---");
        String rollNumber = promptNonEmpty("Enter Roll Number of the student to remove: ");
        
        if (sms.removeStudent(rollNumber)) {
            System.out.println("Student removed successfully.");
        } else {
            System.out.println("Error: Student with roll number '" + rollNumber + "' not found.");
        }
    }

    private static void searchStudent() {
        System.out.println("\n--- Search Student ---");
        String rollNumber = promptNonEmpty("Enter Roll Number to search: ");
        Student student = sms.searchStudent(rollNumber);
        
        if (student != null) {
            printHeader();
            System.out.println(student);
            printFooter();
        } else {
            System.out.println("Error: Student with roll number '" + rollNumber + "' not found.");
        }
    }

    private static void editStudent() {
        System.out.println("\n--- Edit Student Details ---");
        String rollNumber = promptNonEmpty("Enter Roll Number of the student to edit: ");
        Student student = sms.searchStudent(rollNumber);
        
        if (student == null) {
            System.out.println("Error: Student with roll number '" + rollNumber + "' not found.");
            return;
        }

        System.out.println("\nLeave field blank and press Enter to keep current value.");
        
        System.out.print("Enter New Name [" + student.getName() + "]: ");
        String newName = scanner.nextLine().trim();
        if (newName.isEmpty()) {
            newName = null;
        }

        System.out.print("Enter New Grade [" + student.getGrade() + "]: ");
        String newGrade = scanner.nextLine().trim();
        if (newGrade.isEmpty()) {
            newGrade = null;
        }

        String newEmail = null;
        while (true) {
            System.out.print("Enter New Email [" + student.getEmail() + "]: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                break;
            }
            if (EMAIL_PATTERN.matcher(input).matches()) {
                newEmail = input;
                break;
            } else {
                System.out.println("Error: Invalid email format. Try again.");
            }
        }

        if (sms.editStudent(rollNumber, newName, newGrade, newEmail)) {
            System.out.println("Student details updated successfully.");
        } else {
            System.out.println("Error: Failed to update student details.");
        }
    }

    private static void displayAllStudents() {
        System.out.println("\n--- All Students ---");
        List<Student> students = sms.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found in the database.");
            return;
        }

        printHeader();
        for (Student s : students) {
            System.out.println(s);
        }
        printFooter();
        System.out.println("Total Students: " + students.size());
    }

    private static String promptNonEmpty(String prompt) {
        String input = "";
        while (input.isEmpty()) {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            // Prevent commas to keep CSV safe
            input = input.replace(",", ""); 
            if (input.isEmpty()) {
                System.out.println("Error: This field cannot be empty. Please try again.");
            }
        }
        return input;
    }

    private static String promptEmail(String prompt) {
        String input;
        while (true) {
            input = promptNonEmpty(prompt);
            if (EMAIL_PATTERN.matcher(input).matches()) {
                return input;
            } else {
                System.out.println("Error: Invalid email format. Please try again.");
            }
        }
    }

    private static void printHeader() {
        System.out.println("-----------------------------------------------------------------------------------");
        System.out.println(String.format("| %-20s | %-12s | %-6s | %-30s |", "Name", "Roll Number", "Grade", "Email"));
        System.out.println("-----------------------------------------------------------------------------------");
    }

    private static void printFooter() {
        System.out.println("-----------------------------------------------------------------------------------");
    }
}