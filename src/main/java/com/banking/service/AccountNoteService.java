package com.banking.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.banking.dao.AccountDao;
import com.banking.dao.AccountNoteDao;
import com.banking.dao.mongo.AccountNoteDaoImpl;
import com.banking.dao.sql.AccountDaoImpl;
import com.banking.enums.ActivityActionType;
import com.banking.enums.EmployeeStatus;
import com.banking.exception.UnauthorizedException;
import com.banking.exception.ValidationException;
import com.banking.model.AccountNote;
import com.banking.model.Employee;

public class AccountNoteService {
    public static final List<String> SUGGESTED_TAGS = List.of(
            "general",
            "suspicious-activity",
            "customer-request",
            "wire-transfer",
            "identity-verified",
            "fraud-review",
            "account-frozen",
            "account-unfrozen",
            "large-deposit",
            "large-withdrawal",
            "customer-contact",
            "address-change",
            "complaint",
            "follow-up-required",
            "resolved"
    );

    private static final String TAG_SUSPICIOUS = "suspicious-activity";
    private static final String TAG_RESOLVED = "resolved";

    private final AccountNoteDao accountNoteDao;
    private final AccountDao accountDao;
    private final ActivityLogService activityLogService;

    public AccountNoteService(){
        this.accountNoteDao = new AccountNoteDaoImpl();
        this.accountDao = new AccountDaoImpl();
        this.activityLogService = new ActivityLogService();
    }

    public AccountNoteService(AccountNoteDao accountNoteDao,
                              AccountDao accountDao,
                              ActivityLogService activityLogService) {
        this.accountNoteDao = accountNoteDao;
        this.accountDao = accountDao;
        this.activityLogService = activityLogService;
    }

    public AccountNote createNote(Employee employee, int accountId, Integer transactionId, String content, List<String> tags) {
        requireActiveEmployee(employee);
        
        if(accountDao.getAccountById(accountId) == null) {
            throw new ValidationException("Account not found ID: " + accountId);
        }

        if(content == null || content.isBlank()) {
            throw new ValidationException("Note content cannot be blank.");
        }

        List<String> normalizedTags = normalizeAndValidateTags(tags);

        AccountNote note = new AccountNote(
            accountId,
            employee.getEmployeeId(),
            transactionId,
            content.trim(),
            normalizedTags
        );

        AccountNote saved = accountNoteDao.create(note);

        // Log note creation
        activityLogService.logAction(
            employee, 
            ActivityActionType.CREATE_NOTE, 
            null, 
            accountId, 
            "Added note: " + saved.getId() + " with tags: " + normalizedTags
        );
        
            return saved;
    }
    public List<AccountNote> getAllNotes(Employee employee){
        requireActiveEmployee(employee);
        return accountNoteDao.findAllNotes();
    }

    public List<AccountNote> getNotesForAccount(Employee employee, int accountId) {
        requireActiveEmployee(employee);
        return accountNoteDao.findByAccountId(accountId);
    }

    public List<AccountNote> searchNotesByTags(Employee employee, Integer accountId, List<String> rawTags, boolean matchAll){
        requireActiveEmployee(employee);
        List<String> tags = normalizeAndValidateTags(rawTags);

        if(accountId != null) {
            return matchAll
                ? accountNoteDao.findByAccountIdAndAllTags(accountId, tags)
                : accountNoteDao.findByAccountIdAndAnyTags(accountId, tags);
        }

        return matchAll
            ? accountNoteDao.findByAllTags(tags)
            : accountNoteDao.findByAnyTags(tags);
    }

    public List<AccountNote> filterNotes(Employee employee, Integer accountId, Integer authorEmployeeId,
                                         String rawTag, Instant startDate, Instant endDate) {
        requireActiveEmployee(employee);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date.");
        }

        String normalizedTag = (rawTag != null && !rawTag.isBlank())
                ? normalizeTag(rawTag)
                : null;

        return accountNoteDao.findByFilter(accountId, authorEmployeeId, normalizedTag, startDate, endDate);
    }

    public List<String> getAvailableTags(Employee actor) {
        requireActiveEmployee(actor);
        Set<String> merged = new HashSet<>(SUGGESTED_TAGS);
        merged.addAll(accountNoteDao.findAllDistinctTags());
        return new ArrayList<>(merged);
    }

    public List<Integer> getAccountsWithOpenSuspiciousFlags(Employee employee) {
        requireActiveEmployee(employee);
        List<AccountNote> releventNotes = new ArrayList<>(
            accountNoteDao.findByAnyTags(List.of(TAG_SUSPICIOUS,TAG_RESOLVED))
        );

        //Removes all notes that have no timestamp
        releventNotes.removeIf(n -> n.getTimestamp() == null);

        //Sorts arraylist based of timestamp from newest note on top
        releventNotes.sort(Comparator.comparing(AccountNote::getTimestamp).reversed());

        Set<Integer> seenAccounts = new HashSet<>();
        List<Integer> openAccounts = new ArrayList<>();

        for(AccountNote note : releventNotes) {
            if(seenAccounts.add(note.getAccountId())) {
                boolean isSuspicious = note.getTags().contains(TAG_SUSPICIOUS);
                boolean isResolved = note.getTags().contains(TAG_RESOLVED);

                if(isSuspicious && !isResolved){
                    openAccounts.add(note.getAccountId());
                }
            }
        }

        return openAccounts;
        
    }

    public List<String> normalizeAndValidateTags(List<String> tags){
        if(tags == null || tags.isEmpty()){
            throw new ValidationException("At least one tag is required.");
        }

        Set<String> normalizedSet = new LinkedHashSet<>();
        for(String tag : tags){
            if (tag == null || tag.isBlank()){
                throw new ValidationException("Tags cannot be blank.");
            }
            String normalized = normalizeTag(tag); 
            normalizedSet.add(normalized);
        }

        return new ArrayList<>(normalizedSet);
    }

    public String normalizeTag(String tag) {
        String normalized = tag.trim()
                            .toLowerCase()
                            .replaceAll("[\\s_]+", "-")   // spaces or underscores into a single hyphen
                            .replaceAll("-{2,}", "-")     // removes duplicate hyphens
                            .replaceAll("^-|-$", "");     // removes leading/trailing hyphens
        
        if(!normalized.matches("^[a-z0-9]+(-[a-z0-9]+)*$")) {
            throw new ValidationException("Invalid tag format: " + tag + ". Use only text, numbers and hyphens. Example format: text-text.");
        }
        return normalized;
    }

    private void requireActiveEmployee(Employee employee){
        if(employee == null || employee.getStatus() != EmployeeStatus.ACTIVE){
            throw new UnauthorizedException("An active employee is required.");
        }
    }

    
}
