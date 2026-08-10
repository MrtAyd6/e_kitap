document.addEventListener('DOMContentLoaded', () => {
    //oturumdaki kullanıcı bilgilerini çek
    profilBilgileriniGetir();
    //Sayfa yüklendiğinde siparişleri getir
    fetchOrders();

    //Profil güncelleme
    const profileForm = document.getElementById("profileForm");
    if (profileForm){
        profileForm.addEventListener('submit', function (e) {
            e.preventDefault(); //Sayfa yenilenmesin

            //Formdaki verileri al
            const formData = new FormData(this);
            const data = Object.fromEntries(formData.entries());

            //Backende gönder
            fetch('/api/kullanici/guncelle', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: new URLSearchParams(data)
            })
                .then(response => response.json())
                .then(result => {
                    if(result.success){
                        alert('Profil bilgileri başarıyla güncellendi.');
                    }else {
                        alert('Hata: ' + result.message);
                    }
                })
                .catch(error => console.error('Profil güncelleme hatası:', error));
        });
    }

    //Şifre güncelleme
    const passwordForm = document.getElementById('passwordForm');
    if(passwordForm){
        passwordForm.addEventListener('submit', function (e) {
            e.preventDefault();

            const formData = new FormData(this);
            const data = Object.fromEntries(formData.entries());

            //Şifre onay kontrolü
            if (data.newPassword !== data.confirmPassword){
                alert('Yani şifre ile şifre onayı eşleşmiyor!');
                return;
            }

            //Yeni şifre boş mu kontrolü
            if(data.newPassword.length < 3){
                alert('Yeni şifre en az 3 karakter olmalıdır.');
                return;
            }

            fetch('/api/kullanici/sifre-degistir', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    currentPassword: data.currentPassword,
                    newPassword: data.newPassword
                })
            })
                .then(response => response.json())
                .then(result => {
                    if(result.success){
                        alert('Şifreniz başarıyla güncellendi.');
                        passwordForm.reset();
                    }else {
                        alert('Hata: ' + result.message);
                    }
                })
                .catch(error => console.error('Şifre güncelleme hatası:',error));
        });
    }

    //Bakiye Yükleme
    const bakiyeForm = document.getElementById('bakiyeForm');
    if(bakiyeForm){
        bakiyeForm.addEventListener('submit', function (e) {
            e.preventDefault();

            const formData = new FormData(this);
            const data = Object.fromEntries(formData.entries());

            fetch('/api/kullanici/bakiye-yukle', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: new URLSearchParams(data)
            })
                .then(response => response.json())
                .then(result => {
                    if(result.success){
                        alert(result.message);
                        bakiyeForm.reset();
                        //Bakiyeyi güncelle
                        const navbarBakiye = document.getElementById('navbarBakiye');
                        if(navbarBakiye) navbarBakiye.textContent = result.yeniBakiye.toFixed(2);
                    }else {
                        alert('Hata: ' + result.message);
                    }
                })
                .catch(error => console.error('Bakiye yükleme hatası:',error));
        });
    }
});

//Siparişleri backendden çekme
function fetchOrders(){
    const tableBody = document.getElementById('ordersTableBody');

    //backendden gelene kadar yükleniyor yazısı
    if(tableBody) tableBody.innerHTML = '<tr><td colspan="4">Sipaişler yükleniyor...</td></tr>';

    fetch('/api/sepet/siparislerim')
        .then(response => {
            if(response.status === 401) return [];
            return response.json();
        })
        .then(orders => {
            if(!Array.isArray(orders) || orders.length === 0){
                tableBody.innerHTML = '<tr><td colspan="5">Henüz siparişiniz bulunmamaktadır.</td></tr>';
                return;
            }

            //Gelen verilerle tabloyu doldur
            tableBody.innerHTML = '';
            orders.forEach(order => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>#${order.siparis_id}</td>
                    <td>${order.siparis_tarih}</td>
                    <td>${order.kitap_adi}</td>
                    <td>${order.siparis_tutar.toFixed(2)} TL </td>
                `;
                tableBody.appendChild(row);
            });
        })
        .catch(error => {
            console.error('Siparişler çekilirken hata:', error);
            if(tableBody) tableBody.innerHTML = '<tr><td colspan="5">Siparişler yüklenemedi</td></tr>';
        });
}

//sessiondan giriş yapan kullanıcının bilgilerini çek
function profilBilgileriniGetir(){
    fetch('/api/kullanici/profil')
        .then(response => {
            if (response.status === 401){
                //Oturum yok, giriş sayfasına yönlendir
                alert('Oturumunuz sona erdi. Lütfen tekrar giriş yapın.');
                window.location.href = 'giris.html';
                return null;
            }
            return response.json();
        })
        .then(data => {
            if (data === null) return;

            //Form alanlarını doldur
            const isimInput = document.getElementById('profilIsim');
            const kAdiInput = document.getElementById('profilKullaniciAdi');
            const navbarAdi = document.getElementById('navbarKullaniciAdi');

            if (isimInput) isimInput.value = data.kullanici_isim || '';
            if (kAdiInput) kAdiInput.value = data.kullanici_adi || '';
            if (navbarAdi) navbarAdi.textContent = data.kullanici_isim || 'Profil';
            
            const navbarBakiye = document.getElementById('navbarBakiye');
            if (navbarBakiye) navbarBakiye.textContent = (data.kullanici_bakiye || 0).toFixed(2);
        })
        .catch(error => {
            console.error('Profil bilgileri çekilirken hata:', error);
        });
}

function cikisYap(){
    fetch('/api/auth/cikis', {method: 'POST' })
        .then(response => response.json())
        .then(data => {
            if (data.success){
                window.location.href = 'giris.html';
            }
        })
        .catch(error => console.error('Çıkış hatası:', error));
}