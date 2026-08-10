package com.ekitap.controller;

import com.ekitap.dao.KitapDAO;
import com.ekitap.dao.SiparisDAO;
import com.ekitap.model.Kitap;
import com.ekitap.model.Kullanici;
import com.ekitap.dao.KullaniciDAO;
import com.ekitap.model.Siparis;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.util.*;

@WebServlet("/api/sepet/*")
public class SepetServlet extends HttpServlet {
    private final KitapDAO kitapDAO = new KitapDAO();
    private final SiparisDAO siparisDAO = new SiparisDAO();
    private final KullaniciDAO kullaniciDAO = new KullaniciDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException{
        ayarlariYap(request, response);
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();

        if (pathInfo == null){
            out.print("{\"error\": \"Eksik endpoint\"}");
            return;
        }

        switch (pathInfo) {
            case "/getir":
                sepetgetir(request, response, out);
                break;
            case "/siparislerim":
                siparislerimGetir(request, response, out);
                break;
            default:
                out.print("{\"error\": \"Bulunamadı\"}");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException{
        ayarlariYap(request, response);
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();

        if (pathInfo == null){
            out.print("{\"error\": \"Eksik endpoint\"}");
            return;
        }

        switch (pathInfo){
            case "/ekle":
                sepeteEkle(request, response, out);
                break;
            case "/kaldir":
                sepettenKaldir(request, response, out);
                break;
            case "/satin-al":
                satinAl(request, response, out);
                break;
            default:
                out.print("{\"error\": \"Bulunamdı\"}");
                break;
        }
    }

    // Sepete kitap ekle
    private void sepeteEkle(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("girisYapanKullanici") == null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"success\": false, \"message\": \"Lütfen giriş yapın.\"}");
            return;
        }

        String kitapIdStr = request.getParameter("kitapId");
        if(kitapIdStr == null){
            out.print("{\"success\": false, \"message\": \"Kitap ID eksik.\"}");
            return;
        }

        int kitapId = Integer.parseInt(kitapIdStr);

        //Stok kontrolü
        Kitap kitap = kitapDAO.kitapGetir(kitapId);
        if (kitap.getStok_sayisi() <= 0){
            out.print("{\"success\": false, \"message\": \"Bu ürün tükenmiştir.\"}");
            return;
        }

        //sessiondan sepeti al
        List<Integer> sepet = (List<Integer>) session.getAttribute("sepet");
        if(sepet == null){
            sepet = new ArrayList<>();
        }

        sepet.add(kitapId);
        session.setAttribute("sepet", sepet);

        out.print("{\"success\": true, \"message\": \"Kitap sepete eklendi.\", \"sepetAdet\": " + sepet.size() + "}");
    }

    //Sepetten kitap kaldır
    private void sepettenKaldir(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("girisYapanKullanici") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"success\": false, \"message\": \"Lütfen giriş yapın.\"}");
            return;
        }

        String kitapIdStr = request.getParameter("kitapId");
        if(kitapIdStr == null){
            out.print("{\"success\": false, \"message\": \"Kitap ID eksik.\"}");
            return;
        }

        int kitapId = Integer.parseInt(kitapIdStr);

        List<Integer> sepet = (List<Integer>) session.getAttribute("sepet");
        if (sepet != null){
            sepet.remove(Integer.valueOf(kitapId));     //ilk eşleşeni kaldır
            session.setAttribute("sepet", sepet);
        }

        out.print("{\"success\": true, \"message\": \"Kitap sepetten kaldırıldı.\"}");
    }

    //Sepeti getir
    private void sepetgetir(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("girisYapanKullanici") == null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\": \"Oturum bulunmadı.\"}");
            return;
        }

        List<Integer> sepet = (List<Integer>) session.getAttribute("sepet");
        if(sepet == null || sepet.isEmpty()){
            out.print("{\"kitaplar\": [], \"toplamTutar\": 0}");
            return;
        }

        //Her kitap ID için kitap bilgisini çek
        List<Map<String, Object>> kitapListesi = new ArrayList<>();
        double toplamTutar = 0;

        for (int kitapId : sepet){
            Kitap kitap = kitapDAO.kitapGetir(kitapId);
            if (kitap != null && kitap.getKitap_id() != 0){
                Map<String, Object> kitapMap = new HashMap<>();
                kitapMap.put("kitap_id", kitap.getKitap_id());
                kitapMap.put("kitap_adi", kitap.getKitap_adi());
                kitapMap.put("fiyat", kitap.getFiyat());
                kitapListesi.add(kitapMap);
                toplamTutar += kitap.getFiyat();
            }
        }

        Map<String, Object> sonuc = new HashMap<>();
        sonuc.put("kitaplar", kitapListesi);
        sonuc.put("toplamTutar", toplamTutar);

        out.print(gson.toJson(sonuc));
    }

    //Satın al
    private void satinAl(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("girisYapanKullanici") == null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"success\": false, \"message\": \"Lütfen giriş yapın.\"}");
            return;
        }

        Kullanici kullanici = (Kullanici) session.getAttribute("girisYapanKullanici");
        List<Integer> sepet = (List<Integer>) session.getAttribute("sepet");

        if (sepet == null || sepet.isEmpty()){
            out.print("{\"success\": false, \"message\": \"Sepetiniz boş.\"}");
            return;
        }

        //Toplam tutarı hesapla ve bakiye kontrolü yap
        double toplamTutar = 0;
        for (int kitapId : sepet){
            Kitap kitap = kitapDAO.kitapGetir(kitapId);
            if (kitap != null){
                toplamTutar += kitap.getFiyat();
            }
        }

        if (kullanici.getKullanici_bakiye() < toplamTutar){
            out.print("{\"success\": false, \"message\": \"Yetersiz bakiye. Bakiyeniz: " + kullanici.getKullanici_bakiye() + " TL, Toplam tutar: " + toplamTutar + " TL\"}");
            return;
        }

        //Her kitap için sipariş oluştur
        Date bugun = new Date(System.currentTimeMillis());
        boolean hepsiBitti = true;

        for (int kitapId : sepet){
            Kitap kitap = kitapDAO.kitapGetir(kitapId);

            //Stok kontrolü ve azaltma
            if (kitap == null || kitap.getStok_sayisi() <= 0){
                //Bu kitap tükendi, atla
                continue;
            }

            if (!kitapDAO.stokAzalt(kitapId, 1)){
                hepsiBitti = false;
                continue;
            }

            Siparis siparis = new Siparis();
            siparis.setKullanici_id(kullanici.getKullanici_id());
            siparis.setKitap_id(kitapId);
            siparis.setSiparis_tutar(kitap.getFiyat());
            siparis.setSiparis_tarih(bugun);

            if (!siparisDAO.siparisEkle(siparis)){
                hepsiBitti = false;
            }
        }

        if (hepsiBitti){
            //Bakiyeyi düşür ve sessionı güncelle
            kullanici.setKullanici_bakiye(kullanici.getKullanici_bakiye() - toplamTutar);
            session.setAttribute("girisYapanKullanici", kullanici);
            kullaniciDAO.kullaniciGuncelle(kullanici);

            //Sepeti temizle
            session.removeAttribute("sepet");
            out.print("{\"success\": true, \"message\": \"Siparişiniz başarıyla oluşturuldu\"}");
        }else{
            out.print("{\"success\": false, \"message\": \"Bazı siparişler oluşturulamadı.\"}");
        }
    }

    //siparişlerimi getir
    private void siparislerimGetir(HttpServletRequest request, HttpServletResponse response, PrintWriter out){
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("girisYapanKullanici") == null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\": \"Oturum bulunamadı.\"}");
            return;
        }

        Kullanici kullanici =(Kullanici) session.getAttribute("girisYapanKullanici");
        List<Siparis> siparisler = siparisDAO.kullanicininSiparisleriniGetir(kullanici.getKullanici_id());

        //Sipariş bilgileriyle birlikte kitap adını da döndür
        List<Map<String, Object>> sonucListesi = new ArrayList<>();

        for (Siparis siparis : siparisler){
            Kitap kitap = kitapDAO.kitapGetir(siparis.getKitap_id());

            Map<String, Object> satir = new HashMap<>();
            satir.put("siparis_id", siparis.getSiparis_id());
            satir.put("kitap_adi", kitap.getKitap_adi());
            satir.put("siparis_tutar", siparis.getSiparis_tutar());
            satir.put("siparis_tarih", siparis.getSiparis_tarih().toString());

            sonucListesi.add(satir);
        }

        out.print(gson.toJson(sonucListesi));
    }

    private void ayarlariYap(HttpServletRequest request, HttpServletResponse response) {
        try { request.setCharacterEncoding("UTF-8"); } catch (Exception e) {}
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }
}
