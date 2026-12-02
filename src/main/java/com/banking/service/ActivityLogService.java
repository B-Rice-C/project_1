package com.banking.service;

import java.time.Instant;
import java.util.List;

import com.banking.dao.ActivityLogDao;
import com.banking.dao.mongo.ActivityLogDaoImpl;
import com.banking.enums.ActivityActionType;
import com.banking.enums.EmployeeStatus;
import com.banking.exception.DatabaseException;
import com.banking.exception.UnauthorizedException;
import com.banking.exception.ValidationException;
import com.banking.model.ActivityLog;
import com.banking.model.Employee;

public class ActivityLogService {
    private final ActivityLogDao activityLogDao;

    public ActivityLogService(){
        this.activityLogDao = new ActivityLogDaoImpl();
    }

    public ActivityLogService(ActivityLogDao activityLogDao) {
        this.activityLogDao = activityLogDao;
    }

    public boolean logAction(Employee employee, ActivityActionType actionType, Integer customerId, Integer accountId, String details){
        requireActiveEmployee(employee);
        if (actionType == null) {
            throw new ValidationException("Action type is required.");
        }
        if (details == null || details.isBlank()) {
            throw new ValidationException("Activity log details cannot be blank.");
        }
        if (customerId == null && accountId == null) {
            throw new ValidationException("Activity log must include at least a customerId or an accountId.");
        }

        ActivityLog log = new ActivityLog(
            employee.getEmployeeId(),
            actionType,
            customerId,
            accountId,
            details.trim()
        );

        try {
            activityLogDao.create(log);
            return true;
        } catch (DatabaseException e) {
            return false;
        }
    }

    public List<ActivityLog> getLogsForAccount(Employee employee, int accountId) {
        requireActiveEmployee(employee);
        return activityLogDao.findByAccountId(accountId);
    }

    public List<ActivityLog> filterLogs(Employee actor, Integer employeeId,
                                        ActivityActionType actionType,
                                        Instant startDate, Instant endDate) {
        requireActiveEmployee(actor);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date.");
        }
        return activityLogDao.findByFilter(employeeId, actionType, startDate, endDate);
    }

    private void requireActiveEmployee(Employee employee){
        if(employee == null || employee.getStatus() != EmployeeStatus.ACTIVE){
            throw new UnauthorizedException("An active employee is required.");
        }
    }
}
