document.getElementById('kayitFormu').addEventListener('submit', function (e) {
    e.preventDefault();

    const kIsim = document.getElementById('isim').value;
    const kAdi = document.getElementById('kullaniciAdi').value;
    const kSifre = document.getElementById('sifre').value;
    const kSifreOnay = document.getElementById('sifreOnay').value;

    if (kSifre === kSifreOnay){
        //Verileri form formatına çevir
        const formData = new URLSearchParams();
        formData.append('kullaniciIsim', kIsim);
        formData.append('kullaniciAdi', kAdi);
        formData.append('sifre', kSifre);

        //javaya istek at
        fetch('/api/auth/kayit', {
            method: 'POST',
            body: formData
        })
            .then(response => response.json())
            .then(data => {
                if(data.success === true){
                    //Kayıt başarılı
                    document.getElementById('hataMesaji').style.display = 'none';
                    alert('kayıt başarılı');
                    window.location.href = "giris.html";
                }else {
                    //Kayıt başarısız
                    document.getElementById('hataMesaji').style.display = 'block';
                    alert('kayıt başarısız');
                }
            })
            .catch(error => {
                console.error("Sunucuya bağlanırken hata oluştu: ", error);
                alert('sunucu');

            });
    }else{
        console.error("Şİfreler uyuşmuyor");
        alert('şifreler uyuşmuyor.');
    }
});