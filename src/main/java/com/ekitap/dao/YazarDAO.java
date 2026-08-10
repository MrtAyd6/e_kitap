package com.ekitap.dao;

import com.ekitap.model.Yazar;
import com.ekitap.util.Veritabani_Islemleri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class YazarDAO {

    public boolean yazarEkle(Yazar yazar){
        String sql = "INSERT INTO yazar (Yazar_Adi, Biyografi) VALUES (?,?)";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setString(1, yazar.getYazar_adi());
            statement.setString(2, yazar.getBiyografi());

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Yazar başarıyla eklendi...");
            }
        } catch (SQLException e) {
            System.out.println("Yazar eklenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean yazarGuncelle(Yazar yazar){
        String sql = "UPDATE yazar SET Yazar_Adi = ?, Biyografi = ? WHERE Yazar_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setString(1, yazar.getYazar_adi());
            statement.setString(2, yazar.getBiyografi());
            statement.setInt(3, yazar.getYazar_id());

            if (statement.executeUpdate() > 0){
                basarili = true;
                System.out.println("Yazar başarıyla güncellendi...");
            }else {
                System.out.println("Güncellenecek yazar bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Yazar güncellenirken bir hata oluştu: " + e.getMessage());
        }
        return basarili;
    }

    public boolean yazarSil(int yazar_id){
        String sql = "DELETE FROM yazar WHERE Yazar_Id = ?";
        boolean basarili = false;

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, yazar_id);

            if (statement.executeUpdate() > 0 ){
                basarili = true;
                System.out.println("Yazar başarıyla silindi...");
            }else {
                System.out.println("Silinecek yazar bulunamadı...");
            }
        } catch (SQLException e) {
            System.out.println("Yazar silinirken bir hata oluştu...");
        }
        return basarili;
    }

    public List<Yazar> tumYazarlariGetir(){
        List<Yazar> yazarListesi = new ArrayList<>();
        String sql = "SELECT * FROM yazar ORDER BY Yazar_Adi";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery();
                ) {
            while (rs.next()){
                Yazar yazar = new Yazar();

                yazar.setYazar_id(rs.getInt("Yazar_Id"));
                yazar.setYazar_adi(rs.getString("Yazar_Adi"));
                yazar.setBiyografi(rs.getString("Biyografi"));

                yazarListesi.add(yazar);
            }
        } catch (SQLException e) {
            System.out.println("Yazarlar listelenirken bir hata oluştu: " + e.getMessage());
        }
        return yazarListesi;
    }

    public Yazar yazarGetir(int yazar_id){
        Yazar yazar = null;
        String sql = "SELECT * FROM yazar WHERE Yazar_Id = ?";

        try(
                Connection connection = Veritabani_Islemleri.dbBaglanti();
                PreparedStatement statement = connection.prepareStatement(sql);
                ){
            statement.setInt(1, yazar_id);

            try(
                    ResultSet rs = statement.executeQuery();
                    ) {
                if (rs.next()){
                    yazar = new Yazar();
                    yazar.setYazar_id(rs.getInt("Yazar_Id"));
                    yazar.setYazar_adi(rs.getString("Yazar_Adi"));
                    yazar.setBiyografi(rs.getString("Biyografi"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Yazar çekilirken bir hata oluştu: " + e.getMessage());
        }
        return yazar;
    }
}
