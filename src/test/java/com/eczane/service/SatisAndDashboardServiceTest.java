package com.eczane.service;

import com.eczane.database.DataSeeder;
import com.eczane.database.DatabaseManager;
import com.eczane.model.DashboardSummary;
import com.eczane.model.Ilac;
import com.eczane.model.Satis;
import com.eczane.model.SatisView;
import com.eczane.model.Tedarikci;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SatisAndDashboardServiceTest {

    @TempDir
    Path tempDir;

    private ServiceContext ctx;

    @BeforeEach
    void setUp() {
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("satis_dashboard_test.db"));
        ctx = new ServiceContext(dbManager);
    }

    @Test
    void satisYap_recordsAccurateTotalAndDecrementsStock() {
        Tedarikci t = ctx.getTedarikciService().ekle(new Tedarikci(
                null, "Mega İlaç", "0212 555 00 11", "İstanbul", "info@mega.com", "Ali"
        ));
        ctx.getIlacService().ilacEkle(new Ilac(
                null, "Majezik", "8699508012345", "Flurbiprofen",
                t.getId(), 40.0, 68.5, LocalDate.now().plusMonths(10)
        ), 20, 5);

        Satis satis = ctx.getSatisService().satisYap("8699508012345", 3, 68.5, LocalDate.now());
        assertEquals(205.5, satis.getToplamFiyat(), 0.001);

        List<SatisView> views = ctx.getSatisService().getSatisViewList(null, null);
        assertEquals(1, views.size());
        assertEquals(205.5, views.get(0).getToplamTutar(), 0.001);
        assertEquals(17, ctx.getStokService().getStokViewList("Majezik", false, false).get(0).getStokMiktar());
    }

    @Test
    void satisYap_rollsBackWhenStockInsufficient() {
        Tedarikci t = ctx.getTedarikciService().ekle(new Tedarikci(
                null, "Mega İlaç", "0212 555 00 11", "İstanbul", "info@mega.com", "Ali"
        ));
        ctx.getIlacService().ilacEkle(new Ilac(
                null, "Dolorex", "8699546093328", "Diklofenak",
                t.getId(), 30.0, 55.0, LocalDate.now().plusMonths(10)
        ), 4, 5);

        assertThrows(IllegalStateException.class,
                () -> ctx.getSatisService().satisYap("8699546093328", 5, 55.0, LocalDate.now()));

        assertTrue(ctx.getSatisService().getSatisViewList(null, null).isEmpty());
        assertEquals(4, ctx.getStokService().getStokViewList("Dolorex", false, false).get(0).getStokMiktar());
    }

    @Test
    void satisDateFiltering_supportsStartOnlyEndOnlyBothAndRejectsInvalidRange() {
        Tedarikci t = ctx.getTedarikciService().ekle(new Tedarikci(
                null, "Mega İlaç", "0212 555 00 11", "İstanbul", "info@mega.com", "Ali"
        ));
        ctx.getIlacService().ilacEkle(new Ilac(
                null, "Parol", "8699514010012", "Parasetamol",
                t.getId(), 20.0, 40.0, LocalDate.now().plusMonths(10)
        ), 100, 10);

        LocalDate today = LocalDate.now();
        ctx.getSatisService().satisYap("8699514010012", 1, 40.0, today.minusDays(10));
        ctx.getSatisService().satisYap("8699514010012", 2, 40.0, today.minusDays(3));
        ctx.getSatisService().satisYap("8699514010012", 3, 40.0, today);

        assertEquals(2, ctx.getSatisService().getSatisViewList(today.minusDays(5), null).size());
        assertEquals(2, ctx.getSatisService().getSatisViewList(null, today.minusDays(2)).size());
        assertEquals(1, ctx.getSatisService().getSatisViewList(today.minusDays(5), today.minusDays(1)).size());
        assertThrows(IllegalArgumentException.class,
                () -> ctx.getSatisService().getSatisViewList(today, today.minusDays(2)));
    }

    @Test
    void dataSeederAndDashboardSummary_populateAndCalculateAccurately() {
        DataSeeder.seedIfEmpty(ctx.getTedarikciService(), ctx.getIlacService(), ctx.getSatisService());
        DataSeeder.seedIfEmpty(ctx.getTedarikciService(), ctx.getIlacService(), ctx.getSatisService());

        DashboardSummary summary = ctx.getDashboardService().getSummary();
        assertEquals(3, summary.toplamTedarikciSayisi());
        assertEquals(8, summary.toplamIlacCesidi());
        assertTrue(summary.kritikStokSayisi() >= 1);
        assertEquals(1, summary.tukenenStokSayisi());
        assertTrue(summary.sktYaklasanSayisi() >= 2);
        assertTrue(summary.bugunkuSatisTutari() > 0);
        assertTrue(summary.toplamSatisTutari() >= summary.bugunkuSatisTutari());
        assertFalse(ctx.getDashboardService().getAcilStoklar().isEmpty());
    }
}
