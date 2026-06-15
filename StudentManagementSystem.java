import java.io.*;
import java.util.*;

public class StudentManagementSystem {
    private List<Student> students;
    private final String dataFile;

    public StudentManagementSystem(String dataFile) {
        this.dataFile = dataFile;
        this.students = new ArrayList<>();
        loadData();
    }

    public boolean addStudent(Student student) {
        if (searchStudent(student.getRollNumber()) != null) {
            return false; // Duplicate roll number
        }
        students.add(student);
        saveData();
        return true;
    }

    public boolean removeStudent(String rollNumber) {
        Student student = searchStudent(rollNumber);
        if (student != null) {
            students.remove(student);
            saveData();
            return true;
        }
        return false;
    }

    public Student searchStudent(String rollNumber) {
        for (Student s : students) {
            if (s.getRollNumber().equalsIgnoreCase(rollNumber)) {
                return s;
            }
        }
        return null; // Not found
    }

    public boolean editStudent(String rollNumber, String newName, String newGrade, String newEmail) {
        Student student = searchStudent(rollNumber);
        if (student != null) {
            if (newName != null && !newName.trim().isEmpty()) {
                student.setName(newName.trim());
            }
            if (newGrade != null && !newGrade.trim().isEmpty()) {
                student.setGrade(newGrade.trim());
            }
            if (newEmail != null && !newEmail.trim().isEmpty()) {
                student.setEmail(newEmail.trim());
            }
            saveData();
            return true;
        }
        return false;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    private void loadData() {
        File file = new File(dataFile);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length == 4) {
                    students.add(new Student(parts[0], parts[1], parts[2], parts[3]));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading data from file: " + e.getMessage());
        }
    }

    private void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(dataFile))) {
            for (Student s : students) {
                // Ensure no commas break the CSV format
                String safeName = s.getName().replace(",", "");
                String safeRoll = s.getRollNumber().replace(",", "");
                String safeGrade = s.getGrade().replace(",", "");
                String safeEmail = s.getEmail().replace(",", "");
                pw.println(safeName + "," + safeRoll + "," + safeGrade + "," + safeEmail);
            }
        } catch (IOException e) {
            System.err.println("Error saving data to file: " + e.getMessage());
        }
    }
}