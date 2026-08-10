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
    } else if (panelId === 'kitapPaneli'){
        kitaplariGetir();
    } else if(panelId === 'ayarlarPaneli'){
        kategorileriGetir();
        yazarlariGetir();
        yayinevleriniGetir();
    }
}

//Sayfa yükleniğinde kullanıcıları getir
document.addEventListener("DOMContentLoaded", function () {
    //Admin rol kontrolü
    fetch('/api/kullanici/profil')
        .then(response => {
            if(response.status === 401){
                alert('Lütfen giriş yapın.');
                window.location.href = 'giris.html';
                return null;
            }
            return response.json();
        })
        .then(data => {
            if (data === null) return;
            if (data.kullanici_rol !=='admin') {
                alert('Bu sayfaya erişim yetkiniz yok!');
                window.location.href = 'anasayfa.html';
                return;
            }
            //Admin ise verileri yükle
            kullanicilariGetir();
        })
        .catch(error => console.error('Rol kontrolü hatası:', error));
});

//Javadan verileri çek
function kullanicilariGetir(){
    fetch('/api/kullanici/kullanicilarigetir')
        .then(response => response.json())
        .then(data => {
            data.sort((a, b) => a.kullanici_id - b.kullanici_id);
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
                            <button class="btn btn-kirmizi" onclick="kullaniciSil(${kullanici.kullanici_id})">Sil</button>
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
        fetch('/api/kullanici/sil', {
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
    fetch('/api/auth/cikis', {method: 'POST' })
        .then(() => {
            window.location.href = 'giris.html';
        })
        .catch(() => {
            window.location.href = 'giris.html';
        });
}

//Kitap yönetimi
function kitaplariGetir(){
    fetch('/api/kitap/kitaplarigetir')
        .then(res => res.json())
        .then(data => {
            data.sort((a, b) => a.kitap_id - b.kitap_id);
            const tablo = document.getElementById('kitapTabloGovdesi');
            tablo.innerHTML = '';

            data.forEach(kitap => {
                tablo.innerHTML += `
                    <tr>
                        <td>${kitap.kitap_id}</td>
                        <td>${kitap.kitap_adi}</td>
                        <td>${kitap.fiyat.toFixed(2)}</td>
                        <td>${kitap.stok_sayisi}</td>
                        <td>
                            <button class="btn btn-sari" onclick="kitapFormuAc('guncelle', 
                                ${kitap.kitap_id}, '${kitap.kitap_adi}', ${kitap.yazar_id}, ${kitap.kategori_id}, ${kitap.yayinevi_id},
                                ${kitap.sayfa_sayisi}, ${kitap.stok_sayisi}, ${kitap.fiyat}, '${kitap.aciklama || ''}')">Düzenle</button>
                            <button class="btn btn-kirmizi" onclick="kitapSil(${kitap.kitap_id})">Sil</button>
                        </td>
                    </tr>
                `;
            });
        })
        .catch(err => console.error('Kitaplar çekilemedi:', err));
}

function kitapFormuAc(islem, id='', adi='', yazarId='', kategoriId='', yayineviId='', sayfa='', stok='', fiyat='', aciklama=''){
    document.getElementById('kitapFormKutusu').style.display = 'block';

    //Dropları doldur
    doldurSelect('/api/yazar/yazarlarigetir', 'kitapYazarId', 'yazar_id', 'yazar_adi', yazarId);
    doldurSelect('/api/kategori/kategorilerigetir', 'kitapKategoriId', 'kategori_id', 'kategori_adi', kategoriId);
    doldurSelect('/api/yayinevi/yayinevlerinigetir', 'kitapYayineviId', 'yayinevi_id', 'yayinevi_adi', yayineviId);

    if (islem === 'ekle'){
        document.getElementById('kitapFormBaslik').innerText = 'Yeni Kitap Ekle';
        document.getElementById('kitapFormu').reset();
        document.getElementById('kitapId').value = '';
    }else{
        document.getElementById('kitapFormBaslik').innerText = 'Kitabı Güncelle';
        document.getElementById('kitapId').value = id;
        document.getElementById('kitapAdi').value = adi;
        document.getElementById('kitapSayfaSayisi').value = sayfa;
        document.getElementById('kitapStok').value = stok;
        document.getElementById('kitapFiyat').value = fiyat;
        document.getElementById('kitapAciklama').value = aciklama;
    }
}

function kitapFormuKapat(){
    document.getElementById('kitapFormKutusu').style.display = 'none';
}

//Select elementini apiden doldur
function doldurSelect(apiUrl, selectId, idKey, adKey,seciliId){
    fetch(apiUrl)
        .then(res => res.json())
        .then(data => {
            const select = document.getElementById(selectId);
            select.innerHTML = '<option value="">Seçiniz</option>';
            data.forEach(item => {
                const selected = (String(item[idKey]) === String(seciliId)) ? 'selected' : '';
                select.innerHTML += `<option value="${item[idKey]}" ${selected}>${item[adKey]}
                </option>`;
            });
        });
}

//Kitap formu submit
document.getElementById('kitapFormu').addEventListener('submit', function (e){
    e.preventDefault();

    const id = document.getElementById('kitapId').value;
    const url = id ? '/api/kitap/guncelle' : '/api/kitap/ekle';

    const formData = new URLSearchParams();
    if(id) formData.append('id', id);
    formData.append('kitapAdi', document.getElementById('kitapAdi').value);
    formData.append('yazarId', document.getElementById('kitapYazarId').value);
    formData.append('kategoriId', document.getElementById('kitapKategoriId').value);
    formData.append('yayineviId', document.getElementById('kitapYayineviId').value);
    formData.append('sayfaSayisi', document.getElementById('kitapSayfaSayisi').value);
    formData.append('stok', document.getElementById('kitapStok').value);
    formData.append('fiyat', document.getElementById('kitapFiyat').value);
    formData.append('aciklama', document.getElementById('kitapAciklama').value);
    fetch(url, {method: 'POST', body:formData})
        .then(res => res.json())
        .then(result => {
            if(result.success){
                alert(id ? 'Kitap güncellendi.' : 'Kitap eklendi.');
                kitapFormuKapat();
                kitaplariGetir();
            } else{
                alert('İşlem başarısız.');
            }
        });
});

function kitapSil(id){
    if (confirm('Bu kitabı silmek istediğinize emin misiniz?')){
        fetch('/api/kitap/sil', {
            method : 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'id=' + id
        }).then(() => kitaplariGetir());
    }
}

//İndirim formu
function indirimFormuAc(){
    document.getElementById('indirimKutusu').style.display = 'block';
}

document.getElementById('indirimFormu').addEventListener('submit', function (e){
    e.preventDefault();
    const oran = document.getElementById('indirimOrani').value;

    if (!confirm('Tüm kitaplara %' + oran + ' indirim uygulanacak. Emin misiniz?')) return;

    fetch('/api/kitap/indirim', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded'},
        body: 'oran=' + oran
    })
        .then(res => res.json())
        .then(result => {
            if (result.success){
                alert('İndirim uygulandı!');
                document.getElementById('indirimKutusu').style.display = 'none';
                kitaplariGetir();
            }
        });
});

// Kategori yönetimi
function kategorileriGetir(){
    fetch('/api/kategori/kategorilerigetir')
        .then(res => res.json())
        .then(data => {
            // ID'ye göre sırala (kategori_id)
            data.sort((a, b) => a.kategori_id - b.kategori_id);
            const tablo = document.getElementById('kategoriTabloGovdesi');
            tablo.innerHTML = '';
            data.forEach(k => {
                tablo.innerHTML += `
                    <tr>
                        <td>${k.kategori_id}</td>
                        <td>${k.kategori_adi}</td>
                        <td>
                            <button class="btn btn-sari" onclick="kategoriFormuAc('guncelle', ${k.kategori_id}, '${k.kategori_adi}')">Düzenle</button>
                            <button class="btn btn-kirmizi" onclick="kategoriSil(${k.kategori_id})">Sil</button>    
                        </td>
                    </tr>`;
            });
        });
}

function kategoriFormuAc(islem, id='', adi=''){
    document.getElementById('kategoriFormKutusu').style.display = 'block';
    if (islem === 'ekle'){
        document.getElementById('kategoriFormu').reset();
        document.getElementById('kategoriFormId').value = '';
    }else{
        document.getElementById('kategoriFormId').value = id;
        document.getElementById('kategoriFormAdi').value = adi;
    }
}

document.getElementById('kategoriFormu').addEventListener('submit', function (e){
    e.preventDefault();
    const id = document.getElementById('kategoriFormId').value;
    const url = id ? '/api/kategori/guncelle' : '/api/kategori/ekle';
    const formData = new URLSearchParams();
    if (id) formData.append('id', id);
    formData.append('kategoriAdi', document.getElementById('kategoriFormAdi').value);

    fetch(url, { method: 'POST', body: formData })
        .then(res => res.json())
        .then(result => {
            if(result.success){
                alert(id ? 'Kategori güncellendi.' : 'Kategori eklendi.');
                document.getElementById('kategoriFormKutusu').style.display = 'none';
                kategorileriGetir();
            }
        });
});

function kategoriSil(id){
    if(confirm('Bu kategoriyi silmek istediğinize emin misiniz?')){
        fetch('/api/kategori/sil', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'id=' + id
        }).then(() => kategorileriGetir());
    }
}

// Yazar Yönetimi

function yazarlariGetir(){
    fetch('/api/yazar/yazarlarigetir')
        .then(res => res.json())
        .then(data => {
            // ID'ye göre sırala (yazar_id)
            data.sort((a, b) => a.yazar_id - b.yazar_id);
            const tablo = document.getElementById('yazarTabloGovdesi');
            tablo.innerHTML = '';
            data.forEach(y => {
                tablo.innerHTML += `
                    <tr>
                        <td>${y.yazar_id}</td>
                        <td>${y.yazar_adi}</td>
                        <td>
                            <button class="btn btn-sari" onclick="yazarFormuAc('guncelle', ${y.yazar_id}, '${y.yazar_adi}', '${y.biyografi || ''}')">Düzenle</button>
                            <button class="btn btn-kirmizi" onclick="yazarSil(${y.yazar_id})">Sil</button>
                        </td>
                    </tr>`;
            });
        });
}

function yazarFormuAc(islem, id='', adi='', biyografi=''){
    document.getElementById('yazarFormKutusu').style.display = 'block';
    if (islem === 'ekle'){
        document.getElementById('yazarFormu').reset();
        document.getElementById('yazarFormId').value = '';
    }else{
        document.getElementById('yazarFormId').value = id;
        document.getElementById('yazarFormAdi').value = adi;
        document.getElementById('yazarFormBiyografi').value = biyografi;
    }
}

document.getElementById('yazarFormu').addEventListener('submit', function (e){
    e.preventDefault();
    const id = document.getElementById('yazarFormId').value;
    const url = id ? '/api/yazar/guncelle' : '/api/yazar/ekle';
    const formData = new URLSearchParams();
    if (id) formData.append('id', id);
    formData.append('yazarAdi', document.getElementById('yazarFormAdi').value);
    formData.append('biyografi', document.getElementById('yazarFormBiyografi').value);

    fetch(url, { method: 'POST', body: formData })
        .then(res => res.json())
        .then(result => {
            if(result.success){
                alert(id ? 'Yazar güncellendi.' : 'Yazar eklendi.');
                document.getElementById('yazarFormKutusu').style.display = 'none';
                yazarlariGetir();
            }
        });
});

function yazarSil(id){
    if(confirm('Bu yazarı silmek istediğinize emin misiniz?')){
        fetch('/api/yazar/sil', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'id=' + id
        }).then(() => yazarlariGetir());
    }
}

// Yayınevi Yönetimi
function yayinevleriniGetir(){
    fetch('/api/yayinevi/yayinevlerinigetir')
        .then(res => res.json())
        .then(data => {
            // ID'ye göre sırala (yayinevi_id)
            data.sort((a, b) => a.yayinevi_id - b.yayinevi_id);
            const tablo = document.getElementById('yayineviTabloGovdesi');
            tablo.innerHTML = '';
            data.forEach(y => {
                tablo.innerHTML += `
                    <tr>
                        <td>${y.yayinevi_id}</td>
                        <td>${y.yayinevi_adi}</td>
                        <td>
                            <button class="btn btn-sari" onclick="yayineviFormuAc('guncelle', ${y.yayinevi_id}, '${y.yayinevi_adi}')">Düzenle</button>
                            <button class="btn btn-kirmizi" onclick="yayineviSil(${y.yayinevi_id})">Sil</button>
                        </td>
                    </tr>`;
            });
        });
}

function yayineviFormuAc(islem, id='', adi=''){
    document.getElementById('yayineviFormKutusu').style.display = 'block';
    if (islem === 'ekle'){
        document.getElementById('yayineviFormu').reset();
        document.getElementById('yayineviFormId').value = '';
    }else{
        document.getElementById('yayineviFormId').value = id;
        document.getElementById('yayineviFormAdi').value = adi;
    }
}

document.getElementById('yayineviFormu').addEventListener('submit', function (e){
    e.preventDefault();
    const id = document.getElementById('yayineviFormId').value;
    const url = id ? '/api/yayinevi/guncelle' : '/api/yayinevi/ekle';
    const formData = new URLSearchParams();
    if (id) formData.append('id', id);
    formData.append('yayineviAdi', document.getElementById('yayineviFormAdi').value);

    fetch(url, { method: 'POST', body: formData })
        .then(res => res.json())
        .then(result => {
            if(result.success){
                alert(id ? 'Yayınevi güncellendi.' : 'Yayınevi eklendi.');
                document.getElementById('yayineviFormKutusu').style.display = 'none';
                yayinevleriniGetir();
            }
        });
});

function yayineviSil(id){
    if(confirm('Bu yayınevini silmek istediğinize emin misiniz?')){
        fetch('/api/yayinevi/sil', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'id=' + id
        }).then(() => yayinevleriniGetir());
    }
}