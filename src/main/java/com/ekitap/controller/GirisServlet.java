package com.ekitap.controller;

import com.ekitap.dao.KullaniciDAO;
import com.ekitap.model.Kullanici;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/girisApi")
public class GirisServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        //Türkçe karakter
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        //Göndeilen verileri yakala
        String kAdi = request.getParameter("kullaniciAdi");
        String sifre = request.getParameter("sifre");

        //Dao ile veritabanına sor
        KullaniciDAO dao = new KullaniciDAO();
        Kullanici kullanici = dao.girisYap(kAdi, sifre);

        //cevap gönder
        PrintWriter out = response.getWriter();

        if (kullanici != null){
            out.print("{\"success\": true, \"rol\": \"" + kullanici.getKullanici_rol() + "\"}");
        }else{
            out.print("{\"success\": false}");
        }

        out.flush();
    }
}
