package com.eczane.model;

import java.time.LocalDate;

/**
 * Satış işlemi varlık modeli.
 */
public class Satis {

    private String id;
    private String ilacId;
    private String ilacAdiSnapshot;
    private int adet;
    private double birimFiyat;
    private double toplamFiyat;
    private LocalDate tarih;

    public Satis() {
    }

    public Satis(String id,
                 String ilacId,
                 String ilacAdiSnapshot,
                 int adet,
                 double birimFiyat,
                 double toplamFiyat,
                 LocalDate tarih) {
        this.id = id;
        this.ilacId = ilacId;
        this.ilacAdiSnapshot = ilacAdiSnapshot;
        this.adet = adet;
        this.birimFiyat = birimFiyat;
        this.toplamFiyat = toplamFiyat;
        this.tarih = tarih;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIlacId() {
        return ilacId;
    }

    public void setIlacId(String ilacId) {
        this.ilacId = ilacId;
    }

    public String getIlacAdiSnapshot() {
        return ilacAdiSnapshot;
    }

    public void setIlacAdiSnapshot(String ilacAdiSnapshot) {
        this.ilacAdiSnapshot = ilacAdiSnapshot;
    }

    public int getAdet() {
        return adet;
    }

    public void setAdet(int adet) {
        this.adet = adet;
    }

    public double getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(double birimFiyat) {
        this.birimFiyat = birimFiyat;
    }

    public double getToplamFiyat() {
        return toplamFiyat;
    }

    public void setToplamFiyat(double toplamFiyat) {
        this.toplamFiyat = toplamFiyat;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        this.tarih = tarih;
    }
}
