package com.eczane.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SQLite veritabanı bağlantılarını ve şema yaşam döngüsünü yöneten sınıf.
 */
public class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    public static final String DEFAULT_URL = "jdbc:sqlite:data/eczane.db";

    private static DatabaseManager defaultInstance;

    private final String jdbcUrl;

    public DatabaseManager(String jdbcUrl) {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new IllegalArgumentException("JDBC URL boş olamaz.");
        }
        this.jdbcUrl = jdbcUrl;
        initializeSchema();
    }

    public static synchronized DatabaseManager getInstance() {
        if (defaultInstance == null) {
            defaultInstance = new DatabaseManager(DEFAULT_URL);
        }
        return defaultInstance;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    /**
     * Yeni bir SQLite bağlantısı açar ve yabancı anahtar kısıtlamalarını etkinleştirir.
     */
    public Connection getConnection() throws SQLException {
        ensureParentDirectory();
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    private void ensureParentDirectory() {
        if (!jdbcUrl.startsWith("jdbc:sqlite:")) {
            return;
        }
        String dbPath = jdbcUrl.substring("jdbc:sqlite:".length());
        if (dbPath.isEmpty() || ":memory:".equals(dbPath) || dbPath.startsWith("file::memory:")) {
            return;
        }
        Path path = Paths.get(dbPath).toAbsolutePath();
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (IOException ex) {
                LOGGER.log(Level.WARNING, "Veritabanı klasörü oluşturulamadı: " + parent, ex);
            }
        }
    }

    /**
     * Uygulama tablolarını ve indekslerini oluşturur.
     */
    public final void initializeSchema() {
        String[] ddlStatements = {
                """
                CREATE TABLE IF NOT EXISTS tedarikciler (
                    id TEXT PRIMARY KEY,
                    ad TEXT NOT NULL,
                    telefon TEXT NOT NULL,
                    adres TEXT NOT NULL,
                    email TEXT,
                    yetkili TEXT
                );
                """,
                """
                CREATE TABLE IF NOT EXISTS ilaclar (
                    id TEXT PRIMARY KEY,
                    ad TEXT NOT NULL,
                    barkod TEXT NOT NULL UNIQUE,
                    etken_madde TEXT NOT NULL,
                    tedarikci_id TEXT NOT NULL,
                    alis_fiyati REAL NOT NULL,
                    satis_fiyati REAL NOT NULL,
                    son_kullanma_tarihi TEXT NOT NULL,
                    FOREIGN KEY (tedarikci_id) REFERENCES tedarikciler(id) ON DELETE RESTRICT
                );
                """,
                """
                CREATE TABLE IF NOT EXISTS stoklar (
                    ilac_id TEXT PRIMARY KEY,
                    miktar INTEGER NOT NULL,
                    kritik_seviye INTEGER NOT NULL DEFAULT 10,
                    FOREIGN KEY (ilac_id) REFERENCES ilaclar(id) ON DELETE CASCADE
                );
                """,
                """
                CREATE TABLE IF NOT EXISTS satislar (
                    id TEXT PRIMARY KEY,
                    ilac_id TEXT,
                    ilac_adi_snapshot TEXT NOT NULL,
                    adet INTEGER NOT NULL,
                    birim_fiyat REAL NOT NULL,
                    toplam_fiyat REAL NOT NULL,
                    tarih TEXT NOT NULL,
                    FOREIGN KEY (ilac_id) REFERENCES ilaclar(id) ON DELETE SET NULL
                );
                """,
                """
                CREATE TABLE IF NOT EXISTS tedarikci_gecmisi (
                    id TEXT PRIMARY KEY,
                    tedarikci_id TEXT NOT NULL,
                    ilac_id TEXT,
                    ilac_adi_snapshot TEXT NOT NULL,
                    adet INTEGER NOT NULL,
                    alis_fiyati REAL NOT NULL,
                    toplam REAL NOT NULL,
                    tarih TEXT NOT NULL,
                    FOREIGN KEY (tedarikci_id) REFERENCES tedarikciler(id) ON DELETE CASCADE,
                    FOREIGN KEY (ilac_id) REFERENCES ilaclar(id) ON DELETE SET NULL
                );
                """,
                """
                CREATE TABLE IF NOT EXISTS kullanim_loglari (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    islem_turu TEXT NOT NULL,
                    mesaj TEXT NOT NULL,
                    tarih TEXT NOT NULL
                );
                """,
                """
                CREATE TABLE IF NOT EXISTS id_sequences (
                    prefix TEXT PRIMARY KEY,
                    last_value INTEGER NOT NULL
                );
                """,
                "CREATE INDEX IF NOT EXISTS idx_ilaclar_barkod ON ilaclar(barkod);",
                "CREATE INDEX IF NOT EXISTS idx_satislar_tarih ON satislar(tarih);",
                "CREATE INDEX IF NOT EXISTS idx_gecmis_tedarikci ON tedarikci_gecmisi(tedarikci_id);"
        };

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                stmt.execute(ddl);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Veritabanı şeması oluşturulurken hata oluştu.", ex);
            throw new IllegalStateException("Veritabanı başlatılamadı: " + ex.getMessage(), ex);
        }
    }
}
