package com.eczane.service;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Ilac;
import com.eczane.model.Tedarikci;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TedarikciServiceTest {

    @TempDir
    Path tempDir;

    private ServiceContext ctx;
    private TedarikciService tedarikciService;

    @BeforeEach
    void setUp() {
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("tedarikci_test.db"));
        ctx = new ServiceContext(dbManager);
        tedarikciService = ctx.getTedarikciService();
    }

    @Test
    void crudAndSearch_workEndToEnd() {
        Tedarikci created = tedarikciService.ekle(new Tedarikci(
                null, "Mega Ecza", "0212 555 11 22", "İstanbul Depo", "info@mega.com", "Ali Can"
        ));

        assertNotNull(created.getId());
        assertEquals("TDR001", created.getId());

        created.setYetkili("Veli Can");
        tedarikciService.guncelle(created);

        Tedarikci loaded = tedarikciService.findById(created.getId());
        assertNotNull(loaded);
        assertEquals("Veli Can", loaded.getYetkili());

        List<Tedarikci> search = tedarikciService.ara("Veli");
        assertEquals(1, search.size());
    }

    @Test
    void ekle_rejectsInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> tedarikciService.ekle(
                new Tedarikci(null, "A", "02125551122", "Adres", "a@b.com", "Yetkili")
        ));
        assertThrows(IllegalArgumentException.class, () -> tedarikciService.ekle(
                new Tedarikci(null, "Geçerli Firma", "123", "Adres", "a@b.com", "Yetkili")
        ));
        assertThrows(IllegalArgumentException.class, () -> tedarikciService.ekle(
                new Tedarikci(null, "Geçerli Firma", "02125551122", "Adres", "hatali", "Yetkili")
        ));
        assertThrows(IllegalArgumentException.class, () -> tedarikciService.ekle(
                new Tedarikci(null, "Geçerli Firma", "02125551122", "   ", "a@b.com", "Yetkili")
        ));
    }

    @Test
    void sil_allowsUnlinkedSupplierAndBlocksSupplierWithMedicines() {
        Tedarikci bosTedarikci = tedarikciService.ekle(new Tedarikci(
                null, "Boş Tedarikçi", "02125550001", "Ankara", "bos@firma.com", "Ayşe"
        ));
        Tedarikci bagliTedarikci = tedarikciService.ekle(new Tedarikci(
                null, "Bağlı Tedarikçi", "02125550002", "İzmir", "bagli@firma.com", "Mehmet"
        ));

        ctx.getIlacService().ilacEkle(new Ilac(
                null, "Parol", "8699514010012", "Parasetamol",
                bagliTedarikci.getId(), 20.0, 35.0, LocalDate.now().plusMonths(6)
        ), 30, 10);

        tedarikciService.sil(bosTedarikci.getId());
        assertNull(tedarikciService.findById(bosTedarikci.getId()));

        assertThrows(IllegalStateException.class, () -> tedarikciService.sil(bagliTedarikci.getId()));
        assertNotNull(tedarikciService.findById(bagliTedarikci.getId()));
    }
}
