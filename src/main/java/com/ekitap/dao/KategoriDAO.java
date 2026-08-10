package com.ekitap.dao;

import com.ekitap.model.Kategori;
import com.ekitap.util.Veritabani_Islemleri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO {

    public boolean kategoriEkle(Kategori kategori){
        String sql = "INSERT INTO kategori (Kategori_Adi) VALUES (?)";
        boolean basarili = false;

        try (
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setString(1,kategori.getKategori_adi());
            int etkilenenSatir = statement.executeUpdate();
            if(etkilenenSatir > 0){
                basarili = true;
                System.out.println("Kategori başarıyla eklendi...");
            }
        } catch (SQLException e) {
            System.out.println("Kategori eklenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean kategoriGuncelle(Kategori kategori){
        String sql = "UPDATE kategori SET Kategori_Adi = ? WHERE Kategori_Id = ?";
        boolean basarili = false;

        try (
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setString(1, kategori.getKategori_adi());
            statement.setInt(2, kategori.getKategori_id());

            int etkilenenSatir = statement.executeUpdate();
            if(etkilenenSatir > 0){
                basarili = true;
                System.out.println("Kategori başarıyla güncellendi...");
            }else {
                System.out.println("Güncellenecek kategori bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Kategori güncellenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean kategoriSil(int kategori_id){
        String sql = "DELETE FROM kategori WHERE Kategori_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setInt(1, kategori_id);

            int etkilenenSatir = statement.executeUpdate();
            if(etkilenenSatir > 0){
                basarili = true;
                System.out.println("Kategori başarıyla silindi...");
            }else {
                System.out.println("Silinecek kategori bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Kategori silinirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public List<Kategori> tumKategorileriGetir(){
        List<Kategori> kategoriListesi = new ArrayList<>();
        String sql = "SELECT * FROM kategori ORDER BY Kategori_Adi";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery();
                ) {
            while (rs.next()){
                Kategori kategori = new Kategori();

                kategori.setKategori_id(rs.getInt("Kategori_Id"));
                kategori.setKategori_adi(rs.getString("Kategori_Adi"));

                kategoriListesi.add(kategori);
            }

        } catch (SQLException e) {
            System.out.println("Kategoriler listlenirken bir hata oluştu: " + e.getMessage());
        }
        return kategoriListesi;
    }

    public Kategori kategoriGetir(int kategori_id){
        Kategori kategori = null;
        String sql = "SELECT * FROM kategori WHERE Kategori_Id = ?";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
        ){
            statement.setInt(1, kategori_id);

            try(
                    ResultSet rs = statement.executeQuery();
            ) {
                if (rs.next()){
                    kategori = new Kategori();
                    kategori.setKategori_id(rs.getInt("Kategori_Id"));
                    kategori.setKategori_adi(rs.getString("Kategori_Adi"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Kategori çekilirken bir hata oluştu: " + e.getMessage());
        }
        return kategori;
    }
}
