package app;

import model.*;
import service.*;
import java.util.*;

/**
 * Main application entry point for the Project Management System.
 * Provides console-based interface with role-based menus.
 */
public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static ProjectService service = new ProjectService();

    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("   PROJECT MANAGEMENT SYSTEM");
        System.out.println("====================================\n");

        // Seed default admin if no users exist
        seedDefaultData();

        // Main application loop
        boolean running = true;
        while (running) {
            User loggedInUser = loginMenu();

            if (loggedInUser == null) {
                System.out.println("Exiting application. Goodbye!");
                running = false;
            } else {
                // Show role-based menu
                showRoleBasedMenu(loggedInUser);
            }
        }

        scanner.close();
    }

    // ==================== DATA SEEDING ====================

    /**
     * Creates default admin user if system is empty.
     */
    private static void seedDefaultData() {
        if (service.getAllUsers().isEmpty()) {
            System.out.println("No users found. Creating default admin...");
            Admin admin = new Admin(1, "Admin", "admin@test.com", "123");
            service.createUser(admin);
            System.out.println("✓ Default admin created (Email: admin@test.com, Password: 123)\n");
        }
    }

    // ==================== LOGIN MENU ====================

    /**
     * Displays login menu and handles authentication.
     * Returns logged-in User or null if user chooses to exit.
     */
    private static User loginMenu() {
        while (true) {
            System.out.println("\n=== LOGIN MENU ===");
            System.out.println("1. Login");
            System.out.println("2. Exit");
            System.out.print("Choose option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        System.out.print("Email: ");
                        String email = scanner.nextLine();
                        System.out.print("Password: ");
                        String password = scanner.nextLine();

                        User user = service.login(email, password);
                        if (user != null) {
                            return user;
                        }
                        break;

                    case 2:
                        return null;

                    default:
                        System.out.println("✗ Invalid option. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("✗ Invalid input. Please enter a number.");
                scanner.nextLine(); // clear invalid input
            }
        }
    }

    // ==================== ROLE-BASED MENU ROUTER ====================

    /**
     * Routes to appropriate menu based on user role.
     */
    private static void showRoleBasedMenu(User user) {
        if (user instanceof Admin) {
            adminMenu();
        } else if (user instanceof ProjectManager) {
            projectManagerMenu();
        } else if (user instanceof TeamMember) {
            teamMemberMenu();
        }
    }

    // ==================== ADMIN MENU ====================

    private static void adminMenu() {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n=== ADMIN MENU ===");
            System.out.println("1. Create User");
            System.out.println("2. Create Project");
            System.out.println("3. List All Projects");
            System.out.println("4. List All Users");
            System.out.println("5. Logout");
            System.out.print("Choose option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        createUserMenu();
                        break;
                    case 2:
                        createProjectMenu();
                        break;
                    case 3:
                        listAllProjects();
                        break;
                    case 4:
                        listAllUsers();
                        break;
                    case 5:
                        service.logout();
                        loggedIn = false;
                        break;
                    default:
                        System.out.println("✗ Invalid option. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("✗ Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    private static void createUserMenu() {
        System.out.println("\n--- Create New User ---");
        System.out.println("Select user type:");
        System.out.println("1. Admin");
        System.out.println("2. Project Manager");
        System.out.println("3. Team Member");
        System.out.print("Choice: ");

        try {
            int type = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Name: ");
            String name = scanner.nextLine();
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();

            int id = service.generateUserId();
            User newUser = null;

            switch (type) {
                case 1:
                    newUser = new Admin(id, name, email, password);
                    break;
                case 2:
                    newUser = new ProjectManager(id, name, email, password);
                    break;
                case 3:
                    newUser = new TeamMember(id, name, email, password);
                    break;
                default:
                    System.out.println("✗ Invalid user type.");
                    return;
            }

            service.createUser(newUser);
            System.out.println("✓ User created successfully!");

        } catch (InputMismatchException e) {
            System.out.println("✗ Invalid input.");
            scanner.nextLine();
        }
    }

    private static void listAllUsers() {
        System.out.println("\n--- All Users ---");
        List<User> users = service.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            for (User user : users) {
                System.out.println(user);
            }
        }
    }

    // ==================== PROJECT MANAGER MENU ====================

    private static void projectManagerMenu() {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n=== PROJECT MANAGER MENU ===");
            System.out.println("1. Create Project");
            System.out.println("2. Create Task");
            System.out.println("3. List All Projects");
            System.out.println("4. View Project Details");
            System.out.println("5. Logout");
            System.out.print("Choose option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        createProjectMenu();
                        break;
                    case 2:
                        createTaskMenu();
                        break;
                    case 3:
                        listAllProjects();
                        break;
                    case 4:
                        viewProjectDetails();
                        break;
                    case 5:
                        service.logout();
                        loggedIn = false;
                        break;
                    default:
                        System.out.println("✗ Invalid option. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("✗ Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    private static void createProjectMenu() {
        System.out.println("\n--- Create New Project ---");
        System.out.print("Project Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();

        int id = service.generateProjectId();
        Project project = new Project(id, name, description);
        service.createProject(project);
        System.out.println("✓ Project created successfully! (ID: " + id + ")");
    }

    private static void createTaskMenu() {
        System.out.println("\n--- Create New Task ---");
        System.out.print("Project ID: ");

        try {
            int projectId = scanner.nextInt();
            scanner.nextLine();

            Project project = service.getProjectById(projectId);
            if (project == null) {
                System.out.println("✗ Project not found.");
                return;
            }

            System.out.print("Task Title: ");
            String title = scanner.nextLine();
            System.out.print("Description: ");
            String description = scanner.nextLine();

            System.out.println("Priority (1=LOW, 2=MEDIUM, 3=HIGH): ");
            int priorityChoice = scanner.nextInt();
            TaskPriority priority = TaskPriority.LOW;
            switch (priorityChoice) {
                case 2: priority = TaskPriority.MEDIUM; break;
                case 3: priority = TaskPriority.HIGH; break;
            }

            System.out.print("Assign to User ID (or -1 for unassigned): ");
            int userId = scanner.nextInt();
            scanner.nextLine();

            User assignedUser = null;
            if (userId != -1) {
                assignedUser = service.getUserById(userId);
                if (assignedUser == null) {
                    System.out.println("✗ User not found. Task will be unassigned.");
                }
            }

            int taskId = service.generateTaskId();
            Task task = new Task(taskId, title, description, assignedUser, TaskStatus.TODO, priority);
            service.createTask(task, projectId);
            System.out.println("✓ Task created successfully!");

        } catch (InputMismatchException e) {
            System.out.println("✗ Invalid input.");
            scanner.nextLine();
        }
    }

    // ==================== TEAM MEMBER MENU ====================

    private static void teamMemberMenu() {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n=== TEAM MEMBER MENU ===");
            System.out.println("1. View My Tasks");
            System.out.println("2. Update Task Status");
            System.out.println("3. View All Projects");
            System.out.println("4. Logout");
            System.out.print("Choose option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        viewMyTasks();
                        break;
                    case 2:
                        updateTaskStatus();
                        break;
                    case 3:
                        listAllProjects();
                        break;
                    case 4:
                        service.logout();
                        loggedIn = false;
                        break;
                    default:
                        System.out.println("✗ Invalid option. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("✗ Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    private static void viewMyTasks() {
        System.out.println("\n--- My Tasks ---");
        User currentUser = service.getCurrentUser();
        boolean foundTasks = false;

        for (Project project : service.getAllProjects()) {
            for (Task task : project.getTasks()) {
                if (task.getAssignedUser() != null &&
                        task.getAssignedUser().getId() == currentUser.getId()) {
                    System.out.println("Project: " + project.getName());
                    System.out.println("  " + task);
                    foundTasks = true;
                }
            }
        }

        if (!foundTasks) {
            System.out.println("No tasks assigned to you.");
        }
    }

    private static void updateTaskStatus() {
        System.out.println("\n--- Update Task Status ---");
        System.out.print("Enter Task ID: ");

        try {
            int taskId = scanner.nextInt();
            scanner.nextLine();

            Task targetTask = null;
            User currentUser = service.getCurrentUser();

            // Find the task assigned to current user
            for (Project project : service.getAllProjects()) {
                for (Task task : project.getTasks()) {
                    if (task.getId() == taskId && task.getAssignedUser() != null &&
                            task.getAssignedUser().getId() == currentUser.getId()) {
                        targetTask = task;
                        break;
                    }
                }
            }

            if (targetTask == null) {
                System.out.println("✗ Task not found or not assigned to you.");
                return;
            }

            System.out.println("Current status: " + targetTask.getStatus());
            System.out.println("Select new status:");
            System.out.println("1. TODO");
            System.out.println("2. IN_PROGRESS");
            System.out.println("3. DONE");
            System.out.print("Choice: ");

            int statusChoice = scanner.nextInt();
            scanner.nextLine();

            switch (statusChoice) {
                case 1:
                    targetTask.setStatus(TaskStatus.TODO);
                    break;
                case 2:
                    targetTask.setStatus(TaskStatus.IN_PROGRESS);
                    break;
                case 3:
                    targetTask.setStatus(TaskStatus.DONE);
                    break;
                default:
                    System.out.println("✗ Invalid status.");
                    return;
            }

            service.updateTask(targetTask);
            System.out.println("✓ Task status updated successfully!");

        } catch (InputMismatchException e) {
            System.out.println("✗ Invalid input.");
            scanner.nextLine();
        }
    }

    // ==================== SHARED UTILITY METHODS ====================

    private static void listAllProjects() {
        System.out.println("\n--- All Projects ---");
        List<Project> projects = service.getAllProjects();

        if (projects.isEmpty()) {
            System.out.println("No projects found.");
        } else {
            for (Project project : projects) {
                System.out.println(project);
                System.out.println("  Tasks: " + project.getTasks().size());
            }
        }
    }

    private static void viewProjectDetails() {
        System.out.print("\nEnter Project ID: ");

        try {
            int projectId = scanner.nextInt();
            scanner.nextLine();

            Project project = service.getProjectById(projectId);
            if (project == null) {
                System.out.println("✗ Project not found.");
                return;
            }

            System.out.println("\n--- Project Details ---");
            System.out.println("ID: " + project.getId());
            System.out.println("Name: " + project.getName());
            System.out.println("Description: " + project.getDescription());
            System.out.println("\nTasks:");

            if (project.getTasks().isEmpty()) {
                System.out.println("  No tasks yet.");
            } else {
                for (Task task : project.getTasks()) {
                    System.out.println("  - " + task);
                }
            }

        } catch (InputMismatchException e) {
            System.out.println("✗ Invalid input.");
            scanner.nextLine();
        }
    }
}