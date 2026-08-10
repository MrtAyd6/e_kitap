package com.ekitap.controller;

import com.ekitap.dao.KitapDAO;
import com.ekitap.model.Kitap;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/kitap/*")
public class KitapApiServlet extends HttpServlet {

    private final KitapDAO dao = new KitapDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException{
        ayarlariYap(response);
        PrintWriter out = response.getWriter();

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")){
            out.print("{\"error\": \"Geçersiz işlem\"}");
            return;
        }

        switch (pathInfo){
            case "/kitaplarigetir":
                tumKitaplariGetir(out);
                break;
            case "/kitapgetir":
                kitapgetir(request,response, out);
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
                kitapEkle(request, out);
                break;
            case "/sil":
                kitapSil(request, out);
                break;
            case "/guncelle":
                kitapGuncelle(request, out);
                break;
            case "/indirim":
                indirimUygula(request, out);
                break;
            default:
                out.print("{\"error\": \"Bulunamadı\"}");
                break;
        }
    }

    private void tumKitaplariGetir(PrintWriter out){
        List<Kitap> kitapListesi = dao.tümKitaplariGetir();
        String jsonCevap = gson.toJson(kitapListesi);
        out.print(jsonCevap);
    }

    private void kitapgetir(HttpServletRequest request,HttpServletResponse response, PrintWriter out){
        //Urlden gelen id parametresini al
        String bookIdParam = request.getParameter("id");

        if (bookIdParam == null || bookIdParam.isEmpty()){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"Geçersiz veya eksik ID\"}");
            return;
        }

        int bookId;
        try {
            bookId = Integer.parseInt(bookIdParam);
        }catch (NumberFormatException e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"ID formatı hatalı\"}");
            return;
        }

        try {
            Kitap kitap = dao.kitapGetir(bookId);
            String jsonCevap = gson.toJson(kitap);
            out.print(jsonCevap);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\": \"Veritabanı hatası\"}");
            e.printStackTrace();
        }
    }

    private void kitapEkle(HttpServletRequest request, PrintWriter out){
        try { request.setCharacterEncoding("UTF-8"); } catch (Exception e){};
        Kitap kitap = new Kitap();
        kitap.setKitap_adi( request.getParameter("kitapAdi") );
        kitap.setYazar_id( Integer.parseInt( request.getParameter("yazarId") ) );
        kitap.setKategori_id( Integer.parseInt( request.getParameter("kategoriId") ) );
        kitap.setYayinevi_id( Integer.parseInt( request.getParameter("yayineviId") ) );
        kitap.setSayfa_sayisi( Integer.parseInt( request.getParameter("sayfaSayisi") ) );
        kitap.setStok_sayisi( Integer.parseInt( request.getParameter("stok") ) );
        kitap.setFiyat( Double.parseDouble( request.getParameter("fiyat") ) );
        kitap.setAciklama( request.getParameter("aciklama"));

        boolean sonuc = dao.kitapEkle(kitap);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void kitapGuncelle(HttpServletRequest request, PrintWriter out){
        try { request.setCharacterEncoding("UTF-8"); } catch (Exception e){}
        Kitap kitap = new Kitap();
        kitap.setKitap_id( Integer.parseInt( request.getParameter("id") ) );
        kitap.setKitap_adi( request.getParameter("kitapAdi") );
        kitap.setYazar_id( Integer.parseInt( request.getParameter("yazarId") ) );
        kitap.setKategori_id( Integer.parseInt( request.getParameter("kategoriId") ) );
        kitap.setYayinevi_id( Integer.parseInt( request.getParameter("yayineviId") ) );
        kitap.setSayfa_sayisi( Integer.parseInt( request.getParameter("sayfaSayisi") ) );
        kitap.setStok_sayisi( Integer.parseInt( request.getParameter("stok") ) );
        kitap.setFiyat( Double.parseDouble( request.getParameter("fiyat") ) );
        kitap.setAciklama( request.getParameter("aciklama") );

        boolean sonuc = dao.kitapGuncelle(kitap);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void kitapSil(HttpServletRequest request, PrintWriter out){
        int id = Integer.parseInt(request.getParameter("id"));
        boolean sonuc = dao.kitapSil(id);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void indirimUygula(HttpServletRequest request, PrintWriter out){
        int oran = Integer.parseInt(request.getParameter("oran"));
        boolean sonuc = dao.topluIndirimUygula(oran);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void ayarlariYap(HttpServletResponse response){
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}