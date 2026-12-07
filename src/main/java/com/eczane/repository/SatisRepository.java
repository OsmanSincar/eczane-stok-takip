package com.eczane.repository;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Satis;
import com.eczane.util.DateUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Satış veritabanı erişim katmanı.
 */
public class SatisRepository {

    private static final Logger LOGGER = Logger.getLogger(SatisRepository.class.getName());

    private final DatabaseManager dbManager;
    private final SequenceRepository sequenceRepo;

    public SatisRepository(DatabaseManager dbManager, SequenceRepository sequenceRepo) {
        this.dbManager = dbManager;
        this.sequenceRepo = sequenceRepo;
    }

    public List<Satis> findAll() {
        return findByDateRange(null, null);
    }

    public List<Satis> findByDateRange(LocalDate start, LocalDate end) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, ilac_id, ilac_adi_snapshot, adet, birim_fiyat, toplam_fiyat, tarih FROM satislar WHERE 1=1"
        );
        List<String> params = new ArrayList<>();

        if (start != null) {
            sql.append(" AND tarih >= ?");
            params.add(DateUtil.formatIso(start));
        }
        if (end != null) {
            sql.append(" AND tarih <= ?");
            params.add(DateUtil.formatIso(end));
        }
        sql.append(" ORDER BY tarih DESC, id DESC");

        List<Satis> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Satışlar sorgulanırken hata oluştu.", ex);
            throw new IllegalStateException("Satışlar okunamadı.", ex);
        }
        return list;
    }

    public void save(Connection conn, Satis satis) throws SQLException {
        if (satis.getId() == null || satis.getId().isBlank()) {
            satis.setId(sequenceRepo.nextId(conn, "STS"));
        }
        String sql = """
                INSERT INTO satislar(id, ilac_id, ilac_adi_snapshot, adet, birim_fiyat, toplam_fiyat, tarih)
                VALUES(?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, satis.getId());
            ps.setString(2, satis.getIlacId());
            ps.setString(3, satis.getIlacAdiSnapshot());
            ps.setInt(4, satis.getAdet());
            ps.setDouble(5, satis.getBirimFiyat());
            ps.setDouble(6, satis.getToplamFiyat());
            ps.setString(7, DateUtil.formatIso(satis.getTarih()));
            ps.executeUpdate();
        }
    }

    private Satis mapRow(ResultSet rs) throws SQLException {
        return new Satis(
                rs.getString("id"),
                rs.getString("ilac_id"),
                rs.getString("ilac_adi_snapshot"),
                rs.getInt("adet"),
                rs.getDouble("birim_fiyat"),
                rs.getDouble("toplam_fiyat"),
                DateUtil.parseFlexible(rs.getString("tarih"))
        );
    }
}
