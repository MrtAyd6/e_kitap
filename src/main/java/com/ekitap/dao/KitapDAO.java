package com.ekitap.dao;

import com.ekitap.model.Kitap;
import com.ekitap.util.Veritabani_Islemleri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KitapDAO {
    public boolean kitapEkle(Kitap kitap){
        String sql = "INSERT INTO kitap (Kitap_Adi, Yazar_Id, Kategori_Id, Yayinevi_Id, " +
                "Sayfa_Sayisi, Stok_Sayisi, Fiyat, Aciklama) VALUES (?,?,?,?,?,?,?,?)";
        boolean basarili = false;

        try (
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setString(1,kitap.getKitap_adi());
            statement.setInt(2,kitap.getYazar_id());
            statement.setInt(3, kitap.getKategori_id());
            statement.setInt(4, kitap.getYayinevi_id());
            statement.setInt(5, kitap.getSayfa_sayisi());
            statement.setInt(6, kitap.getStok_sayisi());
            statement.setDouble(7, kitap.getFiyat());
            statement.setString(8, kitap.getAciklama());

            if(statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Kitap başarıyla eklendi...");
            }
        } catch (SQLException e) {
            System.out.println("Kitap eklenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean kitapGuncelle(Kitap kitap){
        String sql = "UPDATE kitap SET Kitap_Adi = ?, Yazar_Id = ?, Kategori_Id = ?, Yayinevi_Id = ?, Sayfa_Sayisi = ?, Stok_Sayisi = ?, Fiyat = ?, Aciklama = ? WHERE Kitap_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setString(1, kitap.getKitap_adi());
            statement.setInt(2, kitap.getYazar_id());
            statement.setInt(3, kitap.getKategori_id());
            statement.setInt(4, kitap.getYayinevi_id());
            statement.setInt(5, kitap.getSayfa_sayisi());
            statement.setInt(6, kitap.getStok_sayisi());
            statement.setDouble(7, kitap.getFiyat());
            statement.setString(8, kitap.getAciklama());
            statement.setInt(9, kitap.getKitap_id());

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Kitap başarıyla güncellendi...");
            }else {
                System.out.println("Güncellenecek kitap bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Kitap güncellenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }
    public boolean kitapSil(int kitap_id){
        String sql = "DELETE FROM kitap WHERE Kitap_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setInt(1,kitap_id);

            if(statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Kitap başarıyla silindi...");
            }else{
                System.out.println("Silinecek kitap bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Kitap silinirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public List<Kitap> tümKitaplariGetir(){
        List<Kitap> kitapListesi = new ArrayList<>();
        String sql = "SELECT * FROM kitap";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery();
                ) {
            while (rs.next()){
                Kitap kitap = new Kitap();

                kitap.setKitap_id(rs.getInt("Kitap_Id"));
                kitap.setKitap_adi(rs.getString("Kitap_Adi"));
                kitap.setYazar_id(rs.getInt("Yazar_Id"));
                kitap.setKategori_id(rs.getInt("Kategori_Id"));
                kitap.setYayinevi_id(rs.getInt("Yayinevi_Id"));
                kitap.setSayfa_sayisi(rs.getInt("Sayfa_Sayisi"));
                kitap.setStok_sayisi(rs.getInt("Stok_Sayisi"));
                kitap.setFiyat(rs.getDouble("Fiyat"));
                kitap.setAciklama(rs.getString("Aciklama"));

                kitapListesi.add(kitap);
            }
        } catch (SQLException e) {
            System.out.println("Kitaplar listelenirken bir hata oluştu: " + e.getMessage());
        }

        return kitapListesi;
    }

    public Kitap kitapGetir(int kitap_id){
        Kitap kitap = null;
        String sql = "SELECT * FROM kitap WHERE Kitap_Id = ?";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ){
            statement.setInt(1, kitap_id);

            try(
                    ResultSet rs = statement.executeQuery();
                    ){
                if (rs.next()){
                    kitap = new Kitap();
                    kitap.setKitap_id(rs.getInt("Kitap_Id"));
                    kitap.setKitap_adi(rs.getString("Kitap_Adi"));
                    kitap.setYazar_id(rs.getInt("Yazar_Id"));
                    kitap.setKategori_id(rs.getInt("Kategori_Id"));
                    kitap.setYayinevi_id(rs.getInt("Yayinevi_Id"));
                    kitap.setSayfa_sayisi(rs.getInt("Sayfa_Sayisi"));
                    kitap.setStok_sayisi(rs.getInt("Stok_Sayisi"));
                    kitap.setFiyat(rs.getDouble("Fiyat"));
                    kitap.setAciklama(rs.getString("Aciklama"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Kitap çekilirken bir hata oluştu: " + e.getMessage());
        }

        return kitap;
    }

    public boolean stokAzalt(int kitapId, int miktar){
        String sql = "UPDATE kitap SET Stok_Sayisi = Stok_Sayisi - ? WHERE Kitap_Id = ? AND Stok_Sayisi >= ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setInt(1, miktar);
            statement.setInt(2, kitapId);
            statement.setInt(3, miktar);    //Stok miktardan az değilse güncelle

            if (statement.executeUpdate() > 0){
                basarili = true;
            }
        }catch (SQLException e){
            System.out.println("Stok azaltılırken hata: " + e.getMessage());
        }
        return basarili;
    }

    public boolean topluIndirimUygula(int yuzde){
        String sql = "UPDATE kitap SET Fiyat = Fiyat - (Fiyat * (? / 100.0))";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ){
            statement.setDouble(1, yuzde);

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Tüm kitaplara %" + yuzde + " indirim uygulandı.");
            }
        }catch (SQLException e){
            System.out.println("İndirim uygulanırken hata: " + e.getMessage());
        }
        return basarili;
    }
}
