package service;

import model.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * FileManager handles all file I/O operations for the Project Management System.
 * Data is stored in CSV format with comma delimiters.
 */
public class FileManager {

    // File name constants
    private static final String USERS_FILE = "users.txt";
    private static final String PROJECTS_FILE = "projects.txt";
    private static final String TASKS_FILE = "tasks.txt";

    // ==================== USER PERSISTENCE ====================

    public static void saveUsers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                String type = "";
                if (user instanceof Admin) {
                    type = "ADMIN";
                } else if (user instanceof ProjectManager) {
                    type = "PM";
                } else if (user instanceof TeamMember) {
                    type = "MEMBER";
                }

                String line = user.getId() + "," + type + "," + user.getName() + "," +
                        user.getEmail() + "," + user.getPassword();
                writer.println(line);
            }
            System.out.println("Users saved successfully to " + USERS_FILE);
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);

        if (!file.exists()) {
            return users;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");

                if (parts.length == 5) {
                    int id = Integer.parseInt(parts[0]);
                    String type = parts[1];
                    String name = parts[2];
                    String email = parts[3];
                    String password = parts[4];

                    User user = null;
                    switch (type) {
                        case "ADMIN":
                            user = new Admin(id, name, email, password);
                            break;
                        case "PM":
                            user = new ProjectManager(id, name, email, password);
                            break;
                        case "MEMBER":
                            user = new TeamMember(id, name, email, password);
                            break;
                    }

                    if (user != null) {
                        users.add(user);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
        }

        return users;
    }

    // ==================== PROJECT PERSISTENCE ====================

    public static void saveProjects(List<Project> projects) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PROJECTS_FILE))) {
            for (Project project : projects) {
                String line = project.getId() + "," + project.getName() + "," +
                        project.getDescription();
                writer.println(line);
            }
            System.out.println("Projects saved successfully to " + PROJECTS_FILE);
        } catch (IOException e) {
            System.err.println("Error saving projects: " + e.getMessage());
        }
    }

    public static ArrayList<Project> loadProjects() {
        ArrayList<Project> projects = new ArrayList<>();
        File file = new File(PROJECTS_FILE);

        if (!file.exists()) {
            return projects;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");

                if (parts.length == 3) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String description = parts[2];

                    Project project = new Project(id, name, description);
                    projects.add(project);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading projects: " + e.getMessage());
        }

        return projects;
    }

    // ==================== TASK PERSISTENCE ====================

    public static void saveTasks(List<Task> tasks, int projectId) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TASKS_FILE, true))) {
            for (Task task : tasks) {
                int assignedUserId = (task.getAssignedUser() != null) ?
                        task.getAssignedUser().getId() : -1;

                String line = task.getId() + "," + projectId + "," + task.getTitle() + "," +
                        task.getDescription() + "," + task.getStatus() + "," +
                        task.getPriority() + "," + assignedUserId;
                writer.println(line);
            }
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }

    public static ArrayList<String> loadAllTasksData() {
        ArrayList<String> taskLines = new ArrayList<>();
        File file = new File(TASKS_FILE);

        if (!file.exists()) {
            return taskLines;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                taskLines.add(scanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }

        return taskLines;
    }

    public static void clearTasksFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TASKS_FILE))) {
            // Opening in write mode clears the file
        } catch (IOException e) {
            System.err.println("Error clearing tasks file: " + e.getMessage());
        }
    }
}