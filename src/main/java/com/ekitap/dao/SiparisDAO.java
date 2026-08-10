package com.ekitap.dao;

import com.ekitap.model.Siparis;
import com.ekitap.util.Veritabani_Islemleri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SiparisDAO {

    public boolean siparisEkle(Siparis siparis){
        String sql = "INSERT INTO siparis (Kullanici_Id, Kitap_Id, Siparis_Tutar, Siparis_Tarih) VALUES (?,?,?,?)";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setInt(1, siparis.getKullanici_id());
            statement.setInt(2, siparis.getKitap_id());
            statement.setDouble(3, siparis.getSiparis_tutar());
            statement.setDate(4, siparis.getSiparis_tarih());

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Sipariş başarıyla eklendi...");
            }
        } catch (SQLException e) {
            System.out.println("Sipariş eklenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean siparisGuncelle(Siparis siparis){
        String sql = "UPDATE siparis SET Kullanici_Id = ?, Kitap_Id = ?, Siparis_Tutar = ?, Siparis_Tarih = ? WHERE Siparis_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setInt(1, siparis.getKullanici_id());
            statement.setInt(2, siparis.getKitap_id());
            statement.setDouble(3, siparis.getSiparis_tutar());
            statement.setDate(4, siparis.getSiparis_tarih());
            statement.setInt(5, siparis.getSiparis_id());

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Sipariş başarıyla güncellendi...");
            }else {
                System.out.println("Güncellenecek sipariş bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Sipariş güncellenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean siparisSil(int siparis_id){
        String sql = "DELETE FROM siparis WHERE Siparis_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setInt(1, siparis_id);

            if (statement.executeUpdate() > 0 ){
                basarili = true;
                System.out.println("Sipariş başarıyla silindi...");
            }else {
                System.out.println("Silinecek sipariş bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Sipariş silinirken bir hata oluştu...");
        }
        return basarili;
    }

    public List<Siparis> tumSiparisleriGetir(){
        List<Siparis> siparisListesi = new ArrayList<>();
        String sql = "SELECT * FROM siparis";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery();
                ) {
            while (rs.next()){
                Siparis siparis = new Siparis();

                siparis.setSiparis_id(rs.getInt("Siparis_Id"));
                siparis.setKullanici_id(rs.getInt("Kullanici_Id"));
                siparis.setKitap_id(rs.getInt("Kitap_Id"));
                siparis.setSiparis_tutar(rs.getDouble("Siparis_Tutar"));
                siparis.setSiparis_tarih(rs.getDate("Siparis_Tarih"));

                siparisListesi.add(siparis);
            }
        } catch (SQLException e) {
            System.out.println("Siparisler listelenirken bir hata oluştu: " + e.getMessage());
        }
        return siparisListesi;
    }

    public List<Siparis> kullanicininSiparisleriniGetir(int kullaniciId){
        List<Siparis> siparisListesi = new ArrayList<>();
        String sql = "SELECT * FROM siparis WHERE Kullanici_Id = ? ORDER BY Siparis_Tarih DESC";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ){
            statement.setInt(1, kullaniciId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()){
                    Siparis siparis = new Siparis();
                    siparis.setSiparis_id(rs.getInt("Siparis_Id"));
                    siparis.setKullanici_id(rs.getInt("Kullanici_Id"));
                    siparis.setKitap_id(rs.getInt("Kitap_Id"));
                    siparis.setSiparis_tutar(rs.getDouble("Siparis_Tutar"));
                    siparis.setSiparis_tarih(rs.getDate("Siparis_Tarih"));
                    siparisListesi.add(siparis);
                }
            }
        }catch (SQLException e){
            System.out.println("Kullanıcının siparişleri çekilirken hata: " + e.getMessage());
        }
        return siparisListesi;
    }
}
