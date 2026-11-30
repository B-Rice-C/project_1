package com.banking.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class AccountNote {
    private String id;
    private int accountId;
    private int employeeId;
    private Integer transactionId;
    private String content;
    private List<String> tags;
    private Instant timestamp;

    public AccountNote() {
        this.tags = new ArrayList<>();
    }

    // For creating notes
    public AccountNote(int accountId, int employeeId, Integer transactionId, String content, List<String> tags){
        this.accountId = accountId;
        this.employeeId = employeeId;
        this.transactionId = transactionId;
        this.content = content;
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        this.timestamp = Instant.now();
    }

    // Full constructor for DAO
    public AccountNote(String id, int accountId, int employeeId, Integer transactionId,
                       String content, List<String> tags, Instant timestamp) {
        this(accountId, employeeId, transactionId, content, tags);
        this.id = id;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public Integer getTransactionId() { return transactionId; }
    public void setTransactionId(Integer transactionId) { this.transactionId = transactionId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "AccountNote [id=" + id
                + ", accountId=" + accountId
                + ", employeeId=" + employeeId
                + ", transactionId=" + transactionId
                + ", tags=" + tags
                + ", timestamp=" + timestamp
                + ", content=" + content + "]";
    }
}