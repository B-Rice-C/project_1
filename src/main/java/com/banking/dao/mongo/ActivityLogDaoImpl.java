package com.banking.dao.mongo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import com.banking.config.MongoConnection;
import com.banking.dao.ActivityLogDao;
import com.banking.enums.ActivityActionType;
import com.banking.exception.DatabaseException;
import com.banking.model.ActivityLog;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;

public class ActivityLogDaoImpl implements ActivityLogDao {

    public ActivityLogDaoImpl() {
    }
    private static final String COLLECTION_NAME = "activity_logs";

    private MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
    }

    @Override
    public ActivityLog create(ActivityLog log) {
        try {
            Instant timestamp = log.getTimestamp() != null ? log.getTimestamp() : Instant.now();
            log.setTimestamp(timestamp);

            Document doc = new Document()
                    .append("employeeId", log.getEmployeeId())
                    .append("actionType", log.getActionType().name())
                    .append("customerId", log.getCustomerId())
                    .append("accountId", log.getAccountId())
                    .append("details", log.getDetails())
                    .append("timestamp", Date.from(timestamp));

            getCollection().insertOne(doc);
            ObjectId generatedId = doc.getObjectId("_id");
            if (generatedId != null) {
                log.setId(generatedId.toHexString());
            }
            return log;
        } catch (MongoException e) {
            throw new DatabaseException("Error creating activity log for employee ID: " + log.getEmployeeId(), e);
        }
    }

    @Override
    public List<ActivityLog> findByAccountId(int accountId) {
        return findWithFilter(Filters.eq("accountId", accountId));
    }

    @Override
    public List<ActivityLog> findByFilter(Integer employeeId, ActivityActionType actionType,
                                          Instant startDate, Instant endDate) {
        List<Bson> filters = new ArrayList<>();

        if (employeeId != null) {
            filters.add(Filters.eq("employeeId", employeeId));
        }
        if (actionType != null) {
            filters.add(Filters.eq("actionType", actionType.name()));
        }
        if (startDate != null) {
            filters.add(Filters.gte("timestamp", Date.from(startDate)));
        }
        if (endDate != null) {
            filters.add(Filters.lte("timestamp", Date.from(endDate)));
        }

        Bson combined = filters.isEmpty() ? Filters.empty() : Filters.and(filters);
        return findWithFilter(combined);
    }

    private List<ActivityLog> findWithFilter(Bson filter){
        List<ActivityLog> result = new ArrayList<>();

        try {
            List<Document> documents = new ArrayList<>();
            
            getCollection().find(filter)
                            .sort(Sorts.descending("timestamp"))
                            .into(documents);

            for(Document doc : documents){
                result.add(mapDocument(doc));
            }
        } catch (MongoException e) {
            throw new DatabaseException("Error finding account notes" , e);
        }

        return result;
    }

    private ActivityLog mapDocument(Document doc){
        Date timestamp = doc.getDate("timestamp");

        return new ActivityLog(
            doc.getObjectId("_id").toHexString(),
            doc.getInteger("employeeId"),
            ActivityActionType.valueOf(doc.getString("actionType")),
            doc.getInteger("customerId"),
            doc.getInteger("accountId"),
            doc.getString("details"),
            timestamp != null ? timestamp.toInstant() : null
        );
    }
}
