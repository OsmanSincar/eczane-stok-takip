package com.eczane.service;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Ilac;
import com.eczane.model.Stok;
import com.eczane.model.StokView;
import com.eczane.model.Tedarikci;
import com.eczane.model.TedarikciGecmis;
import com.eczane.repository.IlacRepository;
import com.eczane.repository.LogRepository;
import com.eczane.repository.StokRepository;
import com.eczane.repository.TedarikciGecmisRepository;
import com.eczane.repository.TedarikciRepository;
import com.eczane.util.DateUtil;
import com.eczane.util.ValidationUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Stok durumu, kritik seviye ve stok giriş işlemlerini yöneten servis.
 */
public class StokService {

    public static final int DEFAULT_KRITIK_SEVIYE = Stok.DEFAULT_KRITIK_SEVIYE;
    public static final int SKT_UYARI_AY = 3;

    private final DatabaseManager dbManager;
    private final StokRepository stokRepo;
    private final IlacRepository ilacRepo;
    private final TedarikciRepository tedarikciRepo;
    private final TedarikciGecmisRepository gecmisRepo;
    private final LogRepository logRepo;

    public StokService(DatabaseManager dbManager,
                       StokRepository stokRepo,
                       IlacRepository ilacRepo,
                       TedarikciRepository tedarikciRepo,
                       TedarikciGecmisRepository gecmisRepo,
                       LogRepository logRepo) {
        this.dbManager = dbManager;
        this.stokRepo = stokRepo;
        this.ilacRepo = ilacRepo;
        this.tedarikciRepo = tedarikciRepo;
        this.gecmisRepo = gecmisRepo;
        this.logRepo = logRepo;
    }

    public List<StokView> getStokViewList(String query, boolean sadeceKritik, boolean sadeceSktYaklasan) {
        List<Ilac> allIlac = ilacRepo.findAll();
        Map<String, Stok> stokMap = stokRepo.findAll().stream()
                .collect(Collectors.toMap(Stok::getIlacId, s -> s));
        Map<String, String> tedarikciMap = tedarikciRepo.findAll().stream()
                .collect(Collectors.toMap(Tedarikci::getId, Tedarikci::getAd));

        String q = ValidationUtil.isBlank(query) ? "" : query.trim().toLowerCase(Locale.forLanguageTag("tr-TR"));
        List<StokView> result = new ArrayList<>();

        for (Ilac ilac : allIlac) {
            Stok stok = stokMap.get(ilac.getId());
            int miktar = stok != null ? stok.getMiktar() : 0;
            int kritikSeviye = stok != null ? stok.getKritikSeviye() : DEFAULT_KRITIK_SEVIYE;
            String tedarikciAdi = tedarikciMap.getOrDefault(ilac.getTedarikciId(), "Bilinmiyor");
            String durum = resolveDurum(miktar, kritikSeviye);

            if (sadeceKritik && !("Kritik".equals(durum) || "Bitti".equals(durum))) {
                continue;
            }
            if (sadeceSktYaklasan && !DateUtil.isExpiringWithinMonths(ilac.getSonKullanmaTarihi(), SKT_UYARI_AY)) {
                continue;
            }
            if (!q.isEmpty()
                    && !contains(ilac.getAd(), q)
                    && !contains(ilac.getEtkenMadde(), q)
                    && !contains(ilac.getBarkod(), q)
                    && !contains(tedarikciAdi, q)) {
                continue;
            }

            result.add(new StokView(
                    ilac.getId(),
                    ilac.getAd(),
                    ilac.getBarkod(),
                    ilac.getEtkenMadde(),
                    tedarikciAdi,
                    miktar,
                    kritikSeviye,
                    ilac.getSonKullanmaTarihi(),
                    durum
            ));
        }

        return result;
    }

    public void stokEkle(String ilacId, int eklenecekAdet, double birimAlisFiyati) {
        if (ValidationUtil.isBlank(ilacId)) {
            throw new IllegalArgumentException("Stok eklenecek ilaç seçilmelidir.");
        }
        if (eklenecekAdet <= 0 || eklenecekAdet > 10000) {
            throw new IllegalArgumentException("Eklenecek adet 1 ile 10.000 arasında olmalıdır.");
        }
        if (birimAlisFiyati <= 0 || birimAlisFiyati > 100000) {
            throw new IllegalArgumentException("Birim alış fiyatı 0 ile 100.000 arasında olmalıdır.");
        }

        Ilac ilac = ilacRepo.findById(ilacId);
        if (ilac == null) {
            throw new IllegalArgumentException("İlaç bulunamadı: " + ilacId);
        }

        TransactionRunner.run(dbManager, "Stok eklenemedi", conn -> {
            Stok mevcutStok = stokRepo.findByIlacId(conn, ilacId);
            int yeniMiktar;
            if (mevcutStok == null) {
                yeniMiktar = eklenecekAdet;
                stokRepo.save(conn, new Stok(ilacId, yeniMiktar, DEFAULT_KRITIK_SEVIYE));
            } else {
                yeniMiktar = mevcutStok.getMiktar() + eklenecekAdet;
                stokRepo.updateMiktar(conn, ilacId, yeniMiktar);
            }

            TedarikciGecmis gecmis = new TedarikciGecmis(
                    null,
                    ilac.getTedarikciId(),
                    ilac.getId(),
                    ilac.getAd(),
                    eklenecekAdet,
                    birimAlisFiyati,
                    birimAlisFiyati * eklenecekAdet,
                    LocalDate.now()
            );
            gecmisRepo.save(conn, gecmis);
            logRepo.save(conn, "STOK", ilac.getAd() + " stoğuna +" + eklenecekAdet + " adet eklendi (Yeni: " + yeniMiktar + ")");
            return null;
        });
    }

    public void kritikSeviyeGuncelle(String ilacId, int yeniKritikSeviye) {
        if (ValidationUtil.isBlank(ilacId)) {
            throw new IllegalArgumentException("İlaç seçilmelidir.");
        }
        if (yeniKritikSeviye < 0 || yeniKritikSeviye > 10000) {
            throw new IllegalArgumentException("Kritik seviye 0 ile 10.000 arasında olmalıdır.");
        }
        Ilac ilac = ilacRepo.findById(ilacId);
        if (ilac == null) {
            throw new IllegalArgumentException("İlaç bulunamadı: " + ilacId);
        }

        TransactionRunner.run(dbManager, "Kritik seviye güncellenemedi", conn -> {
            Stok mevcut = stokRepo.findByIlacId(conn, ilacId);
            if (mevcut == null) {
                stokRepo.save(conn, new Stok(ilacId, 0, yeniKritikSeviye));
            } else {
                stokRepo.updateKritikSeviye(conn, ilacId, yeniKritikSeviye);
            }
            logRepo.save(conn, "STOK", ilac.getAd() + " kritik stok seviyesi " + yeniKritikSeviye + " olarak güncellendi.");
            return null;
        });
    }

    public static String resolveDurum(int miktar, int kritikSeviye) {
        if (miktar <= 0) {
            return "Bitti";
        }
        if (miktar <= kritikSeviye) {
            return "Kritik";
        }
        return "Yeterli";
    }

    private static boolean contains(String field, String query) {
        return field != null && field.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query);
    }
}
