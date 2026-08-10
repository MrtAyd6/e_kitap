package com.ekitap.model;


import java.sql.Date;

public class Siparis {
    private int siparis_id;
    private int kullanici_id;
    private int kitap_id;
    private double siparis_tutar;
    private Date siparis_tarih;

    public int getSiparis_id() {
        return siparis_id;
    }

    public void setSiparis_id(int siparis_id) {
        this.siparis_id = siparis_id;
    }

    public int getKullanici_id() {
        return kullanici_id;
    }

    public void setKullanici_id(int kullanici_id) {
        this.kullanici_id = kullanici_id;
    }

    public int getKitap_id() {
        return kitap_id;
    }

    public void setKitap_id(int kitap_id) {
        this.kitap_id = kitap_id;
    }

    public double getSiparis_tutar() {
        return siparis_tutar;
    }

    public void setSiparis_tutar(double siparis_tutar) {
        this.siparis_tutar = siparis_tutar;
    }

    public java.sql.Date getSiparis_tarih() {
        return siparis_tarih;
    }

    public void setSiparis_tarih(Date siparis_tarih) {
        this.siparis_tarih = siparis_tarih;
    }
}
