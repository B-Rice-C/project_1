package com.banking.dao;

import java.time.Instant;
import java.util.List;

import com.banking.enums.ActivityActionType;
import com.banking.model.ActivityLog;

public interface ActivityLogDao {
    ActivityLog create(ActivityLog log);
    List<ActivityLog> findByAccountId(int accountId);
    List<ActivityLog> findByFilter(Integer employeeId, ActivityActionType actionType,
                                   Instant startDate, Instant endDate);
}