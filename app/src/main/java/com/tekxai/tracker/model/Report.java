package com.tekxai.tracker.model;

public class Report {
    public static final String STATUS_AGENDA = "AGENDA";
    public static final String STATUS_SUBMITTED = "SUBMITTED";
    public int id;
    public int userId;
    public String date;
    public String agenda;
    public String notes;
    public String activities;
    public long hoursMs;
    public String status;

    public Report() {}
    public Report(int id, int userId, String date, String agenda, String notes,
                  String activities, long hoursMs, String status) {
        this.id=id; this.userId=userId; this.date=date; this.agenda=agenda;
        this.notes=notes; this.activities=activities; this.hoursMs=hoursMs; this.status=status;
    }
    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public int getUserId() { return userId; } public void setUserId(int id) { userId=id; }
    public String getDate() { return date; } public void setDate(String v) { date=v; }
    public String getAgenda() { return agenda; } public void setAgenda(String v) { agenda=v; }
    public String getNotes() { return notes; } public void setNotes(String v) { notes=v; }
    public String getActivities() { return activities; } public void setActivities(String v) { activities=v; }
    public long getHoursMs() { return hoursMs; } public void setHoursMs(long v) { hoursMs=v; }
    public String getStatus() { return status; } public void setStatus(String v) { status=v; }
    public boolean isSubmitted() { return STATUS_SUBMITTED.equals(status); }
}
