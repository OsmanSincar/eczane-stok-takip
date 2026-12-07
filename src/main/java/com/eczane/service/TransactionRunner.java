package com.eczane.service;

import com.eczane.database.DatabaseManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servis katmanı için ortak veritabanı işlem (transaction) yürütücüsü.
 */
final class TransactionRunner {

    private static final Logger LOGGER = Logger.getLogger(TransactionRunner.class.getName());

    @FunctionalInterface
    interface SqlWork<T> {
        T execute(Connection conn) throws SQLException;
    }

    private TransactionRunner() {
    }

    static <T> T run(DatabaseManager dbManager, String errorMessage, SqlWork<T> work) {
        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                T result = work.execute(conn);
                conn.commit();
                return result;
            } catch (Exception ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    LOGGER.log(Level.SEVERE, "Rollback işlemi başarısız oldu.", rollbackEx);
                }
                if (ex instanceof RuntimeException runtimeEx) {
                    throw runtimeEx;
                }
                LOGGER.log(Level.SEVERE, errorMessage, ex);
                throw new IllegalStateException(errorMessage + ": " + ex.getMessage(), ex);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, errorMessage, ex);
            throw new IllegalStateException(errorMessage + ": " + ex.getMessage(), ex);
        }
    }
}
