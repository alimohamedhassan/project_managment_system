package model;

public class ProjectManager extends User {
    public ProjectManager(int id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public String toString() {
        return "ProjectManager{id=" + getId() + ", name='" + getName() + "', email='" + getEmail() + "'}";
    }
}
