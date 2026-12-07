package com.eczane.repository;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Stok;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Stok veritabanı erişim katmanı.
 */
public class StokRepository {

    private static final Logger LOGGER = Logger.getLogger(StokRepository.class.getName());

    private final DatabaseManager dbManager;

    public StokRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<Stok> findAll() {
        String sql = "SELECT ilac_id, miktar, kritik_seviye FROM stoklar";
        List<Stok> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Stoklar listelenirken hata oluştu.", ex);
            throw new IllegalStateException("Stoklar okunamadı.", ex);
        }
        return list;
    }

    public Stok findByIlacId(String ilacId) {
        if (ilacId == null || ilacId.isBlank()) {
            return null;
        }
        try (Connection conn = dbManager.getConnection()) {
            return findByIlacId(conn, ilacId);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Stok bilgisi alınamadı: " + ilacId, ex);
            throw new IllegalStateException("Stok okunamadı.", ex);
        }
    }

    public Stok findByIlacId(Connection conn, String ilacId) throws SQLException {
        String sql = "SELECT ilac_id, miktar, kritik_seviye FROM stoklar WHERE ilac_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ilacId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public void save(Connection conn, Stok stok) throws SQLException {
        String sql = "INSERT INTO stoklar(ilac_id, miktar, kritik_seviye) VALUES(?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stok.getIlacId());
            ps.setInt(2, stok.getMiktar());
            ps.setInt(3, stok.getKritikSeviye());
            ps.executeUpdate();
        }
    }

    public void updateMiktar(Connection conn, String ilacId, int newMiktar) throws SQLException {
        String sql = "UPDATE stoklar SET miktar = ? WHERE ilac_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newMiktar);
            ps.setString(2, ilacId);
            ps.executeUpdate();
        }
    }

    public void updateKritikSeviye(Connection conn, String ilacId, int kritikSeviye) throws SQLException {
        String sql = "UPDATE stoklar SET kritik_seviye = ? WHERE ilac_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kritikSeviye);
            ps.setString(2, ilacId);
            ps.executeUpdate();
        }
    }

    private Stok mapRow(ResultSet rs) throws SQLException {
        return new Stok(
                rs.getString("ilac_id"),
                rs.getInt("miktar"),
                rs.getInt("kritik_seviye")
        );
    }
}
