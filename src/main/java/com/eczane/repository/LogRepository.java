package com.eczane.repository;

import com.eczane.database.DatabaseManager;
import com.eczane.model.KullanimLog;
import com.eczane.util.DateUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Sistem etkinlik günlüğü veritabanı erişim katmanı.
 */
public class LogRepository {

    private static final Logger LOGGER = Logger.getLogger(LogRepository.class.getName());

    private final DatabaseManager dbManager;

    public LogRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<KullanimLog> findRecent(int limit) {
        String sql = "SELECT id, islem_turu, mesaj, tarih FROM kullanim_loglari ORDER BY id DESC LIMIT ?";
        List<KullanimLog> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new KullanimLog(
                            rs.getLong("id"),
                            rs.getString("islem_turu"),
                            rs.getString("mesaj"),
                            rs.getString("tarih")
                    ));
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Sistem logları okunamadı.", ex);
            throw new IllegalStateException("Sistem logları okunamadı.", ex);
        }
        return list;
    }

    public void save(Connection conn, String islemTuru, String mesaj) throws SQLException {
        String sql = "INSERT INTO kullanim_loglari(islem_turu, mesaj, tarih) VALUES(?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, islemTuru);
            ps.setString(2, mesaj);
            ps.setString(3, DateUtil.nowTimestamp());
            ps.executeUpdate();
        }
    }

    public void save(String islemTuru, String mesaj) {
        try (Connection conn = dbManager.getConnection()) {
            save(conn, islemTuru, mesaj);
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Etkinlik kaydı yazılamadı: " + mesaj, ex);
        }
    }
}
