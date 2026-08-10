package com.ekitap.controller;

import com.ekitap.dao.YayineviDAO;
import com.ekitap.model.Yayinevi;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/yayinevi/*")
public class YayineviApiServlet extends HttpServlet {

    private final YayineviDAO dao = new YayineviDAO();
    private final Gson gson = new Gson();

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
            case "/yayinevlerinigetir":
                tumYayinevleriniGetir(out);
                break;
            case "/yayinevigetir":
                yayineviGetir(request, response, out);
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

        if(pathInfo == null || pathInfo.equals("/")){
            out.print("{\"error\": \"Geçersiz işlem\"}");
            return;
        }

        switch (pathInfo){
            case "/ekle":
                yayineviEkle(request, out);
                break;
            case "/sil":
                yayineviSil(request, out);
                break;
            case "/guncelle":
                yayineviGuncelle(request, out);
                break;
            default:
                out.print("{\"error\": \"Bulunamadı\"}");
                break;
        }
    }

    private void tumYayinevleriniGetir(PrintWriter out){
        List<Yayinevi> yayineviListesi = dao.tumYayinevleriniGetir();
        String jsonCevap = gson.toJson(yayineviListesi);
        out.print(jsonCevap);
    }

    private void yayineviGetir(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isEmpty()){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\": \"Geçersiz veya eksik ID\"}");
                return;
        }

        int id;
        try{
            id = Integer.parseInt(idParam);
        }catch (NumberFormatException e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\": \"ID formatı hatalı\"}");
            return;
        }

        Yayinevi yayinevi = dao.yayineviGetir(id);
        if (yayinevi == null){
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\": \"Yayınevi bulunamadı.\"}");
            return;
        }

        out.print(gson.toJson(yayinevi));
    }

    private void yayineviEkle(HttpServletRequest request, PrintWriter out){
        try { request.setCharacterEncoding("UTF-8"); } catch (Exception e) {}
        Yayinevi yayinevi = new Yayinevi();
        yayinevi.setYayinevi_adi(request.getParameter("yayineviAdi"));
        yayinevi.setYayinevi_mail(request.getParameter("yayineviMail"));
        boolean sonuc = dao.yayineviEkle(yayinevi);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void yayineviSil(HttpServletRequest request, PrintWriter out){
        int id = Integer.parseInt(request.getParameter("id"));
        boolean sonuc = dao.yayineviSil(id);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void yayineviGuncelle(HttpServletRequest request, PrintWriter out){
        try { request.setCharacterEncoding("UTF-8"); } catch (Exception e) {}
        Yayinevi yayinevi = new Yayinevi();
        yayinevi.setYayinevi_id(Integer.parseInt(request.getParameter("id")));
        yayinevi.setYayinevi_adi(request.getParameter("yayineviAdi"));
        yayinevi.setYayinevi_mail(request.getParameter("yayineviMail"));
        boolean sonuc = dao.yayineviGuncelle(yayinevi);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void ayarlariYap(HttpServletResponse response){
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}