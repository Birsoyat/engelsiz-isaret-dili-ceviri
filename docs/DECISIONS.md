# LinguScribe — Karar Defteri (DECISIONS.md)

Bu doküman, LinguScribe (Türk İşaret Dili Çeviri Uygulaması) projesinin geliştirilmesi sırasında alınan mimari, arayüz ve algoritma kararlarını belgeler.

---

## 1. Platform ve Framework Kararları

| Karar | Seçim | Gerekçe |
|---|---|---|
| Mobil Platform | Android Native (Kotlin) | MediaPipe Tasks API'sinin Android entegrasyonu en olgun çözümdür; düşük gecikmeli kamera akışı sağlar. |
| UI Framework | Jetpack Compose (Material3) | Tonal layering, yuvarlatılmış kartlar ve dynamic layout'lar Compose declarative yapısıyla daha az sürtünmeyle kodlanır. |
| Tipografi | System Default (Atkinson Hyperlegible / Plus Jakarta Sans esinlenmeli) | Kullanıcı cihazlarındaki yüksek erişilebilirlik ve net okunabilirlik standartlarına uyum sağlar. |

---

## 2. Yapay Zeka ve Model Kararları

| Karar | Seçim | Gerekçe |
|---|---|---|
| El Takip Motoru | MediaPipe Tasks — Hand Landmarker | 21 eklem noktasının (63 float) 3D koordinatlarını yüksek FPS ile çıkartır. |
| Model Mimarisi | GRU (RNN) — 30 Kare Kayan Pencere | Görüntü yerine 63 koordinat dizisi işlendiği için CNN gerekmez; GRU mobilde çok az kaynak tüketir. |
| Model Formatı | LiteRT (.tflite INT8 Kuantize) | TensorFlow Lite'ın güncel sürüm adlandırması; INT8 kuantizasyon model boyutunu <15 MB seviyesine indirir. |
| Kişisel İşaret Tanıma | Dynamic Time Warping (DTW) Matcher | Cihaz üzerinde küçük örnek setiyle (8-10 tekrar) anında model eğitmeden dinamik zaman esnetmeli mesafe ölçümü sağlar. |

---

## 3. Arayüz ve Kullanıcı Deneyimi Kararları

1. **Uygulama Adı ve Dili:** Uygulama "LinguScribe" adını taşır ve tüm arayüz metinleri Türkçe'dir.
2. **Kamera Overlay:** Kamera önizlemesi üzerinde "Kamera Aktif" rozeti ve "CANLI" durumu gösterilerek kullanıcının sistem çalışma durumundan emin olması sağlanır.
3. **Ayarlar Ekranı / Otomatik Sesli Okuma:** Çeviri ekranından ayrı bir "Oku" butonu kaldırılmış; okuma davranışı Ayarlar ekranındaki "Otomatik Sesli Okuma" switch'ine bağlanmıştır.
4. **TDK Sözlük Kullanım Kısıtı:** TDK sözlük içerikleri telif hakları nedeniyle toplu kazınamaz. Yalnızca kelime isimleri referans kabul edilmiş, model ham eğitim verisi bağımsız lisanslı kaynaklardan toplanacaktır.
5. **Topluluk Katkı Havuzu:** Backend moderasyonu olmadan modelin bozulmasını önlemek için Ayarlar'a opt-in (açık rıza) anahtarı konulmuş; backend kısmı Faz 2 roadmap / TODO olarak belgelenmiştir.

---

## 4. Kelime Dağarcığı

MVP sürümü için tam 50 kelimelik günlük TİD dağarcığı sabitlenmiştir (`vocab_tr.json`).
Model dosyası ileride çoklu dil desteğine uyum sağlaması için `sign_model_tr.tflite` olarak adlandırılmıştır.
