document.addEventListener('DOMContentLoaded', () => {
    sepetiYukle();
    bakiyeGetir();

    //Satın al butonu
    const btnSatinAl = document.getElementById('btnSatinAl');
    if (btnSatinAl){
        btnSatinAl.addEventListener('click', satinAl);
    }
});

function sepetiYukle(){
    fetch('/api/sepet/getir')
        .then(response => {
            if (response.status === 401){
                alert('Lütfen giriş yapın.');
                window.location.href = 'giris.html';
                return null;
            }
            return response.json();
        })
        .then(data => {
            if (data === null) return;

            const icerik = document.getElementById('sepetIcerik');
            const altBlok = document.getElementById('sepetAlt');
            const toplamText = document.getElementById('toplamTutarText');
            const sepetTutar = document.getElementById('sepetTutar');

            if (!data.kitaplar || data.kitaplar.length === 0){
                icerik.innerHTML = '<p class="bos-sepet">Seperiniz boş.</p>';
                altBlok.style.display = 'none';
                return;
            }

            //Sepet listesini oluştur
            let html = '<table class="sepet-tablo"><thead><tr><th>Kitap Adı</th><th>Fiyat</th><th>İşlem</th></tr></thead><tbody>';

            data.kitaplar.forEach(kitap => {
                html += `
                    <tr>
                        <td>${kitap.kitap_adi}</td>
                        <td>${kitap.fiyat.toFixed(2)} TL</td>
                        <td>
                            <button class="btn-kaldir" onclick="sepettenKaldir(${kitap.kitap_id})">
                                Kaldır
                            </button>
                        </td>
                    </tr>
                `;
            });

            html += '</tbody></table>';
            icerik.innerHTML = html;

            //Toplam tutarı göster
            toplamText.textContent = data.toplamTutar.toFixed(2);
            sepetTutar.textContent = data.toplamTutar.toFixed(2);
            altBlok.style.display = 'flex';
        })
        .catch(error => {
            console.error('Sepet yüklenirken hata.', error);
            document.getElementById('sepetIcerik').innerHTML = '<p>Sepet yüklenemdi.</p>';
        });
}

function sepettenKaldir(kitapId){
    fetch('/api/sepet/kaldir', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: 'kitapId=' + kitapId
    })
        .then(res => res.json())
        .then(result => {
            if (result.success){
                sepetiYukle();  //Sayfayı yenile
            }
        })
        .catch(error => console.error('Sepetten kaldırma hatası:', error));
}

function satinAl(){
    if(!confirm('Sepetinizdeki ürünleri satın almak istediğinize emin misiniz?')){
        return;
    }

    fetch('/api/sepet/satin-al', { method: 'POST' })
        .then(res => res.json())
        .then(result => {
            if (result.success){
                alert(result.message);
                sepetiYukle();  //Sepeti temizlenmiş olarak yenile
            }else{
                alert('Hata: ' + result.message);
            }
        })
        .catch(error => console.error('Satın alma hatas:', error));
}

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