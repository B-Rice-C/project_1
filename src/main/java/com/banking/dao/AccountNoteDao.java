package com.banking.dao;

import java.time.Instant;
import java.util.List;

import com.banking.model.AccountNote;

public interface AccountNoteDao {
    AccountNote create(AccountNote note);
    List<AccountNote> findByAccountId(int accountId);

    List<AccountNote> findAllNotes();

    List<AccountNote> findByAccountIdAndAnyTags(int accountId, List<String> tags);
    List<AccountNote> findByAccountIdAndAllTags(int accountId, List<String> tags);
    List<AccountNote> findByAnyTags(List<String> tags);
    List<AccountNote> findByAllTags(List<String> tags);

    List<AccountNote> findByFilter(Integer accountId, Integer employeeId,
                                   String tag, Instant startDate, Instant endDate);

    List<String> findAllDistinctTags();
}