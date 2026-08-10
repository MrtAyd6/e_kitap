document.addEventListener('DOMContentLoaded', () => {
    // URLden 'id parametresini yakala
    const urlParams = new URLSearchParams(window.location.search);
    const bookId = urlParams.get('id');

    // Eğer URL'de ID yoksa anasayfaya geri gönder
    if (!bookId){
        alert("Geçersiz kitap ID'si.");
        window.location.href = "anasayfa.html";
        return;
    }

    // ID varsa kitap verilerini çek
    fetchBookDetails(bookId);
    bakiyeGetir();
});

function fetchBookDetails(id){
    // Backende Get isteği at
    fetch(`/api/kitap/kitapgetir?id=${id}`)
        .then(response => {
            if(!response.ok) {
                throw new Error("Kitap bulunamadı");
            }
            return response.json();
        })
        .then(book => {
            //Gelen veriyle elemanları doldur
            document.getElementById('bookName').textContent = book.kitap_adi;
            document.getElementById('bookTitle').textContent = book.kitap_adi;
            document.getElementById('bookPrice').textContent = book.fiyat + "TL";

            //Kapak görseli
            const coverImg = document.querySelector('.book-cover');
            if(coverImg) coverImg.src = `Images/${book.kitap_id}.jpg`;

            document.getElementById('bookDescription').textContent = book.aciklama;

            //Yazar adını çek
            fetch(`/api/yazar/yazargetir?id=${book.yazar_id}`)
                .then(res => res.json())
                .then(yazar => {
                    document.getElementById('bookAuthor').textContent = yazar.yazar_adi;
                })
                .catch(() => {
                    document.getElementById('bookAuthor').textContent = "Bilinmiyor";
                });

            //Yayınevi adını çek
            fetch(`/api/yayinevi/yayinevigetir?id=${book.yayinevi_id}`)
                .then(res => res.json())
                .then(yayinevi => {
                    document.getElementById('bookPublisher').textContent = yayinevi.yayinevi_adi;
                    const mailEl = document.getElementById('bookPublisherMail');
                    if (mailEl){
                        mailEl.innerHTML = yayinevi.yayinevi_mail
                            ? '<a href="mailto:' + yayinevi.yayinevi_mail + '">' + yayinevi.yayinevi_mail + '</a>'
                            : 'Bilgi yok';
                    }
                })
                .catch(() => {
                    document.getElementById('bookPublisher').textContent = "Bilinmiyor";
                });

            //Kategori adını çek
            fetch(`/api/kategori/kategorigetir?id=${book.kategori_id}`)
                .then(res => res.json())
                .then(kategori => {
                    document.getElementById('bookCategory').textContent = kategori.kategori_adi;
                })
                .catch(() => {
                    document.getElementById('bookCategory').textContent = "Bilinmiyor";
                });

            //Sayfa sayısını doldur
            document.getElementById('bookPageCount').textContent = book.sayfa_sayisi;

            //Stok bittiyse Sepete ekle butonunu devre dışı bırak
            if (book.stok_sayisi !== undefined && book.stok_sayisi <= 0){
                document.getElementById('bookPrice').textContent = "Tükendi";
                document.getElementById('bookPrice').style.color = "#e74c3c";
                const btn = document.getElementById('btnAddToCart');
                if (btn){
                    btn.textContent = "Stokta Yok";
                    btn.disabled = true;
                    btn.style.background = "#ccc";
                    btn.style.cursor = "not-allowed";
                }
            }else{
                //Sepete ekle butonuna IDyi bağla
                setupAddToCartButton(id);
            }
        })
        .catch(error => {
            console.error('Hata:', error);
            alert("Kitap bilgileri yüklenirken bir hata oluştu.");
        });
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

function setupAddToCartButton(bookId){
    const btnAddToCart = document.getElementById('btnAddToCart');
    if (btnAddToCart){
        btnAddToCart.addEventListener('click', () => {
            //Sepete ekleme işlemi
            fetch('/api/sepet/ekle', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: 'kitapId=' + bookId
            })
                .then(res => res.json())
                .then(result => {
                    if(result.success){
                        alert("Kitap sepete eklendi");
                    }else{
                        alert("Hata: " + result.message);
                    }
                })
                .catch(error => console.error("Sepete ekleme hatası:", error));
        });
    }
}