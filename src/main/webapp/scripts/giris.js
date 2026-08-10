


document.getElementById('girisFormu').addEventListener('submit', function (e) {
    e.preventDefault();     //Formun sayfayı yenilemesini engeller

    const kAdi = document.getElementById('kullaniciAdi').value;
    const sifre = document.getElementById('sifre').value;

    //verileri form formatına çevir
    const formData = new URLSearchParams();
    formData.append('kullaniciAdi', kAdi);
    formData.append('sifre', sifre);

    //Javaya istek at
    fetch('/api/auth/giris', {
        method: 'POST',
        body: formData
    })
        .then(response => response.json())
        .then(data => {
            if (data.success === true){
                //Giriş başarılı
                document.getElementById('hataMesaji').style.display = 'none';

                //Rol kontrolü
                if(data.rol === 'admin'){
                    window.location.href = "admin.html";
                }else{
                    window.location.href = "anasayfa.html";
                }
            }else{
                //Giriş başarısız
                document.getElementById('hataMesaji').style.display = 'block';
            }
        })
        .catch(error => {
            console.error("Sunucuya bağlanırken hata oluştu: ", error);
        });
});