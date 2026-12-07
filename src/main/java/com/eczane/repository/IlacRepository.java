package com.eczane.repository;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Ilac;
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
 * İlaç veritabanı erişim katmanı.
 */
public class IlacRepository {

    private static final Logger LOGGER = Logger.getLogger(IlacRepository.class.getName());

    private final DatabaseManager dbManager;
    private final SequenceRepository sequenceRepo;

    public IlacRepository(DatabaseManager dbManager, SequenceRepository sequenceRepo) {
        this.dbManager = dbManager;
        this.sequenceRepo = sequenceRepo;
    }

    public List<Ilac> findAll() {
        String sql = """
                SELECT id, ad, barkod, etken_madde, tedarikci_id, alis_fiyati, satis_fiyati, son_kullanma_tarihi
                FROM ilaclar
                ORDER BY ad COLLATE NOCASE ASC
                """;
        List<Ilac> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "İlaçlar listelenirken hata oluştu.", ex);
            throw new IllegalStateException("İlaçlar okunamadı.", ex);
        }
        return list;
    }

    public Ilac findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String sql = """
                SELECT id, ad, barkod, etken_madde, tedarikci_id, alis_fiyati, satis_fiyati, son_kullanma_tarihi
                FROM ilaclar WHERE id = ?
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "İlaç ID ile aranırken hata oluştu: " + id, ex);
            throw new IllegalStateException("İlaç okunamadı.", ex);
        }
    }

    public Ilac findByBarkod(String barkod) {
        if (barkod == null || barkod.isBlank()) {
            return null;
        }
        String sql = """
                SELECT id, ad, barkod, etken_madde, tedarikci_id, alis_fiyati, satis_fiyati, son_kullanma_tarihi
                FROM ilaclar WHERE barkod = ?
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barkod.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "İlaç barkod ile aranırken hata oluştu: " + barkod, ex);
            throw new IllegalStateException("İlaç okunamadı.", ex);
        }
    }

    public void save(Connection conn, Ilac ilac) throws SQLException {
        if (ilac.getId() == null || ilac.getId().isBlank()) {
            ilac.setId(sequenceRepo.nextId(conn, "ILC"));
        }
        String sql = """
                INSERT INTO ilaclar(id, ad, barkod, etken_madde, tedarikci_id, alis_fiyati, satis_fiyati, son_kullanma_tarihi)
                VALUES(?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ilac.getId());
            ps.setString(2, ilac.getAd());
            ps.setString(3, ilac.getBarkod());
            ps.setString(4, ilac.getEtkenMadde());
            ps.setString(5, ilac.getTedarikciId());
            ps.setDouble(6, ilac.getAlisFiyati());
            ps.setDouble(7, ilac.getSatisFiyati());
            ps.setString(8, DateUtil.formatIso(ilac.getSonKullanmaTarihi()));
            ps.executeUpdate();
        }
    }

    public void update(Connection conn, Ilac ilac) throws SQLException {
        String sql = """
                UPDATE ilaclar
                SET ad = ?, barkod = ?, etken_madde = ?, tedarikci_id = ?,
                    alis_fiyati = ?, satis_fiyati = ?, son_kullanma_tarihi = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ilac.getAd());
            ps.setString(2, ilac.getBarkod());
            ps.setString(3, ilac.getEtkenMadde());
            ps.setString(4, ilac.getTedarikciId());
            ps.setDouble(5, ilac.getAlisFiyati());
            ps.setDouble(6, ilac.getSatisFiyati());
            ps.setString(7, DateUtil.formatIso(ilac.getSonKullanmaTarihi()));
            ps.setString(8, ilac.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, String id) throws SQLException {
        String sql = "DELETE FROM ilaclar WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM ilaclar";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "İlaç sayısı alınamadı.", ex);
            throw new IllegalStateException("İlaç sayısı hesaplanamadı.", ex);
        }
    }

    private Ilac mapRow(ResultSet rs) throws SQLException {
        return new Ilac(
                rs.getString("id"),
                rs.getString("ad"),
                rs.getString("barkod"),
                rs.getString("etken_madde"),
                rs.getString("tedarikci_id"),
                rs.getDouble("alis_fiyati"),
                rs.getDouble("satis_fiyati"),
                DateUtil.parseFlexible(rs.getString("son_kullanma_tarihi"))
        );
    }
}
