package com.ekitap.controller;

import com.ekitap.dao.YazarDAO;
import com.ekitap.model.Yazar;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/yazar/*")
public class YazarApiServlet extends HttpServlet {

    private final YazarDAO dao = new YazarDAO();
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
            case "/yazarlarigetir":
                tumYazarlariGetir(out);
                break;
            case "/yazargetir":
                yazarGetir(request, response, out);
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
                yazarEkle(request, out);
                break;
            case "/sil":
                yazarSil(request, out);
                break;
            case "/guncelle":
                yazarGuncelle(request, out);
                break;
            default:
                out.print("{\"error\": \"Bulunamadı\"}");
                break;
        }
    }

    private void tumYazarlariGetir(PrintWriter out){
        List<Yazar> yazarListesi = dao.tumYazarlariGetir();
        String jsonCevap = gson.toJson(yazarListesi);
        out.print(jsonCevap);
    }

    private void yazarGetir(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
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

        Yazar yazar = dao.yazarGetir(id);
        if (yazar == null){
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\": \"Yazar bulunamadı\"}");
            return;
        }

        out.print(gson.toJson(yazar));
    }

    private void yazarEkle(HttpServletRequest request, PrintWriter out){
        try{ request.setCharacterEncoding("UTF-8"); } catch (Exception e) {}
        Yazar yazar = new Yazar();
        yazar.setYazar_adi(request.getParameter("yazarAdi"));
        yazar.setBiyografi(request.getParameter("biyografi"));
        boolean sonuc = dao.yazarEkle(yazar);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void yazarGuncelle(HttpServletRequest request, PrintWriter out){
        try{ request.setCharacterEncoding("UTF-8"); } catch (Exception e) {}
        Yazar yazar = new Yazar();
        yazar.setYazar_id(Integer.parseInt(request.getParameter("id")));
        yazar.setYazar_adi(request.getParameter("yazarAdi"));
        yazar.setBiyografi(request.getParameter("biyografi"));
        boolean sonuc = dao.yazarGuncelle(yazar);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void yazarSil(HttpServletRequest request, PrintWriter out){
        int id = Integer.parseInt(request.getParameter("id"));
        boolean sonuc = dao.yazarSil(id);
        out.print("{\"success\": " + sonuc + "}");
    }

    private void ayarlariYap(HttpServletResponse response){
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}