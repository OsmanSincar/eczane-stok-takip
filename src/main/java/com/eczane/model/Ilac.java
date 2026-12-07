package com.eczane.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * İlaç varlık modeli.
 */
public class Ilac {

    private String id;
    private String ad;
    private String barkod;
    private String etkenMadde;
    private String tedarikciId;
    private double alisFiyati;
    private double satisFiyati;
    private LocalDate sonKullanmaTarihi;

    public Ilac() {
    }

    public Ilac(String id,
                String ad,
                String barkod,
                String etkenMadde,
                String tedarikciId,
                double alisFiyati,
                double satisFiyati,
                LocalDate sonKullanmaTarihi) {
        this.id = id;
        this.ad = ad;
        this.barkod = barkod;
        this.etkenMadde = etkenMadde;
        this.tedarikciId = tedarikciId;
        this.alisFiyati = alisFiyati;
        this.satisFiyati = satisFiyati;
        this.sonKullanmaTarihi = sonKullanmaTarihi;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getBarkod() {
        return barkod;
    }

    public void setBarkod(String barkod) {
        this.barkod = barkod;
    }

    public String getEtkenMadde() {
        return etkenMadde;
    }

    public void setEtkenMadde(String etkenMadde) {
        this.etkenMadde = etkenMadde;
    }

    public String getTedarikciId() {
        return tedarikciId;
    }

    public void setTedarikciId(String tedarikciId) {
        this.tedarikciId = tedarikciId;
    }

    public double getAlisFiyati() {
        return alisFiyati;
    }

    public void setAlisFiyati(double alisFiyati) {
        this.alisFiyati = alisFiyati;
    }

    public double getSatisFiyati() {
        return satisFiyati;
    }

    public void setSatisFiyati(double satisFiyati) {
        this.satisFiyati = satisFiyati;
    }

    public LocalDate getSonKullanmaTarihi() {
        return sonKullanmaTarihi;
    }

    public void setSonKullanmaTarihi(LocalDate sonKullanmaTarihi) {
        this.sonKullanmaTarihi = sonKullanmaTarihi;
    }

    @Override
    public String toString() {
        if (ad == null) {
            return "";
        }
        return barkod != null && !barkod.isEmpty() ? ad + " (" + barkod + ")" : ad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ilac that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
