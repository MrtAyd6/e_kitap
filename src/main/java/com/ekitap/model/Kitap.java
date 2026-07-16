package com.ekitap.model;

public class Kitap {
    private int kitap_id;
    private String kitap_adi;
    private int yazar_id;
    private int kategori_id;
    private int yayinevi_id;
    private int sayfa_sayisi;
    private int stok_sayisi;
    private double fiyat;
    private String aciklama;

    public Kitap(){}

    public Kitap(String kitap_adi, int yazar_id, int kategori_id, int yayinevi_id, int sayfa_sayisi, int stok_sayisi, double fiyat, String aciklama){
        this.kitap_adi = kitap_adi;
        this.yazar_id = yazar_id;
        this.kategori_id = kategori_id;
        this.yayinevi_id = yayinevi_id;
        this.sayfa_sayisi = sayfa_sayisi;
        this.stok_sayisi = stok_sayisi;
        this.fiyat = fiyat;
        this.aciklama = aciklama;
    }

    public Kitap(int kitap_id, String kitap_adi, int yazar_id, int kategori_id, int yayinevi_id, int sayfa_sayisi, int stok_sayisi, double fiyat, String aciklama){
        this.kitap_id = kitap_id;
        this.kitap_adi = kitap_adi;
        this.yazar_id = yazar_id;
        this.kategori_id = kategori_id;
        this.yayinevi_id = yayinevi_id;
        this.sayfa_sayisi = sayfa_sayisi;
        this.stok_sayisi = stok_sayisi;
        this.fiyat = fiyat;
        this.aciklama = aciklama;
    }

    public int getKitap_id() {
        return kitap_id;
    }

    public void setKitap_id(int kitap_id) {
        this.kitap_id = kitap_id;
    }

    public String getKitap_adi() {
        return kitap_adi;
    }

    public void setKitap_adi(String kitap_adi) {
        this.kitap_adi = kitap_adi;
    }

    public int getYazar_id() {
        return yazar_id;
    }

    public void setYazar_id(int yazar_id) {
        this.yazar_id = yazar_id;
    }

    public int getKategori_id() {
        return kategori_id;
    }

    public void setKategori_id(int kategori_id) {
        this.kategori_id = kategori_id;
    }

    public int getYayinevi_id() {
        return yayinevi_id;
    }

    public void setYayinevi_id(int yayinevi_id) {
        this.yayinevi_id = yayinevi_id;
    }

    public int getSayfa_sayisi() {
        return sayfa_sayisi;
    }

    public void setSayfa_sayisi(int sayfa_sayisi) {
        this.sayfa_sayisi = sayfa_sayisi;
    }

    public int getStok_sayisi() {
        return stok_sayisi;
    }

    public void setStok_sayisi(int stok_sayisi) {
        this.stok_sayisi = stok_sayisi;
    }

    public double getFiyat() {
        return fiyat;
    }

    public void setFiyat(double fiyat) {
        this.fiyat = fiyat;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }
}
