package com.appointmentbooking.model;

public class Appointment {
    private String id;
    private String clientName;
    private String clientPhone;
    private String clientEmail;
    private String serviceType;
    private String department;
    private String reason;
    private String staffId;
    private String staffName;
    private String date;        // yyyy-MM-dd
    private String timeSlot;    // "09:00 AM"
    private String status;      // UPCOMING | COMPLETED | CANCELLED
    private long   createdAt;
    private String notes;

    public Appointment() {}

    public Appointment(String clientName, String clientPhone, String clientEmail,
                       String serviceType, String department, String reason,
                       String staffId, String staffName, String date, String timeSlot) {
        this.clientName  = clientName;
        this.clientPhone = clientPhone;
        this.clientEmail = clientEmail;
        this.serviceType = serviceType;
        this.department  = department;
        this.reason      = reason;
        this.staffId     = staffId;
        this.staffName   = staffName;
        this.date        = date;
        this.timeSlot    = timeSlot;
        this.status      = "UPCOMING";
        this.createdAt   = System.currentTimeMillis();
    }

    // -------- Getters / Setters --------
    public String getId()               { return id; }
    public void   setId(String id)      { this.id = id; }

    public String getClientName()                  { return clientName; }
    public void   setClientName(String clientName) { this.clientName = clientName; }

    public String getClientPhone()                   { return clientPhone; }
    public void   setClientPhone(String clientPhone) { this.clientPhone = clientPhone; }

    public String getClientEmail()                   { return clientEmail; }
    public void   setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }

    public String getServiceType()                    { return serviceType; }
    public void   setServiceType(String serviceType)  { this.serviceType = serviceType; }

    public String getDepartment()                  { return department; }
    public void   setDepartment(String department) { this.department = department; }

    public String getReason()               { return reason; }
    public void   setReason(String reason)  { this.reason = reason; }

    public String getStaffId()                { return staffId; }
    public void   setStaffId(String staffId) { this.staffId = staffId; }

    public String getStaffName()                  { return staffName; }
    public void   setStaffName(String staffName)  { this.staffName = staffName; }

    public String getDate()             { return date; }
    public void   setDate(String date)  { this.date = date; }

    public String getTimeSlot()                 { return timeSlot; }
    public void   setTimeSlot(String timeSlot)  { this.timeSlot = timeSlot; }

    public String getStatus()                { return status; }
    public void   setStatus(String status)   { this.status = status; }

    public long getCreatedAt()               { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getNotes()              { return notes; }
    public void   setNotes(String notes)  { this.notes = notes; }

    @Override
    public String toString() {
        return clientName + " – " + date + " " + timeSlot + " (" + staffName + ")";
    }
}