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
            case "/kategorigetir":
                kategoriGetir(request, response, out);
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
                kategoriEkle(request, out);
                break;
            case "/sil":
                kategoriSil(request, out);
                break;
            case "/guncelle":
                kategoriGuncelle(request, out);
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

    private void kategoriGetir(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isEmpty()){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Geçersiz veya eksik ID\"}");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam);
        }catch (NumberFormatException e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"ID formatı hatalı\"}");
            return;
        }

        Kategori kategori = dao.kategoriGetir(id);
        if (kategori == null){
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\": \"Kategori bulunamadı\"}");
            return;
        }

        out.print(gson.toJson(kategori));
    }

    private void kategoriEkle(HttpServletRequest request, PrintWriter out){
        try {
            request.setCharacterEncoding("UTF-8");
        } catch (Exception e) {}

        Kategori kategori = new Kategori();
        kategori.setKategori_adi(request.getParameter("kategoriAdi"));
        boolean sonuc = dao.kategoriEkle(kategori);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void kategoriGuncelle(HttpServletRequest request, PrintWriter out){
        try {
            request.setCharacterEncoding("UTF-8");
        } catch (Exception e) {}
        Kategori kategori = new Kategori();
        kategori.setKategori_id(Integer.parseInt(request.getParameter("id")));
        kategori.setKategori_adi(request.getParameter("kategoriAdi"));
        boolean sonuc = dao.kategoriGuncelle(kategori);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void kategoriSil(HttpServletRequest request, PrintWriter out){
        int id = Integer.parseInt(request.getParameter("id"));
        boolean sonuc = dao.kategoriSil(id);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void ayarlariYap(HttpServletResponse response){
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}
