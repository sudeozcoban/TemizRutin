# Temiz Rutin

Cilt bakım ürünlerinin içerik listelerini tarayan, kişisel hassasiyetlere göre uyaran ve rutindeki ürünlerin birbiriyle **çakışıp çakışmadığını** kontrol eden bir Android uygulaması.

"Java ile Android Programlama" dersi dönem projesi olarak geliştirilmiştir.

> Bu uygulama bilgilendirme amaçlıdır, tıbbi tavsiye değildir. Şüphede bir dermatoloğa danışın.

## Ne yapar?

- **Ara:** Ürünü adıyla ya da barkoduyla bulur. Barkod elle yazılabilir veya kamerayla okutulabilir.
- **Detay ve analiz:** İçerik listesini tarar ve sonucu üç seviyede gösterir: *Temiz görünüyor*, *Dikkat*, *Uyarı*. İşaretlenen içerikler renkli çiplerle vurgulanır.
- **Rutinim:** Seçilen ürünler telefonda kalıcı olarak saklanır. Ürünler arasındaki olası çakışmalar (örneğin retinoid ile asit) listenin üstünde uyarı kartı olarak görünür. Bir ürünü kaydırarak silebilir, "Geri al" ile döndürebilirsiniz.
- **Ayarlar:** Alkol uyarısı ve parfümsüz ürünleri öne çıkarma filtreleri ile alerjik/hassas olunan içeriklerin listesi.
- **Hassas olunan içerik kontrolü:** Listedeki bir içerik bir üründe geçerse kırmızı uyarı verilir.

## Kullanılan teknolojiler

| Alan | Teknoloji |
|---|---|
| Dil | Java, XML (ViewBinding) |
| Arayüz | Material Components, BottomNavigationView, Fragment, RecyclerView (ListAdapter + DiffUtil) |
| Ağ | Retrofit, OkHttp, Gson |
| Görseller | Glide |
| Kalıcı veri | Room (rutin ve hassas içerikler), SharedPreferences (filtre tercihleri) |
| Mimari | MVVM: ViewModel, LiveData, Repository |
| Barkod | Google Code Scanner (ML Kit), kamera izni gerektirmez |

Minimum Android sürümü: API 24.

## Veri kaynağı

Ürün bilgileri [Open Beauty Facts](https://world.openbeautyfacts.org) açık veritabanından gelir. API anahtarı gerektirmez.

- `GET api/v2/product/{barkod}.json` ile barkoddan ürün çekilir.
- `GET cgi/search.pl` ile ürün adına göre arama yapılır.

Veriler gönüllüler tarafından girildiği için bazı ürünlerde içerik listesi eksik veya düzensiz olabilir. Böyle ürünlerde uygulama "analiz yapılamadı" der ve tahmin yürütmez.

## Mimari

```
com.example.temizrutin
├── data
│   ├── local        Room: entity, DAO, AppDatabase
│   ├── remote       Retrofit servisi ve API modelleri
│   └── repository   ProductRepository (API + veritabanını birleştirir)
├── model            Product, Resource, AnalysisResult, Conflict
├── ui
│   ├── search       Ara ekranı + SearchViewModel
│   ├── routine      Rutinim ekranı + RoutineViewModel
│   ├── settings     Ayarlar ekranı + SettingsViewModel
│   ├── detail       Detay ekranı + DetailViewModel
│   └── common       Ortak liste adaptörü
└── util             IngredientAnalyzer, ConflictChecker, ConflictRules, PrefsManager
```

Ekranlar veriyi doğrudan API'den ya da veritabanından almaz. Her şey ViewModel üzerinden Repository'ye gider. Yükleniyor, başarılı ve hata durumları `Resource` sınıfıyla taşınır, ekranlar bu duruma göre çember, liste ya da hata mesajı gösterir.

## Çakışma kontrolcüsü nasıl çalışır?

Kurallar `app/src/main/assets/conflict_rules.json` dosyasındadır. Dosyada iki bölüm bulunur:

- **groups:** İçerik grupları (retinoidler, AHA, BHA, benzoil peroksit, C vitamini gibi) ve her grubun INCI adları.
- **rules:** Hangi iki grubun birlikte kullanılınca hangi seviyede (`CAUTION` / `WARNING`) ve hangi mesajla uyarı üreteceği.

`ConflictChecker`, rutindeki ürünlerin içerik listelerini ayrıştırır (küçük harfe çevirir, aksan ve Türkçe karakter farklarını giderir) ve **farklı iki ürün** arasında bir kuralın iki tarafını da bulursa uyarı üretir. Aynı ürünün kendi içindeki birlikteliği (formülasyon kasıtlıdır) çakışma sayılmaz.

Kural listesi genel bilgiye dayanan bir başlangıç setidir ve bilinçli olarak küçük tutulmuştur. Yeni kural eklemek için JSON dosyasına bir giriş eklemek yeterlidir, kod değişikliği gerekmez.

## Çalıştırma

1. Projeyi Android Studio ile açın ve Gradle senkronizasyonunun bitmesini bekleyin.
2. Emulator ya da USB hata ayıklama açık bir telefon seçin.
3. **Run** ile çalıştırın. İnternet bağlantısı gerekir.

Kamerayla barkod okuma için cihazda Google Play hizmetleri bulunmalıdır. Emulator'de Play Store'lu bir sistem görüntüsü kullanın ya da gerçek bir telefonda deneyin.

## Bilinen sınırlamalar

- Open Beauty Facts arama isteklerini dakikada 10 ile sınırlar. Arka arkaya çok sık arama yapılırsa hata alınabilir, uygulama bunu "Tekrar dene" düğmesiyle gösterir.
- Bazı ürünlerde içerik listesi farklı dillerde karışık girilmiştir. Uygulama bunu temizlemeye çalışır ama her durumda kusursuz değildir.
- Uygulama yalnızca açık tema ile tasarlanmıştır.
- Çakışma kuralları kapsamlı bir klinik veri tabanı değildir.

## Geliştirici

[@sudeozcoban](https://github.com/sudeozcoban)
