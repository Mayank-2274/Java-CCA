package com.appointmentbooking.model;

import java.util.*;

public class Staff {
    private String  id;
    private String  name;
    private String  role;
    private String  email;
    private String  phone;
    private String  username;
    private String  passwordHash;
    private boolean active;
    // date (yyyy-MM-dd) -> set of available time slots
    private Map<String, Set<String>> availability;

    public Staff() {
        this.availability = new HashMap<>();
        this.active = true;
    }

    public Staff(String name, String role, String email, String phone, String username, String passwordHash) {
        this.name  = name;
        this.role  = role;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.passwordHash = passwordHash;
        this.active = true;
        this.availability = new HashMap<>();
    }

    // -------- Getters / Setters --------
    public String getId()           { return id; }
    public void   setId(String id)  { this.id = id; }

    public String getName()               { return name; }
    public void   setName(String name)    { this.name = name; }

    public String getRole()               { return role; }
    public void   setRole(String role)    { this.role = role; }

    public String getEmail()              { return email; }
    public void   setEmail(String email)  { this.email = email; }

    public String getPhone()              { return phone; }
    public void   setPhone(String phone)  { this.phone = phone; }

    public String getUsername()                { return username; }
    public void   setUsername(String username) { this.username = username; }

    public String getPasswordHash()             { return passwordHash; }
    public void   setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public boolean isActive()                { return active; }
    public void    setActive(boolean active) { this.active = active; }

    public Map<String, Set<String>> getAvailability()                          { return availability; }
    public void                     setAvailability(Map<String, Set<String>> a){ this.availability = a; }

    /** Returns the set of available slots for the given date (never null). */
    public Set<String> getSlotsForDate(String date) {
        return availability.getOrDefault(date, Collections.emptySet());
    }

    public boolean isAvailableAt(String date, String slot) {
        Set<String> slots = availability.get(date);
        return slots != null && slots.contains(slot);
    }

    @Override
    public String toString() {
        return name + " (" + role + ")";
    }
}