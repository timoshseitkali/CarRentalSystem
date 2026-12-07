
package carrental;

public abstract class User {
    private String username;
    private String password;
    private String fullName;

    public User(String username, String password, String fullName) {
        setUsername(username);
        setPassword(password);
        setFullName(fullName);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException(
                    "Password must contain at least 4 characters."
            );
        }
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName;
    }

    public abstract String getRole();

    public void displayInfo() {
        System.out.println("Name: " + fullName);
        System.out.println("Username: " + username);
        System.out.println("Role: " + getRole());
    }
}
