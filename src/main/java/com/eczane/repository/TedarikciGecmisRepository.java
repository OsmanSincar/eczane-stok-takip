package com.eczane.repository;

import com.eczane.database.DatabaseManager;
import com.eczane.model.TedarikciGecmis;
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
 * Tedarikçi alım geçmişi veritabanı erişim katmanı.
 */
public class TedarikciGecmisRepository {

    private static final Logger LOGGER = Logger.getLogger(TedarikciGecmisRepository.class.getName());

    private final DatabaseManager dbManager;
    private final SequenceRepository sequenceRepo;

    public TedarikciGecmisRepository(DatabaseManager dbManager, SequenceRepository sequenceRepo) {
        this.dbManager = dbManager;
        this.sequenceRepo = sequenceRepo;
    }

    public List<TedarikciGecmis> findAll() {
        return findFiltered(null, null, null);
    }

    public List<TedarikciGecmis> findFiltered(String tedarikciId, LocalDate start, LocalDate end) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, tedarikci_id, ilac_id, ilac_adi_snapshot, adet, alis_fiyati, toplam, tarih FROM tedarikci_gecmisi WHERE 1=1"
        );
        List<String> params = new ArrayList<>();

        if (tedarikciId != null && !tedarikciId.isBlank()) {
            sql.append(" AND tedarikci_id = ?");
            params.add(tedarikciId);
        }
        if (start != null) {
            sql.append(" AND tarih >= ?");
            params.add(DateUtil.formatIso(start));
        }
        if (end != null) {
            sql.append(" AND tarih <= ?");
            params.add(DateUtil.formatIso(end));
        }
        sql.append(" ORDER BY tarih DESC, id DESC");

        List<TedarikciGecmis> list = new ArrayList<>();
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
            LOGGER.log(Level.SEVERE, "Tedarikçi geçmişi sorgulanırken hata oluştu.", ex);
            throw new IllegalStateException("Tedarikçi geçmişi okunamadı.", ex);
        }
        return list;
    }

    public void save(Connection conn, TedarikciGecmis gecmis) throws SQLException {
        if (gecmis.getId() == null || gecmis.getId().isBlank()) {
            gecmis.setId(sequenceRepo.nextId(conn, "TGM"));
        }
        String sql = """
                INSERT INTO tedarikci_gecmisi(id, tedarikci_id, ilac_id, ilac_adi_snapshot, adet, alis_fiyati, toplam, tarih)
                VALUES(?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gecmis.getId());
            ps.setString(2, gecmis.getTedarikciId());
            ps.setString(3, gecmis.getIlacId());
            ps.setString(4, gecmis.getIlacAdiSnapshot());
            ps.setInt(5, gecmis.getAdet());
            ps.setDouble(6, gecmis.getAlisFiyati());
            ps.setDouble(7, gecmis.getToplam());
            ps.setString(8, DateUtil.formatIso(gecmis.getTarih()));
            ps.executeUpdate();
        }
    }

    private TedarikciGecmis mapRow(ResultSet rs) throws SQLException {
        return new TedarikciGecmis(
                rs.getString("id"),
                rs.getString("tedarikci_id"),
                rs.getString("ilac_id"),
                rs.getString("ilac_adi_snapshot"),
                rs.getInt("adet"),
                rs.getDouble("alis_fiyati"),
                rs.getDouble("toplam"),
                DateUtil.parseFlexible(rs.getString("tarih"))
        );
    }
}
