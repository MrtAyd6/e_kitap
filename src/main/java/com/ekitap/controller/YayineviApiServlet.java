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

    private void tumYayinevleriniGetir(PrintWriter out){
        List<Yayinevi> yayineviListesi = dao.tumYayinevleriniGetir();
        String jsonCevap = gson.toJson(yayineviListesi);
        out.print(jsonCevap);
    }

    private void ayarlariYap(HttpServletResponse response){
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }
}