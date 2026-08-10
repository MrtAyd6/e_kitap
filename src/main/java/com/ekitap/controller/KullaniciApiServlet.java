package com.ekitap.controller;

import com.ekitap.dao.KullaniciDAO;
import com.ekitap.model.Kullanici;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/kullanici/*")
public class KullaniciApiServlet extends HttpServlet {

    private final KullaniciDAO dao = new KullaniciDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        ayarlariYap(response);
        PrintWriter out = response.getWriter();

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")){
            out.print("{\"error\": \"Gecersiz islem\"}");
            return;
        }

        switch (pathInfo){
            case "/kullanicilarigetir":
                tumKullanicilariGetir(out);
                break;
            case "/profil":
                profilBilgisiGetir(request, response, out);
                break;
            default:
                out.print("{\"error\": \"Bulunamadi\"}");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException{
        ayarlariYap(response);
        PrintWriter out = response.getWriter();

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")){
            out.print("{\"error\": \"Gecersiz islem\"}");
            return;
        }

        switch (pathInfo){
            case "/bakiye-yukle":
                bakiyeYukle(request, response, out);
                break;
            case "/sifre-degistir":
                sifreDegistir(request, response, out);
                break;
            case "/ekle":
                kullaniciEkle(request, out);
                break;
            case "/sil":
                kullaniciSil(request, out);
                break;
            case "/guncelle":
                kullaniciGuncelle(request, out);
                break;
            default:
                out.print("{\"error\": \"Bulunamadi\"}");
                break;
        }
    }

    private void tumKullanicilariGetir(PrintWriter out){
        List<Kullanici> kullaniciListesi = dao.tumKullanicilariGetir();
        String jsonCevap = gson.toJson(kullaniciListesi);
        out.print(jsonCevap);
    }

    private void profilBilgisiGetir(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
        HttpSession session = request.getSession(false);    //Mevcut sess,onu al null dönmesin

        if (session == null || session.getAttribute("girisYapanKullanici") == null){
            //Oturum yok veya giriş yapılmamış
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\": \"Oturum bulunamadı. Lütfen giriş yapın.\"}");
            return;
        }

        //sessiondan kullanıcıyı çek
        Kullanici kullanici = (Kullanici) session.getAttribute("girisYapanKullanici");

        //Şifreyi JSONa dahil etme
        String json = "{" +
                "\"kullanici_id\": " + kullanici.getKullanici_id() + "," +
                "\"kullanici_adi\": \"" + kullanici.getKullanici_adi() + "\"," +
                "\"kullanici_isim\": \"" + kullanici.getKullanici_isim() + "\"," +
                "\"kullanici_bakiye\": " + kullanici.getKullanici_bakiye() + "," +
                "\"kullanici_rol\": \"" + kullanici.getKullanici_rol() + "\"" +
                "}";

        out.print(json);
    }

    private void sifreDegistir(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("girisYapanKullanici") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"success\": false, \"message\": \"Oturum bulunmadı.\"}");
            return;
        }

        Kullanici kullanici = (Kullanici) session.getAttribute("girisYapanKullanici");

        //JSONdan verileri oku
        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            //Gson ile parse et
            JsonObject jsonObject = JsonParser.parseString(sb.toString()).getAsJsonObject();
            String mevcutSifre = jsonObject.get("currentPassword").getAsString();
            String yeniSifre = jsonObject.get("newPassword").getAsString();

            boolean sonuc = dao.sifreDegistir(kullanici.getKullanici_id(), mevcutSifre, yeniSifre);

            if (sonuc){
                //Sessiondaki kullanıcının şifresini güncelle
                kullanici.setKullanici_sifre(yeniSifre);
                session.setAttribute("girisYapanKullanici", kullanici);

                out.print("{\"success\": true, \"message\": \"Şifreniz başarıyla güncellendi.\"}");
            }else{
                out.print("{\"success\": false, \"message\": \"Mevcut şifre hatalı\"}");
            }
        } catch (Exception e){
            System.out.println("Şifre değiştirme hatası: " + e.getMessage());
            out.print("{\"success\": false, \"message\": \"Bir hata oluştu.\"}");
        }
    }

    private void kullaniciEkle(HttpServletRequest request, PrintWriter out){
        try { request.setCharacterEncoding("UTF-8"); } catch (Exception e) {}

        Kullanici kullanici = new Kullanici();
        kullanici.setKullanici_isim(request.getParameter("isim"));
        kullanici.setKullanici_adi(request.getParameter("kAdi"));
        kullanici.setKullanici_sifre(request.getParameter("sifre"));
        kullanici.setKullanici_bakiye(Double.parseDouble(request.getParameter("bakiye")));
        kullanici.setKullanici_rol("user");

        boolean sonuc = dao.kullaniciEkle(kullanici);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void kullaniciSil(HttpServletRequest request, PrintWriter out){
        int id = Integer.parseInt(request.getParameter("id"));
        boolean sonuc = dao.kullaniciSil(id);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void kullaniciGuncelle(HttpServletRequest request, PrintWriter out){
        try { request.setCharacterEncoding("UTF-8"); } catch (Exception e) {}

        Kullanici kullanici = new Kullanici();
        kullanici.setKullanici_id(Integer.parseInt(request.getParameter("id")));
        kullanici.setKullanici_isim(request.getParameter("isim"));
        kullanici.setKullanici_adi(request.getParameter("kAdi"));
        kullanici.setKullanici_sifre(request.getParameter("sifre"));
        kullanici.setKullanici_bakiye(Double.parseDouble(request.getParameter("bakiye")));

        boolean sonuc = dao.kullaniciGuncelle(kullanici);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void bakiyeYukle(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("girisYapanKullanici") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"success\": false, \"message\": \"Oturum bulunamadı.\"}");
            return;
        }

        try {
            double miktar = Double.parseDouble(request.getParameter("miktar"));
            if (miktar <= 0) {
                out.print("{\"success\": false, \"message\": \"Miktar 0'dan büyük olmalıdır.\"}");
                return;
            }

            Kullanici kullanici = (Kullanici) session.getAttribute("girisYapanKullanici");
            kullanici.setKullanici_bakiye(kullanici.getKullanici_bakiye() + miktar);
            
            boolean sonuc = dao.kullaniciGuncelle(kullanici);
            if (sonuc) {
                session.setAttribute("girisYapanKullanici", kullanici); // session'ı da güncelle
                out.print("{\"success\": true, \"message\": \"Bakiye başarıyla yüklendi.\", \"yeniBakiye\": " + kullanici.getKullanici_bakiye() + "}");
            } else {
                out.print("{\"success\": false, \"message\": \"Veritabanı güncellenirken hata oluştu.\"}");
            }
        } catch (NumberFormatException e) {
            out.print("{\"success\": false, \"message\": \"Geçersiz miktar formatı.\"}");
        }
    }

    private void ayarlariYap(HttpServletResponse response){
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }
}
