package com.ekitap.dao;

import com.ekitap.model.Siparis;
import com.ekitap.util.Veritabani_Islemleri;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SiparisDAO {

    public boolean siparisEkle(int kullaniciId, List<Integer> kitapIdleri){
        Connection connection = null;
        try {
            connection = Veritabani_Islemleri.dbBaglanti();
            connection.setAutoCommit(false); // Transaction başlat

            double toplamTutar = 0;
            Date bugun = new Date(System.currentTimeMillis());

            for (int kitapId : kitapIdleri) {
                // 1. Stok kontrolü ve azaltma
                String stokSql = "UPDATE kitap SET Stok_Sayisi = Stok_Sayisi - 1 WHERE Kitap_Id = ? AND Stok_Sayisi >= 1";
                PreparedStatement stokStmt = connection.prepareStatement(stokSql);
                stokStmt.setInt(1, kitapId);
                if (stokStmt.executeUpdate() == 0) {
                    connection.rollback(); // Stok yoksa tüm işlemi geri al
                    System.out.println("Stok yetersiz, işlem geri alındı. Kitap ID: " + kitapId);
                    return false;
                }
                stokStmt.close();

                // 2. Kitap fiyatını al
                String fiyatSql = "SELECT Fiyat FROM kitap WHERE Kitap_Id = ?";
                PreparedStatement fiyatStmt = connection.prepareStatement(fiyatSql);
                fiyatStmt.setInt(1, kitapId);
                ResultSet rs = fiyatStmt.executeQuery();
                double fiyat = 0;
                if (rs.next()) {
                    fiyat = rs.getDouble("Fiyat");
                }
                rs.close();
                fiyatStmt.close();

                // 3. Sipariş kaydı oluştur
                String siparisSql = "INSERT INTO siparis (Kullanici_Id, Kitap_Id, Siparis_Tutar, Siparis_Tarih) VALUES (?,?,?,?)";
                PreparedStatement siparisStmt = connection.prepareStatement(siparisSql);
                siparisStmt.setInt(1, kullaniciId);
                siparisStmt.setInt(2, kitapId);
                siparisStmt.setDouble(3, fiyat);
                siparisStmt.setDate(4, bugun);
                siparisStmt.executeUpdate();
                siparisStmt.close();

                toplamTutar += fiyat;
            }

            // 4. Bakiye kontrolü ve düşürme
            String bakiyeSql = "UPDATE kullanici SET Kullanici_Bakiye = Kullanici_Bakiye - ? WHERE Kullanici_Id = ? AND Kullanici_Bakiye >= ?";
            PreparedStatement bakiyeStmt = connection.prepareStatement(bakiyeSql);
            bakiyeStmt.setDouble(1, toplamTutar);
            bakiyeStmt.setInt(2, kullaniciId);
            bakiyeStmt.setDouble(3, toplamTutar);
            if (bakiyeStmt.executeUpdate() == 0) {
                connection.rollback(); // Bakiye yetersizse tüm işlemi geri al
                System.out.println("Bakiye yetersiz, işlem geri alındı.");
                return false;
            }
            bakiyeStmt.close();

            connection.commit(); // Her şey başarılıysa onayla
            System.out.println("Sipariş başarıyla oluşturuldu.");
            return true;

        } catch (SQLException e) {
            try {
                if (connection != null) connection.rollback();
            } catch (SQLException ex) {
                System.out.println("Rollback sırasında hata: " + ex.getMessage());
            }
            System.out.println("Sipariş oluşturulurken hata: " + e.getMessage());
            return false;
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                    connection.close();
                }
            } catch (SQLException e) {
                System.out.println("Bağlantı kapatılırken hata: " + e.getMessage());
            }
        }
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
