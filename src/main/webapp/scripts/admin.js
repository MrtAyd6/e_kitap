
function paneliGoster(panelId){
    // Tüm panelleri seç
    const paneller = document.querySelectorAll('.panel');

    //Hepsini gizle
    paneller.forEach(panel => {
        panel.classList.remove('aktif-panel');
    });

    //istenilen paneli göster
    document.getElementById(panelId).classList.add('aktif-panel');

    //Eğer kullanıcı sayfasına geçilirse tabloyu güncelle
    if(panelId === 'kullaniciPaneli'){
        kullanicilariGetir();
    }
}

//Sayfa yükleniğinde kullanıcıları getir
document.addEventListener("DOMContentLoaded", function () {
    kullanicilariGetir();
});

//Javadan verileri çek
function kullanicilariGetir(){
    fetch('/api/kullanici/kullanicilarigetir')
        .then(response => response.json())
        .then(data => {
            const tablo = document.getElementById('tabloGovdesi');
            tablo.innerHTML = '';   //tabloyu temizle

            data.forEach(kullanici => {
                tablo.innerHTML += `
                    <tr>
                        <td>${kullanici.kullanici_id}</td>
                        <td>${kullanici.kullanici_isim}</td>
                        <td>${kullanici.kullanici_adi}</td>
                        <td>${kullanici.kullanici_bakiye}</td>
                        <td>
                            <button class="btn btn-sari" onclick="formuAc('guncelle', '${kullanici.kullanici_id}', '${kullanici.kullanici_isim}', '${kullanici.kullanici_adi}', '${kullanici.kullanici_sifre}', ${kullanici.kullanici_bakiye})">Düzenle</button>
                            <button class="btn btn-kirmizi" onclick="kullaniciSil(${kullanici.id})">Sil</button>
                        </td>
                    </tr>
                `;
            });
        })
        .catch(err => console.log("Veri çekilemedi: ", err));
}

//Silme
function kullaniciSil(id){
    if (confirm("Bu kullanıcıyı silmek istediğinize emin misiniz?")){
        fetch('/api/kullaniciSil', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'id=' + id
        }).then(() => kullanicilariGetir());
    }
}

// form açma kapatma
function formuAc(islem, id="", isim="", kAdi="", sifre="", bakiye=""){
    document.getElementById('formKutusu').style.display = 'block';

    if (islem === 'ekle'){
        document.getElementById('formBaslik').innerText = "Yeni Kullanıcı Ekle";
        document.getElementById('kullaniciFormu').reset();
        document.getElementById('kId').value = "";
    } else {
        document.getElementById('formBaslik').innerText = "Kullanıcıyı Güncelle";
        document.getElementById('kId').value = id;
        document.getElementById('kIsim').value = isim;
        document.getElementById('kAdi').value = kAdi;
        document.getElementById('kSifre').value = sifre;
        document.getElementById('kBakiye').value = bakiye;
    }
}

function formuKapat(){
    document.getElementById('formKutusu').style.display = 'none';
}

//Formu kaydet
document.getElementById('kullaniciFormu').addEventListener('submit', function (e) {
    e.preventDefault();

    const id = document.getElementById('kId').value;
    const isim = document.getElementById('kIsim').value;
    const kAdi = document.getElementById('kAdi').value;
    const sifre = document.getElementById('kSifre').value;
    const bakiye = document.getElementById('kBakiye').value;

    //Id boşsa ekleme doluysa güncelleme işlemş
    const url = id ? '/api/kullanici/guncelle' : '/api/kullanici/ekle';

    const  formData = new URLSearchParams();
    if(id) formData.append('id', id);
    formData.append('isim', isim);
    formData.append('kAdi', kAdi);
    formData.append('sifre', sifre);
    formData.append('bakiye', bakiye);

    fetch(url, {
        method: 'POST',
        body: formData
    }).then(() => {
        formuKapat();
        kullanicilariGetir();   //Tabloyu yenile
    });
});

//Çıkış
function cikisYap(){
    window.location.href = "index.html";
}