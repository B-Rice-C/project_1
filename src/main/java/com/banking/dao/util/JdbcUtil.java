package com.banking.dao.util;

import com.banking.config.PostgresConnection;
import com.banking.exception.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class JdbcUtil {

    // ********************
    // Functional Interfaces
    // ********************

    // database action to do
    @FunctionalInterface
    public interface ActionRunner<T> {
        T performAction(PreparedStatement ps) throws SQLException;
    }

    // parameters to set in the ps
    @FunctionalInterface
    public interface ParameterSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }

    // database row to a Java object.
    @FunctionalInterface
    public interface RowConverter<T> {
        T convertRow(ResultSet rs) throws SQLException;
    }

    // ********************
    // Setup
    // ********************

    // In - a SQL statement, error message, and lambda expression
    // Sets up JDBC, performs the action, handles exceptions,
    // closes and returns the result
    public static <T> T setup(String sql, String errorMessage,
            ActionRunner<T> action) {

        try (Connection conn = PostgresConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            return action.performAction(ps);

        } catch (SQLException e) {
            throw new DatabaseException(errorMessage, e);
        }
    }

    // ********************
    // Query One
    // ********************

    // In - SQL, an error message, parameters, and a row converter.
    // Executes the query and returns a object or null
    public static <T> T queryOne(String sql, String errorMessage,
            ParameterSetter parameters, RowConverter<T> converter) {

        return setup(sql, errorMessage, ps -> {
            parameters.setParameters(ps);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return converter.convertRow(rs);
                }
            }
            return null;
        });
    }

    // ********************
    // Query List
    // ********************

    // In - SQL, an error message, parameters, and a row converter.
    // Executes the query and returns a list of objects.
    public static <T> List<T> queryList(String sql, String errorMessage,
            ParameterSetter parameters, RowConverter<T> converter) {

        return setup(sql, errorMessage, ps -> {
            List<T> results = new ArrayList<>();
            parameters.setParameters(ps);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(converter.convertRow(rs));
                }
            }
            return results;
        });
    }

    // ********************
    // Update
    // ********************

    // Takes in SQL, an error message, and parameters.
    // Executes the statement and returns true if one row was affected.
    public static boolean update(String sql, String errorMessage,
            ParameterSetter parameters) {

        return setup(sql, errorMessage, ps -> {
            parameters.setParameters(ps);
            return ps.executeUpdate() == 1;
        });
    }
}