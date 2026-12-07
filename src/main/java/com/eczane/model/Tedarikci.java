package com.eczane.model;

import java.util.Objects;

/**
 * Tedarikçi varlık modeli.
 */
public class Tedarikci {

    private String id;
    private String ad;
    private String telefon;
    private String adres;
    private String email;
    private String yetkili;

    public Tedarikci() {
    }

    public Tedarikci(String id, String ad, String telefon, String adres, String email, String yetkili) {
        this.id = id;
        this.ad = ad;
        this.telefon = telefon;
        this.adres = adres;
        this.email = email;
        this.yetkili = yetkili;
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

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getYetkili() {
        return yetkili;
    }

    public void setYetkili(String yetkili) {
        this.yetkili = yetkili;
    }

    @Override
    public String toString() {
        return ad != null ? ad : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tedarikci that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
