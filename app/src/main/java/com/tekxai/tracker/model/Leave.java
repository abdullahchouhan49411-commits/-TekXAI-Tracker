package com.tekxai.tracker.model;

import com.tekxai.tracker.util.TimeUtils;

public class Leave {
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
    public int id;
    public int userId;
    public String userName;
    public String startDate;
    public String endDate;
    public String type;
    public String reason;
    public String status;

    public Leave() {}
    public Leave(int id, int userId, String userName, String startDate, String endDate,
                 String type, String reason, String status) {
        this.id=id; this.userId=userId; this.userName=userName; this.startDate=startDate;
        this.endDate=endDate; this.type=type; this.reason=reason; this.status=status;
    }
    public int getId() { return id; } public void setId(int v) { id=v; }
    public int getUserId() { return userId; } public void setUserId(int v) { userId=v; }
    public String getUserName() { return userName; } public void setUserName(String v) { userName=v; }
    public String getStartDate() { return startDate; } public void setStartDate(String v) { startDate=v; }
    public String getEndDate() { return endDate; } public void setEndDate(String v) { endDate=v; }
    public String getType() { return type; } public void setType(String v) { type=v; }
    public String getReason() { return reason; } public void setReason(String v) { reason=v; }
    public String getStatus() { return status; } public void setStatus(String v) { status=v; }
    public long days() { return TimeUtils.daysInclusive(startDate, endDate); }
}
