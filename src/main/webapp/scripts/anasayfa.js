let tumKitaplar = [];
let yazarListesi = [];
let kategoriListesi = [];
let yayineviListesi = [];

// Sayfa yüklendiğinde bütün verileri getir
document.addEventListener("DOMContentLoaded", () => {
    verileriGetir();
    sepetTutariniGuncelle();
    bakiyeGetir();
});

// API çağrıları
async function verileriGetir() {
    try {
        // Yazarları getir
        const yazarRes = await fetch("/api/yazar/yazarlarigetir");

        if (!yazarRes.ok) {
            throw new Error("Yazarlar getirilemedi.");
        }

        yazarListesi = await yazarRes.json();

        // Kategorileri getir
        const kategoriRes = await fetch("/api/kategori/kategorilerigetir");

        if (!kategoriRes.ok) {
            throw new Error("Kategoriler getirilemedi.");
        }

        kategoriListesi = await kategoriRes.json();

        // Yayınevlerini getir
        const yayineviRes = await fetch("/api/yayinevi/yayinevlerinigetir");

        if (!yayineviRes.ok) {
            throw new Error("Yayınevleri getirilemedi.");
        }

        yayineviListesi = await yayineviRes.json();

        // Açılır menüleri doldur
        menuDoldur(
            "yazarDropdown",
            yazarListesi,
            "yazar_adi",
            "yazar_id"
        );

        menuDoldur(
            "kategoriDropdown",
            kategoriListesi,
            "kategori_adi",
            "kategori_id"
        );

        menuDoldur(
            "yayineviDropdown",
            yayineviListesi,
            "yayinevi_adi",
            "yayinevi_id"
        );

        // Kitapları getir
        const kitapRes = await fetch("/api/kitap/kitaplarigetir");

        if (!kitapRes.ok) {
            throw new Error("Kitaplar getirilemedi.");
        }

        tumKitaplar = await kitapRes.json();

        // İlk açılışta bütün kitapları göster
        kitaplariListele(tumKitaplar);
    } catch (error) {
        console.error("Veriler çekilirken hata oluştu:", error);

        const grid = document.getElementById("kitapGrid");

        if (grid) {
            grid.innerHTML = `
                <h3>Veriler yüklenirken bir hata oluştu.</h3>
                <p>${error.message}</p>
            `;
        }
    }
}

// Yazar, kategori ve yayınevi menülerini doldurur
function menuDoldur(menuId, liste, alanAdi, idAdi) {
    const menu = document.getElementById(menuId);

    if (!menu) {
        console.error(`${menuId} kimliğine sahip menü bulunamadı.`);
        return;
    }

    menu.innerHTML = "";

    liste.forEach((item) => {
        const li = document.createElement("li");

        li.textContent = item[alanAdi];

        li.addEventListener("click", (event) => {
            event.stopPropagation();

            kitaplariFiltrele(item[idAdi], idAdi, item[alanAdi]);

            // Seçim yapıldıktan sonra menüyü kapat
            menu.classList.remove("goster");
        });

        menu.appendChild(li);
    });
}

// ID değerinden yazar, kategori veya yayınevi adını bulur
function idDenIsimBul(arananId, liste, idAnahtari, isimAnahtari) {
    const bulunan = liste.find(
        (item) => Number(item[idAnahtari]) === Number(arananId)
    );

    return bulunan ? bulunan[isimAnahtari] : "Bilinmiyor";
}

// Kitapları ekrandaki grid alanına yazdırır
function kitaplariListele(liste) {
    const grid = document.getElementById("kitapGrid");

    if (!grid) {
        console.error("kitapGrid alanı bulunamadı.");
        return;
    }

    // Önceki kitapları temizle
    grid.innerHTML = "";

    if (!Array.isArray(liste) || liste.length === 0) {
        grid.innerHTML = `
            <div class="bos-liste-mesaji">
                <h3>Bu kritere uygun kitap bulunamadı.</h3>
            </div>
        `;

        return;
    }

    liste.forEach((kitap) => {
        const yazarIsmi = idDenIsimBul(
            kitap.yazar_id,
            yazarListesi,
            "yazar_id",
            "yazar_adi"
        );

        const kitapKarti = document.createElement("div");
        kitapKarti.className = "book-card";

        kitapKarti.addEventListener("click", () => {
            kitapDetayinaGit(kitap.kitap_id);
        });

        const kitapResmi = document.createElement("img");
        kitapResmi.src = `Images/${kitap.kitap_id}.jpg`;
        kitapResmi.alt = kitap.kitap_adi || "Kitap resmi";
        kitapResmi.className = "book-image";

        kitapResmi.onerror = function () {
            this.onerror = null;
            this.src = "Images/default.jpg";
        };

        const kitapBasligi = document.createElement("div");
        kitapBasligi.className = "book-title";
        kitapBasligi.textContent = kitap.kitap_adi || "Kitap adı bulunamadı";

        const kitapYazari = document.createElement("div");
        kitapYazari.className = "book-author";
        kitapYazari.textContent = yazarIsmi;

        const kitapAciklamasi = document.createElement("div");
        kitapAciklamasi.className = "book-desc";
        kitapAciklamasi.textContent =
            kitap.aciklama || "Bu kitap için açıklama bulunmamaktadır.";

        const kitapFiyati = document.createElement("div");
        kitapFiyati.className = "book-price";

        if (kitap.stok_sayisi !== undefined && kitap.stok_sayisi <= 0){
            kitapFiyati.textContent = "Tükendi";
            kitapFiyati.style.color = "#e74c3c";
        }else if (
            kitap.fiyat !== null &&
            kitap.fiyat !== undefined &&
            kitap.fiyat !== ""
        ) {
            kitapFiyati.textContent = `${kitap.fiyat} TL`;
        } else {
            kitapFiyati.textContent = "Fiyat bilgisi yok";
        }

        kitapKarti.appendChild(kitapResmi);
        kitapKarti.appendChild(kitapBasligi);
        kitapKarti.appendChild(kitapYazari);
        kitapKarti.appendChild(kitapAciklamasi);
        kitapKarti.appendChild(kitapFiyati);

        grid.appendChild(kitapKarti);
    });
}

// Menüden seçilen yazar, kategori veya yayınevine göre filtreleme
function kitaplariFiltrele(id, idAdi, isim) {
    const kullanilabilirAlanlar = [
        "yazar_id",
        "kategori_id",
        "yayinevi_id"
    ];

    if (!kullanilabilirAlanlar.includes(idAdi)) {
        console.error("Geçersiz filtre alanı:", idAdi);
        return;
    }

    const filtrelenmisKitaplar = tumKitaplar.filter((kitap) => {
        return Number(kitap[idAdi]) === Number(id);
    });

    kitaplariListele(filtrelenmisKitaplar);

    const span = document.getElementById("aktifFiltreMetni");
    if (span && isim) {
        let prefix = "";
        if(idAdi === "yazar_id") prefix = "Yazar";
        else if (idAdi === "kategori_id") prefix = "Kategori";
        else if (idAdi === "yayinevi_id") prefix = "Yayınevi";
        
        span.textContent = `Seçilen ${prefix}: ${isim}`;
    }
}

// İstenirse bütün kitapları tekrar gösterir
function tumKitaplariGoster() {
    kitaplariListele(tumKitaplar);
    
    // Arama ve filtre metnini sıfırla
    const aramaInput = document.getElementById("aramaInput");
    if (aramaInput) aramaInput.value = "";
    
    const span = document.getElementById("aktifFiltreMetni");
    if (span) span.textContent = "";
}

// Dropdown menüyü açar veya kapatır
function toggleDropdown(event, id) {
    event.stopPropagation();

    // Açık olan diğer menüleri kapat
    document.querySelectorAll(".dropdown-content").forEach((menu) => {
        if (menu.id !== id) {
            menu.classList.remove("goster");
        }
    });

    const secilenMenu = document.getElementById(id);

    if (!secilenMenu) {
        console.error(`${id} kimliğine sahip dropdown bulunamadı.`);
        return;
    }

    secilenMenu.classList.toggle("goster");
}

// Sayfanın başka bir yerine tıklanınca açık menüleri kapat
window.addEventListener("click", (event) => {
    if (!event.target.closest(".dropdown")) {
        document.querySelectorAll(".dropdown-content").forEach((menu) => {
            menu.classList.remove("goster");
        });
    }
});

// Kitap detay sayfasına geçiş
function kitapDetayinaGit(id) {
    window.location.href = `detay.html?id=${id}`;
}

// Profil butonu
function profilAc() {
    window.location.href = "profil.html";
}

// Arama barı ile kitap filtreleme
function kitapAra(){
    const aramaMetni = document.getElementById('aramaInput').value.toLowerCase().trim();

    if (aramaMetni === ''){
        kitaplariListele(tumKitaplar);
        const span = document.getElementById("aktifFiltreMetni");
        if (span) span.textContent = "";
        return;
    }

    const filtrelenmis = tumKitaplar.filter(kitap => {
        return kitap.kitap_adi.toLowerCase().includes(aramaMetni);
    });

    kitaplariListele(filtrelenmis);
    
    const span = document.getElementById("aktifFiltreMetni");
    if (span) span.textContent = `Arama Sonucu: "${aramaMetni}"`;
}

// NAvbardaki sepet tutarını günceller
function sepetTutariniGuncelle(){
    fetch('/api/sepet/getir')
        .then(response => {
            if (!response.ok) return null;
            return response.json();
        })
        .then(data => {
            if (data === null) return;
            const sepetTutar = document.getElementById('sepetTutar');
            if (sepetTutar){
                sepetTutar.textContent = data.toplamTutar.toFixed(2);
            }
        })
        .catch(error => console.error('Sepet tutarı çekilirken hata:', error));
}

// Navbardaki bakiye tutarını günceller
function bakiyeGetir(){
    fetch('/api/kullanici/profil')
        .then(response => {
            if (!response.ok) return null;
            return response.json();
        })
        .then(data => {
            if (data === null) return;
            const navbarBakiye = document.getElementById('navbarBakiye');
            if (navbarBakiye){
                navbarBakiye.textContent = (data.kullanici_bakiye || 0).toFixed(2);
            }
        })
        .catch(error => console.error('Bakiye bilgisi çekilirken hata:', error));
}