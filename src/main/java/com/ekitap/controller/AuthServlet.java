package com.ekitap.controller;

import com.ekitap.dao.KullaniciDAO;
import com.ekitap.model.Kullanici;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {

    private KullaniciDAO dao = new KullaniciDAO();



    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        //Türkçe karakter
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String pathInfo = request.getPathInfo();

        if (pathInfo == null){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Eksik Endpoint");
            return;
        }

        switch (pathInfo){
            case "/giris":
                Login(request, response);
                break;
            case "/kayit":
                Register(request, response);
                break;
            case "/cikis":
                Logout(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Böyle bir endpoint yok");
                break;
        }
    }

    private void Login(HttpServletRequest request, HttpServletResponse response) throws IOException{
        String kAdi = request.getParameter("kullaniciAdi");
        String sifre = request.getParameter("sifre");

        Kullanici kullanici = dao.girisYap(kAdi, sifre);
        PrintWriter out = response.getWriter();

        if (kullanici != null){
            // Sessiona kullanıcı bilgisini kaydet
            HttpSession session = request.getSession();
            session.setAttribute("girisYapanKullanici", kullanici);

            out.print("{\"success\": true, \"rol\": \"" + kullanici.getKullanici_rol() + "\"}");
        } else {
            out.print("{\"success\": false, \"message\": \"Kullanıcı adı veya şifre hatalı\"}");
        }

        out.flush();
    }

    private void Register(HttpServletRequest request, HttpServletResponse response) throws IOException{
        String kIsim = request.getParameter("kullaniciIsim");
        String kAdi = request.getParameter("kullaniciAdi");
        String sifre = request.getParameter("sifre");

        //Yeni kullanıcı nesnesi oluştur
        Kullanici yeniKullanici = new Kullanici();
        yeniKullanici.setKullanici_adi(kAdi);
        yeniKullanici.setKullanici_sifre(sifre);
        yeniKullanici.setKullanici_isim(kIsim);
        yeniKullanici.setKullanici_rol("user");

        boolean kayitBasarili = dao.kayitOl(yeniKullanici);

        PrintWriter out = response.getWriter();

        if (kayitBasarili){
            out.print("{\"success\": true, \"message\": \"Kayıt başararıyla oluşturuldu.\"}");
        } else {
            out.print("{\"success\": false, \"message\": \"Kayıt başarısız. Kullanıcı adı zaten alınmış olabilir.\"}");
        }

        out.flush();
    }

    private void Logout(HttpServletRequest request, HttpServletResponse response) throws IOException{
        HttpSession session = request.getSession(false);
        if(session != null){
            session.invalidate();   //Sessionı tamamen sil
        }

        PrintWriter out = response.getWriter();
        out.print("{\"success\": true, \"message\": \"Çıkış yapıldı.\"}");
        out.flush();
    }
}
