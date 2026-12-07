package com.eczane.service;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Ilac;
import com.eczane.model.IlacView;
import com.eczane.model.Stok;
import com.eczane.model.Tedarikci;
import com.eczane.model.TedarikciGecmis;
import com.eczane.repository.IlacRepository;
import com.eczane.repository.LogRepository;
import com.eczane.repository.StokRepository;
import com.eczane.repository.TedarikciGecmisRepository;
import com.eczane.repository.TedarikciRepository;
import com.eczane.util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * İlaç ekleme, güncelleme, silme ve birleştirilmiş görünüm sorgularını yöneten servis.
 */
public class IlacService {

    private final DatabaseManager dbManager;
    private final IlacRepository ilacRepo;
    private final StokRepository stokRepo;
    private final TedarikciRepository tedarikciRepo;
    private final TedarikciGecmisRepository gecmisRepo;
    private final LogRepository logRepo;

    public IlacService(DatabaseManager dbManager,
                       IlacRepository ilacRepo,
                       StokRepository stokRepo,
                       TedarikciRepository tedarikciRepo,
                       TedarikciGecmisRepository gecmisRepo,
                       LogRepository logRepo) {
        this.dbManager = dbManager;
        this.ilacRepo = ilacRepo;
        this.stokRepo = stokRepo;
        this.tedarikciRepo = tedarikciRepo;
        this.gecmisRepo = gecmisRepo;
        this.logRepo = logRepo;
    }

    public List<Ilac> getAll() {
        return ilacRepo.findAll();
    }

    public Ilac findById(String id) {
        return ilacRepo.findById(id);
    }

    public Ilac findByBarkod(String barkod) {
        return ilacRepo.findByBarkod(barkod);
    }

    public Ilac ilacEkle(Ilac ilac, int baslangicStok, int kritikSeviye) {
        validateIlac(ilac, false);
        if (baslangicStok <= 0 || baslangicStok > 10000) {
            throw new IllegalArgumentException("Başlangıç stok miktarı 1 ile 10.000 arasında olmalıdır.");
        }
        if (kritikSeviye < 0 || kritikSeviye > 10000) {
            throw new IllegalArgumentException("Kritik seviye 0 ile 10.000 arasında olmalıdır.");
        }

        ilac.setId(null);

        return TransactionRunner.run(dbManager, "İlaç eklenemedi", conn -> {
            ilacRepo.save(conn, ilac);
            stokRepo.save(conn, new Stok(ilac.getId(), baslangicStok, kritikSeviye));

            double toplam = ilac.getAlisFiyati() * baslangicStok;
            TedarikciGecmis gecmis = new TedarikciGecmis(
                    null,
                    ilac.getTedarikciId(),
                    ilac.getId(),
                    ilac.getAd(),
                    baslangicStok,
                    ilac.getAlisFiyati(),
                    toplam,
                    LocalDate.now()
            );
            gecmisRepo.save(conn, gecmis);
            logRepo.save(conn, "İLAÇ", "Yeni ilaç eklendi: " + ilac.getAd() + " (Stok: " + baslangicStok + ")");
            return ilac;
        });
    }

    public Ilac ilacGuncelle(Ilac ilac) {
        if (ilac == null || ValidationUtil.isBlank(ilac.getId())) {
            throw new IllegalArgumentException("Güncellenecek ilaç ID'si belirtilmelidir.");
        }
        if (ilacRepo.findById(ilac.getId()) == null) {
            throw new IllegalArgumentException("İlaç bulunamadı: " + ilac.getId());
        }
        validateIlac(ilac, true);

        return TransactionRunner.run(dbManager, "İlaç güncellenemedi", conn -> {
            ilacRepo.update(conn, ilac);
            logRepo.save(conn, "İLAÇ", "İlaç güncellendi: " + ilac.getAd() + " (" + ilac.getId() + ")");
            return ilac;
        });
    }

    public void ilacSil(String ilacId) {
        if (ValidationUtil.isBlank(ilacId)) {
            throw new IllegalArgumentException("Silinecek ilaç seçilmelidir.");
        }
        Ilac existing = ilacRepo.findById(ilacId);
        if (existing == null) {
            throw new IllegalArgumentException("İlaç bulunamadı: " + ilacId);
        }

        TransactionRunner.run(dbManager, "İlaç silinemedi", conn -> {
            ilacRepo.delete(conn, ilacId);
            logRepo.save(conn, "İLAÇ", "İlaç silindi: " + existing.getAd() + " (" + ilacId + ")");
            return null;
        });
    }

    public List<IlacView> getIlacViewList() {
        return ara(null);
    }

    public List<IlacView> ara(String query) {
        List<Ilac> ilaclar = ilacRepo.findAll();
        Map<String, Integer> stokMap = stokRepo.findAll().stream()
                .collect(Collectors.toMap(Stok::getIlacId, Stok::getMiktar));
        Map<String, String> tedarikciMap = tedarikciRepo.findAll().stream()
                .collect(Collectors.toMap(Tedarikci::getId, Tedarikci::getAd));

        String q = ValidationUtil.isBlank(query) ? "" : query.trim().toLowerCase(Locale.forLanguageTag("tr-TR"));

        return ilaclar.stream()
                .map(ilac -> new IlacView(
                        ilac.getId(),
                        ilac.getAd(),
                        ilac.getBarkod(),
                        ilac.getEtkenMadde(),
                        ilac.getTedarikciId(),
                        tedarikciMap.getOrDefault(ilac.getTedarikciId(), "Bilinmiyor"),
                        ilac.getAlisFiyati(),
                        ilac.getSatisFiyati(),
                        ilac.getSonKullanmaTarihi(),
                        stokMap.getOrDefault(ilac.getId(), 0)
                ))
                .filter(view -> q.isEmpty()
                        || contains(view.getId(), q)
                        || contains(view.getAd(), q)
                        || contains(view.getBarkod(), q)
                        || contains(view.getEtkenMadde(), q)
                        || contains(view.getTedarikciAdi(), q))
                .toList();
    }

    private void validateIlac(Ilac ilac, boolean isUpdate) {
        if (ilac == null) {
            throw new IllegalArgumentException("İlaç bilgisi boş olamaz.");
        }
        String ad = safeTrim(ilac.getAd());
        String barkod = safeTrim(ilac.getBarkod());
        String etken = safeTrim(ilac.getEtkenMadde());
        String tedarikciId = safeTrim(ilac.getTedarikciId());

        if (ad.length() < 2 || ad.length() > 50 || !ValidationUtil.hasLetter(ad)) {
            throw new IllegalArgumentException("İlaç adı 2-50 karakter uzunluğunda olmalı ve harf içermelidir.");
        }
        if (!ValidationUtil.isValidBarcode(barkod)) {
            throw new IllegalArgumentException("Barkod 5 ile 20 hane arasında sadece rakamlardan oluşmalıdır.");
        }
        if (etken.length() < 2 || etken.length() > 50 || !ValidationUtil.hasLetter(etken)) {
            throw new IllegalArgumentException("Etken madde 2-50 karakter uzunluğunda olmalı ve harf içermelidir.");
        }
        if (tedarikciId.isEmpty() || tedarikciRepo.findById(tedarikciId) == null) {
            throw new IllegalArgumentException("Geçerli bir tedarikçi seçilmelidir.");
        }

        Ilac existingByBarcode = ilacRepo.findByBarkod(barkod);
        if (existingByBarcode != null && (!isUpdate || !existingByBarcode.getId().equals(ilac.getId()))) {
            throw new IllegalArgumentException("Bu barkod numarası başka bir ilaçta kayıtlı: " + barkod);
        }

        if (ilac.getAlisFiyati() <= 0 || ilac.getSatisFiyati() <= 0) {
            throw new IllegalArgumentException("Alış ve satış fiyatları 0'dan büyük olmalıdır.");
        }
        if (ilac.getAlisFiyati() > 100000 || ilac.getSatisFiyati() > 200000) {
            throw new IllegalArgumentException("Girilen fiyatlar izin verilen üst sınırı aşıyor.");
        }
        if (ilac.getAlisFiyati() > ilac.getSatisFiyati()) {
            throw new IllegalArgumentException("Alış fiyatı, satış fiyatından yüksek olamaz.");
        }
        if (ilac.getSonKullanmaTarihi() == null) {
            throw new IllegalArgumentException("Son kullanma tarihi seçilmelidir.");
        }
        if (!isUpdate && ilac.getSonKullanmaTarihi().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Son kullanma tarihi geçmiş bir ilaç eklenemez.");
        }

        ilac.setAd(ad);
        ilac.setBarkod(barkod);
        ilac.setEtkenMadde(etken);
        ilac.setTedarikciId(tedarikciId);
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private static boolean contains(String field, String query) {
        return field != null && field.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query);
    }
}
