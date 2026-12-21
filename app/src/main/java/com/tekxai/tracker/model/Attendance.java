package com.tekxai.tracker.model;

public class Attendance {
    public int id;
    public int userId;
    public String date;
    public long checkIn;
    public long checkOut;
    public long breakMs;
    public long breakStart;
    public long idleMs;

    public Attendance() {}
    public Attendance(int id, int userId, String date, long checkIn, long checkOut,
                      long breakMs, long breakStart, long idleMs) {
        this.id=id; this.userId=userId; this.date=date; this.checkIn=checkIn;
        this.checkOut=checkOut; this.breakMs=breakMs; this.breakStart=breakStart; this.idleMs=idleMs;
    }
    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public int getUserId() { return userId; } public void setUserId(int userId) { this.userId=userId; }
    public String getDate() { return date; } public void setDate(String date) { this.date=date; }
    public long getCheckIn() { return checkIn; } public void setCheckIn(long v) { checkIn=v; }
    public long getCheckOut() { return checkOut; } public void setCheckOut(long v) { checkOut=v; }
    public long getBreakMs() { return breakMs; } public void setBreakMs(long v) { breakMs=v; }
    public long getBreakStart() { return breakStart; } public void setBreakStart(long v) { breakStart=v; }
    public long getIdleMs() { return idleMs; } public void setIdleMs(long v) { idleMs=v; }

    public boolean isOpen() { return checkOut == 0; }
    public boolean isOnBreak() { return isOpen() && breakStart > 0; }
    public long totalBreakMs() {
        long total = breakMs;
        if (isOnBreak()) total += System.currentTimeMillis() - breakStart;
        return total;
    }
    public long workedMs() {
        long end = isOpen() ? System.currentTimeMillis() : checkOut;
        return Math.max(0, end - checkIn - totalBreakMs());
    }
    public long productiveMs() { return Math.max(0, workedMs() - idleMs); }
}
