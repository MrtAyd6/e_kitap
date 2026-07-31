package com.ekitap.controller;

import com.ekitap.dao.KullaniciDAO;
import com.ekitap.model.Kullanici;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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
            case "/kullanicigetir":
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
            case "/ekle":
                out.print("{\"success\": true, \"mesaj\": \"Kullanici eklendi\"}");
                break;
            case "/sil":
                break;
            case "/guncelle":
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

    private void ayarlariYap(HttpServletResponse response){
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}
