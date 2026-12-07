package com.eczane.repository;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Tedarikci;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tedarikçi veritabanı erişim katmanı.
 */
public class TedarikciRepository {

    private static final Logger LOGGER = Logger.getLogger(TedarikciRepository.class.getName());

    private final DatabaseManager dbManager;
    private final SequenceRepository sequenceRepo;

    public TedarikciRepository(DatabaseManager dbManager, SequenceRepository sequenceRepo) {
        this.dbManager = dbManager;
        this.sequenceRepo = sequenceRepo;
    }

    public List<Tedarikci> findAll() {
        String sql = "SELECT id, ad, telefon, adres, email, yetkili FROM tedarikciler ORDER BY ad COLLATE NOCASE ASC";
        List<Tedarikci> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Tedarikçiler listelenirken hata oluştu.", ex);
            throw new IllegalStateException("Tedarikçiler okunamadı.", ex);
        }
        return list;
    }

    public Tedarikci findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String sql = "SELECT id, ad, telefon, adres, email, yetkili FROM tedarikciler WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Tedarikçi bulunurken hata oluştu: " + id, ex);
            throw new IllegalStateException("Tedarikçi okunamadı.", ex);
        }
    }

    public void save(Connection conn, Tedarikci t) throws SQLException {
        if (t.getId() == null || t.getId().isBlank()) {
            t.setId(sequenceRepo.nextId(conn, "TDR"));
        }
        String sql = "INSERT INTO tedarikciler(id, ad, telefon, adres, email, yetkili) VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getId());
            ps.setString(2, t.getAd());
            ps.setString(3, t.getTelefon());
            ps.setString(4, t.getAdres());
            ps.setString(5, t.getEmail());
            ps.setString(6, t.getYetkili());
            ps.executeUpdate();
        }
    }

    public void update(Connection conn, Tedarikci t) throws SQLException {
        String sql = "UPDATE tedarikciler SET ad = ?, telefon = ?, adres = ?, email = ?, yetkili = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getAd());
            ps.setString(2, t.getTelefon());
            ps.setString(3, t.getAdres());
            ps.setString(4, t.getEmail());
            ps.setString(5, t.getYetkili());
            ps.setString(6, t.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, String id) throws SQLException {
        String sql = "DELETE FROM tedarikciler WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    public boolean hasLinkedMedicines(String tedarikciId) {
        String sql = "SELECT 1 FROM ilaclar WHERE tedarikci_id = ? LIMIT 1";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tedarikciId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Bağlı ilaç kontrolü yapılamadı: " + tedarikciId, ex);
            throw new IllegalStateException("Bağlı ilaç kontrolü başarısız.", ex);
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM tedarikciler";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Tedarikçi sayısı alınamadı.", ex);
            throw new IllegalStateException("Tedarikçi sayısı hesaplanamadı.", ex);
        }
    }

    private Tedarikci mapRow(ResultSet rs) throws SQLException {
        return new Tedarikci(
                rs.getString("id"),
                rs.getString("ad"),
                rs.getString("telefon"),
                rs.getString("adres"),
                rs.getString("email"),
                rs.getString("yetkili")
        );
    }
}
