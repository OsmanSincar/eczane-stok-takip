package com.eczane.model;

/**
 * Sistem etkinlik kaydı (audit log) modeli.
 */
public class KullanimLog {

    private long id;
    private String islemTuru;
    private String mesaj;
    private String tarih;

    public KullanimLog() {
    }

    public KullanimLog(long id, String islemTuru, String mesaj, String tarih) {
        this.id = id;
        this.islemTuru = islemTuru;
        this.mesaj = mesaj;
        this.tarih = tarih;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getIslemTuru() {
        return islemTuru;
    }

    public void setIslemTuru(String islemTuru) {
        this.islemTuru = islemTuru;
    }

    public String getMesaj() {
        return mesaj;
    }

    public void setMesaj(String mesaj) {
        this.mesaj = mesaj;
    }

    public String getTarih() {
        return tarih;
    }

    public void setTarih(String tarih) {
        this.tarih = tarih;
    }

    @Override
    public String toString() {
        return "[" + tarih + "] " + islemTuru + ": " + mesaj;
    }
}
