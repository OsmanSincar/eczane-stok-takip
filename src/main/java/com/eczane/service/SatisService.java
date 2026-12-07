package com.eczane.service;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Ilac;
import com.eczane.model.Satis;
import com.eczane.model.SatisView;
import com.eczane.model.Stok;
import com.eczane.repository.IlacRepository;
import com.eczane.repository.LogRepository;
import com.eczane.repository.SatisRepository;
import com.eczane.repository.StokRepository;
import com.eczane.util.DateUtil;
import com.eczane.util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * Satış işlemleri, stok düşümü ve satış raporlamasını yöneten servis.
 */
public class SatisService {

    private final DatabaseManager dbManager;
    private final SatisRepository satisRepo;
    private final StokRepository stokRepo;
    private final IlacRepository ilacRepo;
    private final LogRepository logRepo;

    public SatisService(DatabaseManager dbManager,
                        SatisRepository satisRepo,
                        StokRepository stokRepo,
                        IlacRepository ilacRepo,
                        LogRepository logRepo) {
        this.dbManager = dbManager;
        this.satisRepo = satisRepo;
        this.stokRepo = stokRepo;
        this.ilacRepo = ilacRepo;
        this.logRepo = logRepo;
    }

    public Satis satisYap(String barkod, int adet, double birimFiyat, LocalDate tarih) {
        if (ValidationUtil.isBlank(barkod)) {
            throw new IllegalArgumentException("Barkod alanı boş bırakılamaz.");
        }
        if (adet <= 0 || adet > 10000) {
            throw new IllegalArgumentException("Satış adedi 1 ile 10.000 arasında olmalıdır.");
        }
        if (birimFiyat <= 0 || birimFiyat > 200000) {
            throw new IllegalArgumentException("Birim fiyat 0'dan büyük olmalıdır.");
        }
        if (tarih == null) {
            throw new IllegalArgumentException("Satış tarihi seçilmelidir.");
        }

        Ilac ilac = ilacRepo.findByBarkod(barkod.trim());
        if (ilac == null) {
            throw new IllegalArgumentException("Geçersiz barkod! İlaç bulunamadı: " + barkod);
        }
        if (DateUtil.isExpired(ilac.getSonKullanmaTarihi())) {
            throw new IllegalStateException("Son kullanma tarihi geçmiş ilaç satılamaz: " + ilac.getAd());
        }

        double toplamTutar = birimFiyat * adet;

        return TransactionRunner.run(dbManager, "Satış kaydedilemedi", conn -> {
            Stok stok = stokRepo.findByIlacId(conn, ilac.getId());
            int mevcutMiktar = stok != null ? stok.getMiktar() : 0;
            if (stok == null || mevcutMiktar < adet) {
                throw new IllegalStateException("Stokta yeterli miktar yok. Mevcut stok: " + mevcutMiktar);
            }

            Satis satis = new Satis(
                    null,
                    ilac.getId(),
                    ilac.getAd(),
                    adet,
                    birimFiyat,
                    toplamTutar,
                    tarih
            );
            satisRepo.save(conn, satis);
            stokRepo.updateMiktar(conn, ilac.getId(), mevcutMiktar - adet);
            logRepo.save(conn, "SATIŞ", ilac.getAd() + " x" + adet + " satıldı (Kalan stok: " + (mevcutMiktar - adet) + ")");
            return satis;
        });
    }

    public List<SatisView> getSatisViewList(LocalDate baslangic, LocalDate bitis) {
        if (baslangic != null && bitis != null && baslangic.isAfter(bitis)) {
            throw new IllegalArgumentException("Başlangıç tarihi, bitiş tarihinden sonra olamaz.");
        }

        return satisRepo.findByDateRange(baslangic, bitis).stream()
                .map(s -> new SatisView(
                        s.getId(),
                        s.getTarih(),
                        s.getIlacAdiSnapshot(),
                        s.getAdet(),
                        s.getBirimFiyat(),
                        s.getToplamFiyat()
                ))
                .toList();
    }

    public double hesaplaToplamCiro(List<SatisView> list) {
        if (list == null) {
            return 0.0;
        }
        return list.stream().mapToDouble(SatisView::getToplamTutar).sum();
    }
}
