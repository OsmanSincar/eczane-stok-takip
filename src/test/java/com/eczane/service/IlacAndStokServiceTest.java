package com.eczane.service;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Ilac;
import com.eczane.model.StokView;
import com.eczane.model.Tedarikci;
import com.eczane.model.TedarikciGecmisView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IlacAndStokServiceTest {

    @TempDir
    Path tempDir;

    private ServiceContext ctx;
    private Tedarikci tedarikci;

    @BeforeEach
    void setUp() {
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("ilac_stok_test.db"));
        ctx = new ServiceContext(dbManager);
        tedarikci = ctx.getTedarikciService().ekle(new Tedarikci(
                null, "Anadolu Farma", "0312 478 92 31", "Ankara", "info@anadolu.com", "Ayşe"
        ));
    }

    @Test
    void ilacEkle_persistsIlacStokHistoryAndLogAtomically() {
        Ilac ilac = ctx.getIlacService().ilacEkle(new Ilac(
                null, "Parol 500 mg", "8699514010012", "Parasetamol",
                tedarikci.getId(), 25.0, 42.0, LocalDate.now().plusMonths(12)
        ), 50, 10);

        assertEquals("ILC001", ilac.getId());
        assertEquals(1, ctx.getIlacService().getIlacViewList().size());

        List<StokView> stoklar = ctx.getStokService().getStokViewList(null, false, false);
        assertEquals(1, stoklar.size());
        assertEquals(50, stoklar.get(0).getStokMiktar());
        assertEquals("Yeterli", stoklar.get(0).getDurum());

        List<TedarikciGecmisView> gecmis = ctx.getTedarikciGecmisService()
                .getGecmisViewList(tedarikci.getId(), null, null);
        assertEquals(1, gecmis.size());
        assertEquals(1250.0, gecmis.get(0).getToplamTutar(), 0.001);
        assertFalse(ctx.getDashboardService().getRecentLogs(10).isEmpty());
    }

    @Test
    void ilacEkle_rejectsDuplicateBarcodeAndInvalidRules() {
        ctx.getIlacService().ilacEkle(new Ilac(
                null, "Parol", "8699514010012", "Parasetamol",
                tedarikci.getId(), 20.0, 35.0, LocalDate.now().plusMonths(6)
        ), 20, 10);

        assertThrows(IllegalArgumentException.class, () -> ctx.getIlacService().ilacEkle(new Ilac(
                null, "Farklı İlaç", "8699514010012", "Etken",
                tedarikci.getId(), 20.0, 35.0, LocalDate.now().plusMonths(6)
        ), 20, 10));

        assertThrows(IllegalArgumentException.class, () -> ctx.getIlacService().ilacEkle(new Ilac(
                null, "Zarar Eden", "8699514010099", "Etken",
                tedarikci.getId(), 50.0, 40.0, LocalDate.now().plusMonths(6)
        ), 20, 10));

        assertThrows(IllegalArgumentException.class, () -> ctx.getIlacService().ilacEkle(new Ilac(
                null, "Tarihi Geçmiş", "8699514010088", "Etken",
                tedarikci.getId(), 20.0, 40.0, LocalDate.now().minusDays(1)
        ), 20, 10));

        assertEquals(1, ctx.getIlacService().getAll().size());
    }

    @Test
    void stokEkleAndFilters_workForCriticalZeroAndExpiringSoon() {
        Ilac kritik = ctx.getIlacService().ilacEkle(new Ilac(
                null, "Kritik İlaç", "111111111", "Etken A",
                tedarikci.getId(), 10.0, 20.0, LocalDate.now().plusMonths(12)
        ), 5, 10);

        Ilac tukenen = ctx.getIlacService().ilacEkle(new Ilac(
                null, "Tükenen İlaç", "222222222", "Etken B",
                tedarikci.getId(), 10.0, 20.0, LocalDate.now().plusDays(20)
        ), 3, 10);
        ctx.getSatisService().satisYap(tukenen.getBarkod(), 3, 20.0, LocalDate.now());

        List<StokView> kritikVeBitenler = ctx.getStokService().getStokViewList(null, true, false);
        assertEquals(2, kritikVeBitenler.size());

        List<StokView> sktYaklasan = ctx.getStokService().getStokViewList(null, false, true);
        assertEquals(1, sktYaklasan.size());
        assertEquals(tukenen.getId(), sktYaklasan.get(0).getIlacId());

        ctx.getStokService().stokEkle(kritik.getId(), 25, 11.0);
        StokView updated = ctx.getStokService().getStokViewList("Kritik İlaç", false, false).get(0);
        assertEquals(30, updated.getStokMiktar());
        assertEquals("Yeterli", updated.getDurum());
    }

    @Test
    void ilacSil_removesStockCascadeButKeepsHistorySnapshot() {
        Ilac ilac = ctx.getIlacService().ilacEkle(new Ilac(
                null, "Silinecek İlaç", "333333333", "Etken C",
                tedarikci.getId(), 15.0, 30.0, LocalDate.now().plusMonths(8)
        ), 15, 5);
        ctx.getSatisService().satisYap("333333333", 2, 30.0, LocalDate.now());

        ctx.getIlacService().ilacSil(ilac.getId());

        assertNull(ctx.getIlacService().findById(ilac.getId()));
        assertTrue(ctx.getStokService().getStokViewList(null, false, false).isEmpty());
        assertEquals(1, ctx.getSatisService().getSatisViewList(null, null).size());
        assertEquals("Silinecek İlaç", ctx.getSatisService().getSatisViewList(null, null).get(0).getIlacAdi());
    }
}
