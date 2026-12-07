package com.eczane.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Varlıklar için sıralı ve benzersiz metin ID'leri üretir (ör. TDR001, ILC001).
 */
public class SequenceRepository {

    public String nextId(Connection conn, String prefix) throws SQLException {
        String upsert = """
                INSERT INTO id_sequences(prefix, last_value) VALUES(?, 1)
                ON CONFLICT(prefix) DO UPDATE SET last_value = last_value + 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(upsert)) {
            ps.setString(1, prefix);
            ps.executeUpdate();
        }

        String select = "SELECT last_value FROM id_sequences WHERE prefix = ?";
        try (PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setString(1, prefix);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int nextVal = rs.getInt("last_value");
                    return prefix + String.format("%03d", nextVal);
                }
            }
        }
        throw new SQLException("ID üretilemedi: " + prefix);
    }
}
