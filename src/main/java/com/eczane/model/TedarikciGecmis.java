package com.eczane.model;

import java.time.LocalDate;

/**
 * Tedarikçi alım geçmişi varlık modeli.
 */
public class TedarikciGecmis {

    private String id;
    private String tedarikciId;
    private String ilacId;
    private String ilacAdiSnapshot;
    private int adet;
    private double alisFiyati;
    private double toplam;
    private LocalDate tarih;

    public TedarikciGecmis() {
    }

    public TedarikciGecmis(String id,
                           String tedarikciId,
                           String ilacId,
                           String ilacAdiSnapshot,
                           int adet,
                           double alisFiyati,
                           double toplam,
                           LocalDate tarih) {
        this.id = id;
        this.tedarikciId = tedarikciId;
        this.ilacId = ilacId;
        this.ilacAdiSnapshot = ilacAdiSnapshot;
        this.adet = adet;
        this.alisFiyati = alisFiyati;
        this.toplam = toplam;
        this.tarih = tarih;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTedarikciId() {
        return tedarikciId;
    }

    public void setTedarikciId(String tedarikciId) {
        this.tedarikciId = tedarikciId;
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

    public double getAlisFiyati() {
        return alisFiyati;
    }

    public void setAlisFiyati(double alisFiyati) {
        this.alisFiyati = alisFiyati;
    }

    public double getToplam() {
        return toplam;
    }

    public void setToplam(double toplam) {
        this.toplam = toplam;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        this.tarih = tarih;
    }
}
