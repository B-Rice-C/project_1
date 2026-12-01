package com.banking.dao.mongo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import com.banking.config.MongoConnection;
import com.banking.dao.AccountNoteDao;
import com.banking.exception.DatabaseException;
import com.banking.model.AccountNote;
import com.mongodb.MongoException;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;

public class AccountNoteDaoImpl implements AccountNoteDao{
    private static final String COLLECTION_NAME = "account_notes";

    public MongoCollection<Document> getCollection() {
        return MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
    }

    @Override
    public AccountNote create(AccountNote note){
        try {
            Instant timestamp = note.getTimestamp() != null ? note.getTimestamp() : Instant.now();
            note.setTimestamp(timestamp);

            Document doc = new Document()
                            .append("accountId", note.getAccountId())
                            .append("employeeId", note.getEmployeeId())
                            .append("transactionId", note.getTransactionId())
                            .append("content", note.getContent())
                            .append("tags", note.getTags())
                            .append("timestamp", note.getTimestamp());
            getCollection().insertOne(doc);
            ObjectId generatedId = doc.getObjectId("_id");
            if(generatedId != null){
                note.setId(generatedId.toHexString());
            }
            return note;
        } catch (MongoException e) {
            throw new DatabaseException("Error creating account note for account id: " + note.getAccountId(), e);
        }
    }

    @Override 
    public List<AccountNote> findAllNotes(){
        List<AccountNote> result = new ArrayList<>();
        List<Document> documents = new ArrayList<>();
        
        getCollection().find()
                        .sort(Sorts.descending("timestamp"))
                        .into(documents);

        for(Document doc : documents){
            result.add(mapDocument(doc));
        }
        return result;
    }

   @Override
    public List<AccountNote> findByAccountId(int accountId) {
        return findWithFilter(Filters.eq("accountId", accountId));
    }

    @Override
    public List<AccountNote> findByAccountIdAndAnyTags(int accountId, List<String> tags) {
        Bson filter = Filters.and(
                Filters.eq("accountId", accountId),
                Filters.in("tags", tags)
        );
        return findWithFilter(filter);
    }

    @Override
    public List<AccountNote> findByAccountIdAndAllTags(int accountId, List<String> tags) {
        Bson filter = Filters.and(
                Filters.eq("accountId", accountId),
                Filters.all("tags", tags)
        );
        return findWithFilter(filter);
    }

    @Override
    public List<AccountNote> findByAnyTags(List<String> tags) {
        return findWithFilter(Filters.in("tags", tags));
    }

    @Override
    public List<AccountNote> findByAllTags(List<String> tags) {
        return findWithFilter(Filters.all("tags", tags));
    }

    @Override
    public List<AccountNote> findByFilter(Integer accountId, Integer employeeId,
                                          String tag, Instant startDate, Instant endDate) {
        List<Bson> filters = new ArrayList<>();

        if (accountId != null) {
            filters.add(Filters.eq("accountId", accountId));
        }
        if (employeeId != null) {
            filters.add(Filters.eq("employeeId", employeeId));
        }
        if (tag != null && !tag.isBlank()) {
            filters.add(Filters.eq("tags", tag));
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

    @Override
    public List<String> findAllDistinctTags() {
        List<String> tags = new ArrayList<>();
        try {
            getCollection()
                    .distinct("tags", String.class)
                    .into(tags);
            return tags;
        } catch (MongoException e) {
            throw new DatabaseException("Error retrieving distinct note tags", e);
        }
    }


    private List<AccountNote> findWithFilter(Bson filter){
        List<AccountNote> result = new ArrayList<>();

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

    private AccountNote mapDocument(Document doc){
        Date createdDate = doc.getDate("timestamp");

        return new AccountNote(
            doc.getObjectId("_id").toHexString(),
            doc.getInteger("accountId"),
            doc.getInteger("employeeId"),
            doc.getInteger("transactionId"),
            doc.getString("content"),
            doc.getList("tags", String.class),
            createdDate.toInstant()
        );
    }

}
