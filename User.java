package chatapp.model;

public class User {
    private int userID;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String avatar;
    private String status;

    public User() {}

    public User(int userID, String username, String fullName, String email, String status) {
        this.userID   = userID;
        this.username = username;
        this.fullName = fullName;
        this.email    = email;
        this.status   = status;
    }

    // Getters & Setters
    public int getUserID()             { return userID; }
    public void setUserID(int id)      { this.userID = id; }
    public String getUsername()        { return username; }
    public void setUsername(String u)  { this.username = u; }
    public String getPassword()        { return password; }
    public void setPassword(String p)  { this.password = p; }
    public String getFullName()        { return fullName; }
    public void setFullName(String n)  { this.fullName = n; }
    public String getEmail()           { return email; }
    public void setEmail(String e)     { this.email = e; }
    public String getAvatar()          { return avatar; }
    public void setAvatar(String a)    { this.avatar = a; }
    public String getStatus()          { return status; }
    public void setStatus(String s)    { this.status = s; }

    @Override
    public String toString() { return fullName + " (" + username + ")"; }
}
