package com.ekitap.model;

public class Kullanici {
    private int kullanici_id;
    private String kullanici_adi;
    private String kullanici_sifre;
    private String kullanici_isim;
    private double kullanici_bakiye;
    private String kullanici_rol;

    public Kullanici(){}

    public Kullanici(int kullanici_id, String kullanici_adi, String kullanici_sifre, String kullanici_isim, double kullanici_bakiye, String kullanici_rol){
        this.kullanici_id = kullanici_id;
        this.kullanici_adi = kullanici_adi;
        this.kullanici_sifre = kullanici_sifre;
        this.kullanici_isim = kullanici_isim;
        this.kullanici_bakiye = kullanici_bakiye;
        this.kullanici_rol = kullanici_rol;
    }

    public int getKullanici_id() {
        return kullanici_id;
    }

    public void setKullanici_id(int kullanici_id) {
        this.kullanici_id = kullanici_id;
    }

    public String getKullanici_adi() {
        return kullanici_adi;
    }

    public void setKullanici_adi(String kullanici_adi) {
        this.kullanici_adi = kullanici_adi;
    }

    public String getKullanici_sifre() {
        return kullanici_sifre;
    }

    public void setKullanici_sifre(String kullanici_sifre) {
        this.kullanici_sifre = kullanici_sifre;
    }

    public String getKullanici_isim() {
        return kullanici_isim;
    }

    public void setKullanici_isim(String kullanici_isim) {
        this.kullanici_isim = kullanici_isim;
    }

    public double getKullanici_bakiye() {
        return kullanici_bakiye;
    }

    public void setKullanici_bakiye(double kullanici_bakiye) {
        this.kullanici_bakiye = kullanici_bakiye;
    }

    public String getKullanici_rol(){ return kullanici_rol; }

    public void setKullanici_rol(String kullanici_rol){ this.kullanici_rol = kullanici_rol; }
}