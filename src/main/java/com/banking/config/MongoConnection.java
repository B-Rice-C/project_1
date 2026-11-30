package com.banking.config;

import org.bson.Document;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConnection {

    private static MongoClient mongoClient;
    private static String databaseName;

    public static MongoClient getMongoClient() {
        if (mongoClient == null) {
            String connectionUri = System.getenv("MONGODB_URI");
            if (connectionUri == null || connectionUri.isEmpty()) {
                throw new IllegalStateException(
                        "MongoDB connection URI not found in environment variables");
            }

            databaseName = System.getenv("DATABASE_NAME");
            if(databaseName == null || databaseName.isEmpty()) {
                throw new IllegalStateException ("MongoDB database name not found in environment variables");
            }

            mongoClient = MongoClients.create(connectionUri);
            
            verifyConnection(mongoClient);
        }

        return mongoClient;
    }

    public static MongoDatabase getDatabase() {
        return getMongoClient().getDatabase(databaseName);
    }

    

    private static void verifyConnection(MongoClient client) {
        try {
            MongoDatabase adminDatabase = client.getDatabase("admin");
            adminDatabase.runCommand(new Document("ping", 1));
            System.out.println("Successfully connected to MongoDB.");
        } catch (MongoException e) {
            System.out.println("Failed to connect to MongoDB: " + e.getMessage());
            throw e;
        }
    }

    public static void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
        }
    }
}