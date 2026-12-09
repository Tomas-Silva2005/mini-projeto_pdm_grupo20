package pt.ubi.pdm.boleiasubi.data.model;

public class UserProfile {
    private String name;
    private String email;
    private String campus;
    private String course;
    private String phone;

    public UserProfile(String name, String email, String campus, String course, String phone) {
        this.name = name;
        this.email = email;
        this.campus = campus;
        this.course = course;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCampus() { return campus; }
    public String getCourse() { return course; }
    public String getPhone() { return phone; }
}
