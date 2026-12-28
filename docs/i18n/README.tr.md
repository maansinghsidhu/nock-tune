# NockTune — Çevrimdışı Ok FOC, Omurga (Spine) Ayarlayıcı, 1:1 Gez Şeridi ve Hedef Çizeri

**NockTune** (`com.northfield.nocktune`), okçular ve avcılar için tasarlanmış özel, çevrimdışı öncelikli bir Android balistik ve ayar çalışma tezgahıdır. Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance ve Android PrintManager kullanılarak geliştirilmiştir.

## Temel Özellikler

1. **Ok Laboratuvarı ve Denge Kirişi (Arrow Lab &amp; Balance Beam)**
   - Gövde GPI, uç ağırlığı, insert, yelek ve nok ağırlıklarını girin.
   - FOC (Ağırlık merkezi), toplam ağırlık, tahmini hız (FPS), kinetik enerji (KE), momentum ve GPP değerlerini anında hesaplayın.
   - Canlı denge kirişi ile fiziksel denge noktasını görselleştirin.

2. **İnteraktif Hedef Yüzü Çizeri (Target Plotter)**
   - WA 10-Halkası, NFAA 5-Nokta ve Vegas 3-Halkalı hedef yüzleri.
   - Yakınlaştırma, kaydırma ve hassas atış yerleşimi.
   - CEP 50% (Dairesel Hata Olasılığı), ortalama yarıçap, maksimum yayılım ve sanal gez tıklama kayması hesaplamaları.

3. **1:1 Ölçekli Gez Şeridi Stüdyosu (Sight Tape Studio)**
   - 20yd - 60yd (veya 18m - 55m) pin işaretlerinden özel gez şeritleri oluşturun.
   - Fiziksel kalibrasyon cetveli (50 mm / 2.00 in) ile 1:1 DPI kalibreli PrintManager PDF çıktıları.
   - Soğuk hava hız düşüşü ön ayarları (Pro).

4. **Garaj, AI Koçu ve Bulut Senkronizasyonu**
   - Gemini 2.5 Flash veya çevrimdışı balistik kural motoru tarafından desteklenen kağıt yırtığı ve av ucu AI koçu teşhisleri.
   - %100 çevrimdışı işlevsellik; isteğe bağlı Google ile Oturum Açma desteğiyle çoklu cihaz bulut senkronizasyonu.

## Teknoloji Altyapısı
- **Dil:** %100 Kotlin
- **Arayüz:** Jetpack Compose &amp; Material 3 (Material You Dinamik Renk ve Dış Mekan Yüksek Kontrastlı Güneş Modu ile)
- **Veritabanı:** Room (Yerel çevrimdışı öncelikli)
- **Bileşenler:** Jetpack Glance uygulama widget'ları ve Hızlı Ayarlar Kutucuğu
- **Lisans Yönetimi:** EntitlementRepository (Çevrimdışı Önizleme seçeneğiyle Ücretsiz ve Pro katmanları)

## Lisans
Bu proje MIT Lisansı altında açık kaynaklıdır.
