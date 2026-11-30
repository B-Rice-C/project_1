package com.banking.model;

import java.time.Instant;

import com.banking.enums.ActivityActionType;



public class ActivityLog {
    private String id;
    private int employeeId;
    private ActivityActionType actionType;
    private Integer customerId;
    private Integer accountId;
    private String details;
    private Instant timestamp;

    public ActivityLog(){
    }
    
    // For creating a new log entry
    public ActivityLog(int employeeId, ActivityActionType actionType,
                       Integer customerId, Integer accountId, String details) {
        this.employeeId = employeeId;
        this.actionType = actionType;
        this.customerId = customerId;
        this.accountId = accountId;
        this.details = details;
        this.timestamp = Instant.now();
    }

    // Full constructor for DAO
    public ActivityLog(String id, int employeeId, ActivityActionType actionType,
                       Integer customerId, Integer accountId, String details, Instant timestamp) {
        this(employeeId, actionType, customerId, accountId, details);
        this.id = id;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public ActivityActionType getActionType() { return actionType; }
    public void setActionType(ActivityActionType actionType) { this.actionType = actionType; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public Integer getAccountId() { return accountId; }
    public void setAccountId(Integer accountId) { this.accountId = accountId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "ActivityLog [id=" + id
                + ", employeeId=" + employeeId
                + ", actionType=" + actionType
                + ", customerId=" + customerId
                + ", accountId=" + accountId
                + ", timestamp=" + timestamp
                + ", details=" + details + "]";
    }
}