package service;

import model.*;
import java.util.*;

/**
 * ProjectService acts as the "Brain" of the application.
 * Manages all business logic and in-memory data.
 */
public class ProjectService {

    private List<User> users;
    private List<Project> projects;
    private User currentUser;

    /**
     * Constructor - loads all data from files on startup.
     */
    public ProjectService() {
        this.users = new ArrayList<>();
        this.projects = new ArrayList<>();
        this.currentUser = null;
        loadData();
    }

    // ==================== DATA LOADING ====================

    /**
     * Loads all data from files and links tasks to projects and users.
     */
    private void loadData() {
        System.out.println("=== Loading data from files ===");

        // Load users and projects
        this.users = FileManager.loadUsers();
        this.projects = FileManager.loadProjects();

        // Load and link tasks
        ArrayList<String> taskLines = FileManager.loadAllTasksData();

        for (String line : taskLines) {
            try {
                String[] parts = line.split(",");

                if (parts.length == 7) {
                    // Parse task data
                    int id = Integer.parseInt(parts[0]);
                    int projectId = Integer.parseInt(parts[1]);
                    String title = parts[2];
                    String description = parts[3];
                    TaskStatus status = TaskStatus.valueOf(parts[4]);
                    TaskPriority priority = TaskPriority.valueOf(parts[5]);
                    int assignedUserId = Integer.parseInt(parts[6]);

                    // Find the target project
                    Project targetProject = getProjectById(projectId);
                    if (targetProject == null) {
                        System.err.println("Warning: Project ID " + projectId + " not found for task ID " + id);
                        continue;
                    }

                    // Find the assigned user (if exists)
                    User assignedUser = null;
                    if (assignedUserId != -1) {
                        assignedUser = getUserById(assignedUserId);
                        if (assignedUser == null) {
                            System.err.println("Warning: User ID " + assignedUserId + " not found for task ID " + id);
                        }
                    }

                    // Create task and add to project
                    Task task = new Task(id, title, description, assignedUser, status, priority);
                    targetProject.addTask(task);
                }
            } catch (Exception e) {
                System.err.println("Error parsing task line: " + line + " - " + e.getMessage());
            }
        }

        System.out.println("=== Data loaded successfully ===");
        System.out.println("Users: " + users.size() + ", Projects: " + projects.size());
    }

    // ==================== AUTHENTICATION ====================

    /**
     * Authenticates a user with email and password.
     * Sets currentUser if credentials are correct.
     * Returns the User object if successful, null otherwise.
     */
    public User login(String email, String password) {
        for (User user : users) {
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                this.currentUser = user;
                System.out.println("Login successful! Welcome, " + user.getName());
                return user;
            }
        }
        System.out.println("Login failed. Invalid email or password.");
        return null;
    }

    /**
     * Logs out the current user.
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("Goodbye, " + currentUser.getName());
            this.currentUser = null;
        }
    }

    /**
     * Returns the currently logged-in user.
     */
    public User getCurrentUser() {
        return currentUser;
    }

    // ==================== PROJECT MANAGEMENT ====================

    /**
     * Returns all projects in the system.
     */
    public List<Project> getAllProjects() {
        return projects;
    }

    /**
     * Finds a project by its ID.
     * Returns null if not found.
     */
    public Project getProjectById(int id) {
        for (Project project : projects) {
            if (project.getId() == id) {
                return project;
            }
        }
        return null;
    }

    /**
     * Creates a new project and saves all data.
     */
    public void createProject(Project project) {
        projects.add(project);
        System.out.println("Project created: " + project.getName());
        saveAll();
    }

    // ==================== TASK MANAGEMENT ====================

    /**
     * Creates a new task and adds it to the specified project.
     */
    public void createTask(Task task, int projectId) {
        Project project = getProjectById(projectId);
        if (project != null) {
            project.addTask(task);
            System.out.println("Task created: " + task.getTitle() + " in project " + project.getName());
            saveAll();
        } else {
            System.err.println("Error: Project ID " + projectId + " not found.");
        }
    }

    /**
     * Updates an existing task.
     * Since the task object is updated by reference, we just need to save all data.
     */
    public void updateTask(Task task) {
        System.out.println("Task updated: " + task.getTitle());
        saveAll();
    }

    // ==================== USER MANAGEMENT ====================

    /**
     * Returns all users in the system.
     */
    public List<User> getAllUsers() {
        return users;
    }

    /**
     * Finds a user by their ID.
     * Returns null if not found.
     */
    public User getUserById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    /**
     * Adds a new user to the system.
     */
    public void createUser(User user) {
        users.add(user);
        System.out.println("User created: " + user.getName());
        saveAll();
    }

    // ==================== DATA PERSISTENCE ====================

    /**
     * Saves all data to files.
     * Clears tasks file first, then saves all projects' tasks.
     */
    private void saveAll() {
        System.out.println("=== Saving all data ===");

        // Save users and projects
        FileManager.saveUsers(users);
        FileManager.saveProjects(projects);

        // Clear tasks file and save all tasks
        FileManager.clearTasksFile();
        for (Project project : projects) {
            if (!project.getTasks().isEmpty()) {
                FileManager.saveTasks(project.getTasks(), project.getId());
            }
        }

        System.out.println("=== All data saved successfully ===");
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Generates a new unique ID for users.
     */
    public int generateUserId() {
        int maxId = 0;
        for (User user : users) {
            if (user.getId() > maxId) {
                maxId = user.getId();
            }
        }
        return maxId + 1;
    }

    /**
     * Generates a new unique ID for projects.
     */
    public int generateProjectId() {
        int maxId = 0;
        for (Project project : projects) {
            if (project.getId() > maxId) {
                maxId = project.getId();
            }
        }
        return maxId + 1;
    }

    /**
     * Generates a new unique ID for tasks across all projects.
     */
    public int generateTaskId() {
        int maxId = 0;
        for (Project project : projects) {
            for (Task task : project.getTasks()) {
                if (task.getId() > maxId) {
                    maxId = task.getId();
                }
            }
        }
        return maxId + 1;
    }
}