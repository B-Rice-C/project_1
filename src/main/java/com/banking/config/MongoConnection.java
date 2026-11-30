package com.banking.config;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoConnection {

    private static MongoClient mongoClient;

    public static MongoClient getMongoClient() {
        if (mongoClient == null) {
            String connectionUri = System.getenv("MONGODB_URI");

            if (connectionUri == null || connectionUri.isEmpty()) {
                throw new IllegalStateException(
                        "MongoDB connection URI not found in environment variables or properties file");
            }

            // This line creates the actual connection to our Mongo Cluster
            mongoClient = MongoClients.create(connectionUri);

            // Proactively verify the connection, since MongoClient creation
            // alone does NOT guarantee the server is reachable
            verifyConnection(mongoClient);
        }

        return mongoClient;
    }

    
    // The following methods showcases how we can perform our sanity check against
    // our Mongo database
    private static void verifyConnection(MongoClient client) {
        try {
            // Running a lightweight "ping" command confirms the server is
            // reachable and credentials are valid
            MongoDatabase adminDatabase = client.getDatabase("admin");
            adminDatabase.runCommand(new Document("ping", 1));
            System.out.println("Successfully connected to MongoDB.");

        } catch (MongoException e) {
            // This is where connection issues actually surface -- NOT at
            // MongoClients.create() -- e.g. bad credentials, unreachable host,
            // or an IP not whitelisted in Atlas Network Access settings
            System.out.println("Failed to connect to MongoDB: " + e.getMessage());
            throw e;
        }
    }

    public static void closeConnection() {
        // Should be called once, at application shutdown
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
        }
    }
}