package com.eczane.service;

import com.eczane.database.DatabaseManager;
import com.eczane.model.Tedarikci;
import com.eczane.repository.LogRepository;
import com.eczane.repository.TedarikciRepository;
import com.eczane.util.ValidationUtil;

import java.util.List;
import java.util.Locale;

/**
 * Tedarikçi iş kuralları ve doğrulamalarını yöneten servis sınıfı.
 */
public class TedarikciService {

    private final DatabaseManager dbManager;
    private final TedarikciRepository tedarikciRepo;
    private final LogRepository logRepo;

    public TedarikciService(DatabaseManager dbManager,
                            TedarikciRepository tedarikciRepo,
                            LogRepository logRepo) {
        this.dbManager = dbManager;
        this.tedarikciRepo = tedarikciRepo;
        this.logRepo = logRepo;
    }

    public List<Tedarikci> getAll() {
        return tedarikciRepo.findAll();
    }

    public Tedarikci findById(String id) {
        return tedarikciRepo.findById(id);
    }

    public List<Tedarikci> ara(String query) {
        List<Tedarikci> all = tedarikciRepo.findAll();
        if (ValidationUtil.isBlank(query)) {
            return all;
        }
        String q = query.trim().toLowerCase(Locale.forLanguageTag("tr-TR"));
        return all.stream()
                .filter(t -> contains(t.getId(), q)
                        || contains(t.getAd(), q)
                        || contains(t.getTelefon(), q)
                        || contains(t.getEmail(), q)
                        || contains(t.getAdres(), q)
                        || contains(t.getYetkili(), q))
                .toList();
    }

    public Tedarikci ekle(Tedarikci tedarikci) {
        validateAndNormalize(tedarikci);
        tedarikci.setId(null);

        return TransactionRunner.run(dbManager, "Tedarikçi eklenemedi", conn -> {
            tedarikciRepo.save(conn, tedarikci);
            logRepo.save(conn, "TEDARİKÇİ", "Yeni tedarikçi eklendi: " + tedarikci.getAd() + " (" + tedarikci.getId() + ")");
            return tedarikci;
        });
    }

    public Tedarikci guncelle(Tedarikci tedarikci) {
        if (tedarikci == null || ValidationUtil.isBlank(tedarikci.getId())) {
            throw new IllegalArgumentException("Güncellenecek tedarikçi ID'si belirtilmelidir.");
        }
        if (tedarikciRepo.findById(tedarikci.getId()) == null) {
            throw new IllegalArgumentException("Tedarikçi bulunamadı: " + tedarikci.getId());
        }
        validateAndNormalize(tedarikci);

        return TransactionRunner.run(dbManager, "Tedarikçi güncellenemedi", conn -> {
            tedarikciRepo.update(conn, tedarikci);
            logRepo.save(conn, "TEDARİKÇİ", "Tedarikçi güncellendi: " + tedarikci.getAd() + " (" + tedarikci.getId() + ")");
            return tedarikci;
        });
    }

    public void sil(String id) {
        if (ValidationUtil.isBlank(id)) {
            throw new IllegalArgumentException("Tedarikçi seçilmelidir.");
        }
        Tedarikci existing = tedarikciRepo.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Tedarikçi bulunamadı: " + id);
        }
        if (tedarikciRepo.hasLinkedMedicines(id)) {
            throw new IllegalStateException("Bu tedarikçiye bağlı ilaçlar bulunduğu için silinemez.");
        }

        TransactionRunner.run(dbManager, "Tedarikçi silinemedi", conn -> {
            tedarikciRepo.delete(conn, id);
            logRepo.save(conn, "TEDARİKÇİ", "Tedarikçi silindi: " + existing.getAd() + " (" + id + ")");
            return null;
        });
    }

    private void validateAndNormalize(Tedarikci t) {
        if (t == null) {
            throw new IllegalArgumentException("Tedarikçi bilgisi boş olamaz.");
        }
        String ad = safeTrim(t.getAd());
        String telefon = safeTrim(t.getTelefon());
        String adres = safeTrim(t.getAdres());
        String email = safeTrim(t.getEmail());
        String yetkili = safeTrim(t.getYetkili());

        if (ad.length() < 2 || ad.length() > 80) {
            throw new IllegalArgumentException("Tedarikçi adı 2 ile 80 karakter arasında olmalıdır.");
        }
        if (!ValidationUtil.isValidPhone(telefon)) {
            throw new IllegalArgumentException("Geçersiz telefon numarası! En az 10 haneli geçerli bir numara giriniz.");
        }
        if (!email.isEmpty() && !ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Geçersiz e-posta adresi formatı.");
        }
        if (adres.isEmpty()) {
            throw new IllegalArgumentException("Adres alanı boş bırakılamaz.");
        }

        t.setAd(ad);
        t.setTelefon(telefon);
        t.setAdres(adres);
        t.setEmail(email);
        t.setYetkili(yetkili);
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private static boolean contains(String field, String query) {
        return field != null && field.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query);
    }
}
