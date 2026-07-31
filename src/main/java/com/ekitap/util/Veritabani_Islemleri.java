package com.ekitap.util;

import java.sql.Connection;
import java.sql.DriverManager;


public class Veritabani_Islemleri {

    private static final String url = "jdbc:mysql://localhost:3306/e_kitap";
    private static final String kullaniciAdi = "root";
    private static final String sifre = "123456";

    public static Connection dbBaglanti(){
        Connection connection = null;
        try {
            //Sürücüyü tomcate tanıt
            Class.forName("com.mysql.cj.jdbc.Driver");

            connection = DriverManager.getConnection(url, kullaniciAdi, sifre);
        }catch (Exception e){
            System.out.println("Bağlantı hatası: " + e.getMessage());
        }

        return connection;
    }
}
