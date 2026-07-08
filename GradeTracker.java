package CodeAlpha_StudentGradeTracker;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

class Student {
    String name;
    HashMap<String, Double> subjects;

    public Student(String name) {
        this.name = name;
        this.subjects = new HashMap<>();
    }

    public void addGrade(String subject, double grade) {
        subjects.put(subject.toUpperCase(), grade); // Store uppercase for consistency
    }

    public double getStudentAverage() {
        if (subjects.isEmpty()) return 0.0;
        double sum = 0;
        for (double g : subjects.values()) {
            sum += g;
        }
        return sum / subjects.size();
    }
}

public class GradeTracker {
    private static ArrayList<Student> students = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("       Student Grade Tracker System      ");
        System.out.println("=========================================");

        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Add a Student & Grades");
            System.out.println("2. View Summary Report");
            System.out.println("3. View Class & Subject Statistics");
            System.out.println("4. Exit");
            System.out.print("Select an option (1-4): ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addStudent();
                    break;
                case "2":
                    displaySummary();
                    break;
                case "3":
                    displayStatistics();
                    break;
                case "4":
                    running = false;
                    System.out.println("Exiting system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please enter a number between 1 and 4.");
            }
        }
        scanner.close();
    }

    private static void addStudent() {
        System.out.print("\nEnter student's name: ");
        String name = scanner.nextLine();
        Student newStudent = new Student(name);

        boolean addingSubjects = true;
        System.out.println("--- Entering Grades for " + name + " ---");
        System.out.println("(Type 'done' as the subject name when finished)");

        while (addingSubjects) {
            System.out.print("Enter Subject Name: ");
            String subject = scanner.nextLine().trim();

            if (subject.equalsIgnoreCase("done")) {
                addingSubjects = false;
                continue;
            }
            if (subject.isEmpty()) {
                System.out.println("Subject name cannot be empty.");
                continue;
            }

            double grade = -1;
            boolean validGrade = false;

            while (!validGrade) {
                System.out.print("Enter grade for " + subject + " (0-100): ");
                String input = scanner.nextLine();
                try {
                    grade = Double.parseDouble(input);
                    if (grade >= 0 && grade <= 100) {
                        validGrade = true;
                    } else {
                        System.out.println("Error: Grade must be between 0 and 100.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Error: Please enter a valid number.");
                }
            }
            newStudent.addGrade(subject, grade);
        }

        students.add(newStudent);
        System.out.println("Success: " + name + " added with " + newStudent.subjects.size() + " subjects.");
    }

    private static void displaySummary() {
        if (students.isEmpty()) {
            System.out.println("\nNo students added yet.");
            return;
        }

        System.out.println("\n=======================================================");
        System.out.println("                   CLASS SUMMARY REPORT                  ");
        System.out.println("=======================================================");
        System.out.printf("%-15s | %-25s | %-10s%n", "Student Name", "Subjects Logged", "Average");
        System.out.println("-------------------------------------------------------");
        
        for (Student s : students) {
            String subjectList = String.join(", ", s.subjects.keySet());
            if (subjectList.length() > 22) {
                subjectList = subjectList.substring(0, 19) + "...";
            }
            if (subjectList.isEmpty()) subjectList = "None";

            System.out.printf("%-15s | %-25s | %-10.2f%n", s.name, subjectList, s.getStudentAverage());
        }
        System.out.println("=======================================================");
    }

    private static void displayStatistics() {
        if (students.isEmpty()) {
            System.out.println("\nNo data available to calculate statistics.");
            return;
        }

        double sumAverages = 0;
        double highestAvg = -1;
        double lowestAvg = 101;
        String topStudent = "";
        String lowestStudent = "";

        // Maps to track subject-wise data
        HashMap<String, Double> subjectTotals = new HashMap<>();
        HashMap<String, Integer> subjectCounts = new HashMap<>();

        // Iterate through all students to gather overall and subject data
        for (Student s : students) {
            double avg = s.getStudentAverage();
            
            // Only process students who actually have subjects
            if (s.subjects.size() > 0) {
                sumAverages += avg;

                if (avg > highestAvg) {
                    highestAvg = avg;
                    topStudent = s.name;
                }
                if (avg < lowestAvg) {
                    lowestAvg = avg;
                    lowestStudent = s.name;
                }

                // Aggregate data for subject-wise analytics
                for (Map.Entry<String, Double> entry : s.subjects.entrySet()) {
                    String sub = entry.getKey();
                    double grade = entry.getValue();

                    subjectTotals.put(sub, subjectTotals.getOrDefault(sub, 0.0) + grade);
                    subjectCounts.put(sub, subjectCounts.getOrDefault(sub, 0) + 1);
                }
            }
        }

        System.out.println("\n=========================================");
        System.out.println("            OVERALL STATISTICS           ");
        System.out.println("=========================================");
        System.out.printf("Total Students Logged : %d%n", students.size());
        
        // Prevent division by zero if students were added without subjects
        if (highestAvg != -1) {
            double classAverage = sumAverages / students.size();
            System.out.println("-----------------------------------------");
            System.out.printf("Overall Class Average : %.2f%n", classAverage);
            System.out.printf("Highest Student Avg   : %.2f (%s)%n", highestAvg, topStudent);
            System.out.printf("Lowest Student Avg    : %.2f (%s)%n", lowestAvg, lowestStudent);
        } else {
            System.out.println("No grades logged yet to calculate averages.");
        }

        // Display Subject-Wise Performance
        if (!subjectTotals.isEmpty()) {
            System.out.println("\n=========================================");
            System.out.println("        SUBJECT-WISE PERFORMANCE         ");
            System.out.println("=========================================");
            System.out.printf("%-15s | %-10s | %-10s%n", "Subject", "Students", "Average");
            System.out.println("-----------------------------------------");
            
            for (String sub : subjectTotals.keySet()) {
                double total = subjectTotals.get(sub);
                int count = subjectCounts.get(sub);
                double subAvg = total / count;
                
                System.out.printf("%-15s | %-10d | %-10.2f%n", sub, count, subAvg);
            }
            System.out.println("=========================================");
        }
    }
}