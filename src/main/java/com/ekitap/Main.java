package com.ekitap;

import com.ekitap.dao.KategoriDAO;
import com.ekitap.dao.KitapDAO;
import com.ekitap.model.Kategori;
import com.ekitap.model.Kitap;

public class Main {
    public static void main(String[] args) {
        KategoriDAO kategoriDAO = new KategoriDAO();

        /*
        //Kategori ekle
        Kategori yeniKategori = new Kategori("asdasd");
        kategoriDAO.kategoriEkle(yeniKategori);
        */
        /*
        //Kategori güncelle
        Kategori guncellenecekKategori = new Kategori(21,"dsadsa");
        kategoriDAO.kategoriGuncelle(guncellenecekKategori);
        */
        /*
        //Kategori sil
        kategoriDAO.kategoriSil(21);
        */


        KitapDAO kitapDAO = new KitapDAO();
        /*
        //Kitap ekle
        Kitap yeniKitap = new Kitap("asd", 5, 5, 5, 55, 5, 55.5, "asdasd");
        kitapDAO.kitapEkle(yeniKitap);
        */
        /*
        //Kitap güncelle
        Kitap guncellenecekKitap = new Kitap(201, "asd", 6, 6, 6, 666, 66, 66.66, "asdasdasd");
        kitapDAO.kitapGuncelle(guncellenecekKitap);
        */

        //Kitap sil
        //kitapDAO.kitapSil(201);
    }

}
//abstrack model inherit encapsulation
//kategrori ve kitap sınıfı
// kategori ekle kategori sil falann filan