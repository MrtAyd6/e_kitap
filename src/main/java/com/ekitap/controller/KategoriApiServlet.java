package com.ekitap.controller;

import com.ekitap.dao.KategoriDAO;
import com.ekitap.model.Kategori;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/kategori/*")
public class KategoriApiServlet extends HttpServlet {

    private final KategoriDAO dao = new KategoriDAO();
    private  final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException{
        ayarlariYap(response);
        PrintWriter out = response.getWriter();

        String pathInfo = request.getPathInfo();

        if(pathInfo == null || pathInfo.equals("/")){
            out.print("{\"error\": \"Geçersiz işlem\"}");
            return;
        }

        switch (pathInfo){
            case "/kategorilerigetir":
                tumKategorileriGetir(out);
                break;
            default:
                out.print("{\"error\": \"Bulunamadı\"}");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException{
        ayarlariYap(response);
        PrintWriter out = response.getWriter();

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")){
            out.print("{\"error\": \"Geçersiz işlem\"}");
            return;
        }

        switch (pathInfo){
            case "/ekle":
                break;
            case "/sil":
                break;
            case "/guncelle":
                break;
            default:
                out.print("{\"error\": \"Bulunamadı\"}");
                break;
        }
    }

    private void tumKategorileriGetir(PrintWriter out){
        List<Kategori> kategoriListesi = dao.tumKategorileriGetir();
        String jsonCevap = gson.toJson(kategoriListesi);
        out.print(jsonCevap);
    }

    private void ayarlariYap(HttpServletResponse response){
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}
