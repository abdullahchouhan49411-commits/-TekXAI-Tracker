package com.tekxai.tracker.model;

public class User {
    public int id;
    public String name;
    public String email;
    public String role;
    public String department;
    public String shiftName;
    public String shiftStart;
    public String shiftEnd;

    public User() {}

    public User(int id, String name, String email, String role, String department,
                String shiftName, String shiftStart, String shiftEnd) {
        this.id = id; this.name = name; this.email = email; this.role = role;
        this.department = department; this.shiftName = shiftName;
        this.shiftStart = shiftStart; this.shiftEnd = shiftEnd;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getShiftName() { return shiftName; }
    public void setShiftName(String shiftName) { this.shiftName = shiftName; }
    public String getShiftStart() { return shiftStart; }
    public void setShiftStart(String shiftStart) { this.shiftStart = shiftStart; }
    public String getShiftEnd() { return shiftEnd; }
    public void setShiftEnd(String shiftEnd) { this.shiftEnd = shiftEnd; }

    public boolean isAdmin() { return "ADMIN".equals(role); }

    public String initials() {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }
}
