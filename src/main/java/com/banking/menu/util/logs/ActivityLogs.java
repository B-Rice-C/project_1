package com.banking.menu.util.logs;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import com.banking.dao.mongo.ActivityLogDaoImpl;
import com.banking.enums.ActivityActionType;
import com.banking.exception.DatabaseException;
import com.banking.menu.util.io.UserInput;
import com.banking.model.ActivityLog;
import com.banking.model.Employee;
import com.banking.service.ActivityLogService;


public class ActivityLogs {

    private final UserInput input = new UserInput();


    private final ActivityLogService activity = new ActivityLogService(new ActivityLogDaoImpl());


    public void filter(Employee employee) {
        Integer employeeId = input.readOptionalInt("Employee ID (optional): ");
        System.out.println("Action types: " + Arrays.toString(ActivityActionType.values()));
        ActivityActionType actionType = input.readAction("Action Type (optional): ");
        
        Instant start = input.readDate("Start date (YYYY-MM-DD, optional): ", false);
        Instant end = input.readDate("End date (YYYY-MM-DD, optional): ", true);
        printLogs(activity.filterLogs(employee, employeeId, actionType, start, end));
    }

    public void printLogs(List<ActivityLog> results){
        if(results.isEmpty()){
            System.out.println("There are no logs.");
            return;
        }

        for(ActivityLog log : results){
            System.out.printf("%s Employee %d - %s | Customer %d | Account %d | %n Details: %s%n%n",
                                log.getTimestamp(), log.getEmployeeId(), log.getActionType(), log.getCustomerId(), log.getAccountId(), log.getDetails()
            );
        }

    }

    public boolean log(Employee employee, ActivityActionType actionType,
                        int customerId, Integer accountId, String details) {
        
        try{
            if(activity.logAction(employee, actionType, customerId, accountId, details)){
                return true;
            }
        } catch (DatabaseException | IllegalStateException e) {

        }
        System.out.println("Warning - The activity log entry could not be saved.");
        return false;
    }
}
