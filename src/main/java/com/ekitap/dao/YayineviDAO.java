package com.ekitap.dao;

import com.ekitap.model.Yayinevi;
import com.ekitap.util.Veritabani_Islemleri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class YayineviDAO {

    public boolean yayineviEkle(Yayinevi yayinevi){
        String sql = "INSERT INTO yayinevi (Yayinevi_Adi, Yayinevi_Mail) VALUES (?,?)";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setString(1, yayinevi.getYayinevi_adi());
            statement.setString(2, yayinevi.getYayinevi_mail());

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Yayinevi başarıyla eklendi...");
            }
        } catch (SQLException e) {
            System.out.println("Yayinevi eklenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean yayineviGuncelle(Yayinevi yayinevi){
        String sql = "UPDATE yayinevi SET Yayinevi_Adi = ?, Yayinevi_Mail = ? WHERE Yayinevi_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setString(1, yayinevi.getYayinevi_adi());
            statement.setString(2, yayinevi.getYayinevi_mail());
            statement.setInt(3, yayinevi.getYayinevi_id());

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Yayinevi başarıyla güncellendi...");
            }else {
                System.out.println("Güncellenecek yayınevi bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Yayınevi güncellenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean yayineviSil(int yayinevi_id){
        String sql = "DELETE FROM yayinevi WHERE Yayinevi_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1,yayinevi_id);

            if (statement.executeUpdate() > 0 ){
                basarili = true;
                System.out.println("Yayınevi başarıyla silindi...");
            }else {
                System.out.println("Silinecek yayınevi bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Yayinevi silinirken bir hata oluştu...");
        }
        return basarili;
    }

    public List<Yayinevi> tumYayinevleriniGetir(){
        List<Yayinevi> yayineviListesi = new ArrayList<>();
        String sql = "SELECT * FROM yayinevi ORDER BY Yayinevi_Adi";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery();
                ) {
            while (rs.next()){
                Yayinevi yayinevi = new Yayinevi();

                yayinevi.setYayinevi_id(rs.getInt("Yayinevi_Id"));
                yayinevi.setYayinevi_adi(rs.getString("Yayinevi_Adi"));
                yayinevi.setYayinevi_mail(rs.getString("Yayinevi_Mail"));

                yayineviListesi.add(yayinevi);
            }
        } catch (SQLException e) {
            System.out.println("Yayinevleri listlenirken bir hata oluştu: " + e.getMessage());
        }
        return yayineviListesi;
    }

    public Yayinevi yayineviGetir(int yayinevi_id){
        Yayinevi yayinevi = null;
        String sql = "SELECT * FROM yayinevi WHERE Yayinevi_Id = ?";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
        ){
            statement.setInt(1, yayinevi_id);

            try(
                    ResultSet rs = statement.executeQuery();
            ) {
                if (rs.next()){
                    yayinevi = new Yayinevi();
                    yayinevi.setYayinevi_id(rs.getInt("Yayinevi_Id"));
                    yayinevi.setYayinevi_adi(rs.getString("Yayinevi_Adi"));
                    yayinevi.setYayinevi_mail(rs.getString("Yayinevi_Mail"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Yayinevi çekilirken bir hata oluştu: " + e.getMessage());
        }
        return yayinevi;
    }
}
