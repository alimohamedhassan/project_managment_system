package model;

public class TeamMember extends User {
    public TeamMember(int id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public String toString() {
        return "TeamMember{id=" + getId() + ", name='" + getName() + "', email='" + getEmail() + "'}";
    }
}