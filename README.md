# Ana Ekran (Android — Kotlin / Jetpack Compose)

Bu klasör, web arayüzüyle birebir aynı görsel tasarıma sahip gerçek bir **Android (Kotlin / Jetpack Compose)** uygulamasıdır.

## Özellikler

- **Yüklü Uygulamaları Listeleme:** `PackageManager` ve `QUERY_ALL_PACKAGES` izniyle telefonunuzdaki tüm başlatılabilir uygulamaları otomatik çeker.
- **Canlı Yenileme:** Yeni uygulama yüklendiğinde veya kaldırıldığında `BroadcastReceiver` ile liste otomatik güncellenir.
- **Gerçek Baskın Renk Analizi:** `ColorAnalyzer.kt`, her uygulama simgesinin piksellerini doygunluk ve görünürlük ağırlıklı 36 dilimli Hue histogramıyla tarayarak baskın rengi hesaplar (`HEX`, `HSL`, `RGB` ve Türkçe renk ailesi).
- **Tek Tuşla Sıralama:** `Özel`, `A–Z / Z–A` (Türkçe `Collator` ile) ve `Renk` (Kırmızı → Turuncu → Sarı → Yeşil → Turkuaz → Mavi → Mor → Pembe → Nötr) modları arasında akıcı `animateItem` geçişi.
- **Anlık Arama ve Doğrudan Açma:** Uygulama adı, kategori, renk adı veya paket adına göre filtreleme. Bir simgeye dokunarak veya klavyeden **Ara** tuşuna basarak ilk eşleşen uygulamayı hemen açar.
- **Alt Rıhtım (Dock) ve Renk Detayları:** Herhangi bir simgeye uzun basarak baskın renk bilgilerini kopyalayabilir, rıhtıma sabitleyebilir (en fazla 4 uygulama) veya Android uygulama ayarlarını açabilirsiniz.
- **Duvar Kâğıtları:** Web uygulamasındaki `Alpler`, `Fiyort`, `Çöl` ve `Gece` arka planlarıyla gelir.

## Derleme ve Çalıştırma

1. **Android Studio**'yu açın.
2. **Open** seçeneğiyle doğrudan bu `android/` klasörünü seçin.
3. Gradle senkronizasyonunun tamamlanmasını bekleyin (JDK 17 ve Android SDK 35 kullanılır).
4. Telefonunuzu USB hata ayıklama ile bağlayın (veya bir emülatör seçin) ve **Run (▶)** tuşuna basın.

### Varsayılan Ana Ekran (Launcher) Yapmak İsterseniz

`app/src/main/AndroidManifest.xml` dosyasında yorum satırına alınmış şu iki satırı açmanız yeterlidir:

```xml
<category android:name="android.intent.category.HOME" />
<category android:name="android.intent.category.DEFAULT" />
```

Ardından uygulamayı yeniden yükleyip Android ayarlarından **Varsayılan ana ekran uygulaması** olarak seçebilirsiniz.
