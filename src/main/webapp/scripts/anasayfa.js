let tumKitaplar = [];
let yazarListesi = [];
let kategoriListesi = [];
let yayineviListesi = [];

// Sayfa yüklendiğinde verileri getir
document.addEventListener("DOMContentLoaded", () => {
    verileriGetir();
});

//API Çağrıları
async function verileriGetir(){
    try{
        // yazarları çek
        const yazarRes = await fetch('/api/yazar/yazarlarigetir');
        yazarListesi = await yazarRes.json()

        // Kategorileri çek
        const kategoriRes = await fetch('/api/kategori/kategorilerigetir');
        kategoriListesi = await kategoriRes.json();

        //Yayınevlerini çek
        const yayineviRes = await fetch('/api/yayinevi/yayinevlerinigetir');
        yayineviListesi = await yayineviRes.json();

        menuDoldur('yazarDropdown', yazarListesi, 'yazar_adi', 'yazar_id');
        menuDoldur('kategoriDropdown', kategoriListesi, 'kategori_adi', 'kategori_id');
        menuDoldur('yayineviDropdown', yayineviListesi, 'yayinevi_adi', 'yayinevi_id');

        // Kitapları Çek
        const kitapRes = await fetch('/api/kitap/kitaplarigetir');
        tumKitaplar = await kitapRes.json();

        kitaplariListele(tumKitaplar);

    } catch (error){
        console.log("Veriler çekilirken bir hata oluştu: ", error);
    }
}

// Menüleri ekleme
function menuDoldur(menuId, liste, alanAdi, idAdi){
    const menu = document.getElementById(menuId);
    menu.innerHTML = '';

    liste.forEach(item => {
        menu.innerHTML += `<li onclick="kitaplariFiltrele(${item[idAdi]}, ${idAdi})">${item[alanAdi]}</li>`;
    });
}

function idDenIsimBul(arananId, liste, idAnahtari, isimAnahtari){
    const bulunan = liste.find(item => item[idAnahtari] === arananId);
    return bulunan ? bulunan[isimAnahtari] : "Bilinmiyor";
}

// Kitapları Grid içine yazdırma fonksiyonu
function kitaplariListele(liste){
    const grid = document.getElementById('kitapGrid');
    grid.innerHTML = '';    //Önceki listeyi temizle

    if(liste.length === 0){
        grid.innerHTML = '<h3>Bu kritere uygun kitap bulunamadı.</h3>';
        return;
    }

    liste.forEach(kitap => {
        const yazarIsmi = idDenIsimBul(kitap.yazar_id, yazarListesi, 'yazar_id', 'yazar_adi');
        grid.innerHTML += `
            <div class="book-card" onclick="kitapDetayinaGit(${kitap.kitap_id}">
                <img src="Images/${kitap.kitap_id}.jpg" alt="${kitap.kitap_adi}" class="book-image" onerror="this.src='Images/default.jpg'">
                <div class="book-title">${kitap.kitap_adi}</div>
                <div class="book-author">${yazarIsmi}</div>
                <div class="book-desc">${kitap.aciklama}</div>
                <div class="book-price">${kitap.fiyat}</div>
            </div>
        `;
    });
}

//Menüden seçilen kritere göre filtreleme işlemi
function kitaplariFiltrele(id, idAdi){
    // yazar --> tumKitaplar.filter(kitap => kitap.yazar_id === 5)
    const filtrelenmisKitaplar = tumKitaplar.filter(kitap => kitap[0] === id);
    kitaplariListele(filtrelenmisKitaplar);
}

//Butona basıldığında dropdown açk/kapat
function toggleDropdown(event, id){
    event.stopPropagation();    //Tıklamanın dışarı yayılmasını engeller

    //Açık olan diğer menüleri kapat
    document.querySelectorAll('.dropdown-content').forEach(menu => {
        if(menu.id !== id){
            menu.classList.remove('goster');
        }
    });

    //istenilen menüyü aç/kapat
    document.getElementById(id).classList.toggle("goster");
}

//Ekranın herhangi bir yerine tıklanınca açık dropdownları kapat
window.onclick = function (event){
    if (!event.target.matches('.dropbtn')){
        document.querySelectorAll('.dropdown-content').forEach(menu => {
            menu.classList.remove('goster');
        });
    }
}

// Kitap detay sayfası
function kitapDetayinaGit(id){
    console.log("Seçilen kitabın ID'si: " + id);
}

function profilAc(){
    alert("Profil sayfasına gidiliyor...");
}