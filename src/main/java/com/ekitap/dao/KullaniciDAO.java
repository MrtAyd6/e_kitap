package com.ekitap.dao;

import com.ekitap.model.Kullanici;
import com.ekitap.util.Veritabani_Islemleri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KullaniciDAO {

    public boolean kullaniciEkle(Kullanici kullanici){
        String sql = "INSERT INTO kullanici (Kullanici_Adi, Kullanici_Sifre, Kullanici_Isim, Kullanici_Bakiye) VALUES (?,?,?,?)";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setString(1, kullanici.getKullanici_adi());
            statement.setString(2, kullanici.getKullanici_sifre());
            statement.setString(3, kullanici.getKullanici_isim());
            statement.setDouble(4, kullanici.getKullanici_bakiye());

            if(statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Kullanici basarıyla eklendi...");
            }
        } catch (SQLException e) {
            System.out.println("Kullanici eklenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean kullaniciGuncelle(Kullanici kullanici){
        String sql = "UPDATE kullanici SET Kullanici_Adi = ?, Kullanici_Sifre = ?, Kullanici_Isim = ?, Kullanici_Bakiye = ? WHERE  Kullanici_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {

            statement.setString(1, kullanici.getKullanici_adi());
            statement.setString(2, kullanici.getKullanici_sifre());
            statement.setString(3, kullanici.getKullanici_isim());
            statement.setDouble(4, kullanici.getKullanici_bakiye());
            statement.setInt(5, kullanici.getKullanici_id());

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Kullanici başarıyla güncellendi...");
            }else{
                System.out.println("Güncellenecek kullanıcı bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Kullanıcı güncellenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean kullaniciSil(int kullanici_id){
        String sql = "DELETE FROM kullanici WHERE Kullanici_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setInt(1, kullanici_id);

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Kullanıcı başarıyla silindi...");
            }else {
                System.out.println("Silinecek kullanıcı bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Kullanıcı silinirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public List<Kullanici> tumKullanicilariGetir(){
        List<Kullanici> kullaniciListesi = new ArrayList<>();
        String sql = "SELECT * FROM kullanici";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery();
                ) {
            while (rs.next()){
                Kullanici kullanici = new Kullanici();

                kullanici.setKullanici_id(rs.getInt("Kullanici_Id"));
                kullanici.setKullanici_adi(rs.getString("Kullanici_Adi"));
                kullanici.setKullanici_sifre(rs.getString("Kullanici_Sifre"));
                kullanici.setKullanici_isim(rs.getString("Kullanici_Isim"));
                kullanici.setKullanici_bakiye(rs.getDouble("Kullanici_Bakiye"));
                kullanici.setKullanici_rol(rs.getString("Kullanici_Rol"));

                kullaniciListesi.add(kullanici);
            }
        } catch (SQLException e) {
            System.out.println("Kullanıcılar listelenirken bir hata oluştu: " + e.getMessage());
        }
        return kullaniciListesi;
    }

    public Kullanici kullaniciGetir(int kullaniciId){
        String sql = "SELECT * FROM kullanici WHERE Kullanici_Id = ?";
        Kullanici kullanici = null;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setInt(1, kullaniciId);

            try(ResultSet rs = statement.executeQuery()){
                if(rs.next()){
                    kullanici = new Kullanici();
                    kullanici.setKullanici_id(rs.getInt("Kullanici_Id"));
                    kullanici.setKullanici_adi(rs.getString("Kullanici_Adi"));
                    kullanici.setKullanici_sifre(rs.getString("Kullanici_Sifre"));
                    kullanici.setKullanici_isim(rs.getString("Kullanici_Isim"));
                    kullanici.setKullanici_bakiye(rs.getDouble("Kullanici_Bakiye"));
                    kullanici.setKullanici_rol(rs.getString("Kullanici_Rol"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Kullanıcı getirilirken bir hata oluştu: " + e.getMessage());
        }
        return kullanici;
    }

    public Kullanici girisYap(String girilenAd, String girilenSifre){
        String sql = "SELECT * FROM kullanici WHERE Kullanici_Adi = ? AND Kullanici_Sifre = ?";
        Kullanici bulunanKullanici = null;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ) {
            statement.setString(1, girilenAd);
            statement.setString(2, girilenSifre);

            try( ResultSet rs = statement.executeQuery() ) {
                if(rs.next()){
                    bulunanKullanici = new Kullanici();
                    bulunanKullanici.setKullanici_id(rs.getInt("Kullanici_Id"));
                    bulunanKullanici.setKullanici_adi(rs.getString("Kullanici_Adi"));
                    bulunanKullanici.setKullanici_sifre(rs.getString("Kullanici_Sifre"));
                    bulunanKullanici.setKullanici_isim(rs.getString("Kullanici_Isim"));
                    bulunanKullanici.setKullanici_bakiye(rs.getDouble("Kullanici_Bakiye"));
                    bulunanKullanici.setKullanici_rol(rs.getString("Kullanici_Rol"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Giriş işlemi sırasında hata oluştu: " + e.getMessage());
        }
        return bulunanKullanici;    //Bulunamazsa null döner
    }

    public boolean kayitOl(Kullanici kullanici){
        String sql = "INSERT INTO kullanici (Kullanici_Adi, Kullanici_Sifre, Kullanici_Isim, Kullanici_Rol) VALUES (?, ?, ?, ?)";
        boolean kayitBasarili = false;

        try( Connection connection = Veritabani_Islemleri.dbBaglanti();
             PreparedStatement statement = connection.prepareStatement(sql);
        ){
            statement.setString(1, kullanici.getKullanici_adi());
            statement.setString(2, kullanici.getKullanici_sifre());
            statement.setString(3, kullanici.getKullanici_isim());
            statement.setString(4, kullanici.getKullanici_rol());

            int etkienenSatir = statement.executeUpdate();

            if (etkienenSatir > 0){
                kayitBasarili = true;
            }
        } catch (SQLException e){
            System.out.println("Kullanıcı kaydedilirken veritabanı hatası oluştu: " + e.getMessage());
            e.printStackTrace();
        }
        return kayitBasarili;
    }

    public boolean sifreDegistir(int kullaniciId, String mevcutSifre, String yeniSifre){
        //Önce mevcut sifreyi kontrol et
        String kontrolSql = "SELECT Kullanici_Id FROM kullanici WHERE Kullanici_Id = ? AND Kullanici_Sifre = ?";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(kontrolSql);
                ) {
            statement.setInt(1, kullaniciId);
            statement.setString(2, mevcutSifre);

            try(ResultSet rs = statement.executeQuery()){
                if(!rs.next()){
                    //Mevcut şifre yanlış
                    System.out.println("Mevcut şifre hatalı.");
                    return false;
                }
            }
        } catch (SQLException e){
            System.out.println("Şifre kontrol edilirken hata oluştu: " + e.getMessage());
            return false;
        }

        //Mevcut şifre doğruysa yeni şifreyi güncelle
        String updateSql = "UPDATE kullanici SET Kullanici_Sifre = ? WHERE Kullanici_Id = ?";
        try(
                Connection connection2 = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement updateStatement = connection2.prepareStatement(updateSql);
                ){
            updateStatement.setString(1, yeniSifre);
            updateStatement.setInt(2, kullaniciId);

            if (updateStatement.executeUpdate() > 0){
                System.out.println("Şifre başarıyla güncellendi.");
                return true;
            }
        } catch (SQLException e){
            System.out.println("Şifre güncellenirken hata oluştu: " + e.getMessage());
        }
        return false;
    }
}