# LinguScribe — Türk İşaret Dili Çeviri Uygulaması

**LinguScribe**, işitme ve konuşma engelli bireyler ile toplum arasındaki iletişimi kolaylaştırmak için geliştirilmiş, **Türk İşaret Dili (TİD)** hareketlerini yapay zeka ile anında metne ve sese çeviren, aynı zamanda sesli konuşmaları Türkçe metne dönüştüren mobil uygulamadır.

---

## 🚀 Proje Yapısı

```
engelsiz/
├── training/                       # Python — Model Eğitimi & Veri Hattı
│   ├── dataset/                    # Kelime klasörleri (.json landmark örnekleri)
│   ├── community_pipeline/         # Topluluk katkı backend süreç dokümanı (TODO)
│   ├── tests/                      # Pytest / Unittest test paketi
│   │   └── fixtures/               # Sentetik veri seti üreteci
│   ├── preprocess.py               # Bilek merkezli (0,0,0) normalizasyon ve windowing
│   ├── train_model.py              # Keras GRU Sequential model eğitimi (50 kelime)
│   ├── convert_to_litert.py        # INT8 kuantizasyonlu LiteRT (.tflite) dönüştürücü
│   └── evaluate.py                 # Karmaşıklık matrisi (Confusion Matrix) ve doğruluk analizi
│
├── android-app/                    # Kotlin — Android Uygulaması (Jetpack Compose)
│   ├── design/                     # Stitch arayüz tasarım kaynakları ve DESIGN.md
│   ├── app/src/main/
│   │   ├── java/com/linguscribe/app/
│   │   │   ├── camera/             # CameraX lifecycle entegrasyonu
│   │   │   ├── ml/                 # LandmarkNormalizer, SignRecognizer, CustomSignMatcher (DTW)
│   │   │   ├── speech/             # SpeechToTextManager (tr-TR), TextToSpeechManager
│   │   │   └── ui/                 # HomeScreen, TranslateScreen, SettingsScreen, AddCustomSignScreen, MainActivity
│   │   └── assets/                 # sign_model_tr.tflite, vocab_tr.json
│   └── app/src/test/               # Kotlin JUnit testleri
│
└── docs/                           # Proje Dokümantasyonu
    ├── README.md                   # Genel proje dokümanı (bu dosya)
    ├── DECISIONS.md                # Mimari karar defteri
    ├── proje-plani.md              # İletişim sistemi ön planı
    └── teknik-algoritma-plani.md   # Algoritma teknik spesifikasyonu
```

---

## 🛠️ Kurulum ve Çalıştırma

### 1. Python Eğitim Hattı & Testler

Eğitim hattını ve birim testlerini çalıştırmak için:

```bash
# Testleri çalıştır
python3 -m unittest discover -s training/tests

# Sentetik veri üret ve eğitim hattını çalıştır
python3 training/tests/fixtures/generate_synthetic_data.py
python3 training/train_model.py
python3 training/convert_to_litert.py
```

### 2. Android Uygulaması

Proje **Android Studio (Jellyfish+)** veya Gradle CLI ile derlenebilir:

```bash
cd android-app
./gradlew build
```

---

## 🧪 Otomatik Testler vs. Manuel Doğrulama Kontrol Listesi

### ✅ Otomatik Test Edilen Kod Bileşenleri:
- **Normalizasyon Formülü:** Bilek noktasının (0,0,0) noktasına kaydırılması ve maksimum Öklid mesafesiyle ölçeklenmesi (`test_pipeline.py`, `LandmarkNormalizerTest.kt`).
- **Kayan Pencere (Sliding Window):** 30 karelik dizilerin doğru bölünmesi ve padding yapılması.
- **50 Kelimelik Sözlük Senkronizasyonu:** Python tarafındaki `NUM_SINIF` ile Android tarafındaki `vocab_tr.json` uyumu.
- **DTW Eşleştirici (CustomSignMatcher):** Birebir aynı dizide mesafenin 0 çıkması, eşik değer üstünün reddedilmesi ve paket dışa/içe aktarımı (`CustomSignMatcherTest.kt`).
- **Otomatik Sesli Okuma Mantığı:** Cümle tamamlandığında switch durumuna göre TTS tetiklenme kontrolü (`SettingsFlowTest.kt`).

### ⚠️ MANUEL DOĞRULAMA GEREKTİREN MADDELER (Fiziksel / Donanım Bağımlı):
> *Bu maddeler ortam donanımı veya gerçek TİD veri seti gerektirdiği için kod seviyesinde simüle edilemez; fiziksel cihaz testinde doğrulanmalıdır:*
- [ ] **Gerçek TİD Veri Toplama:** BosphorusSign22k / TurkSign446 veya 3-5 farklı kişiden webcam ile 50-100 canlı işaret kaydı toplanması.
- [ ] **Model Doğruluğu (%75+):** Gerçek veri seti üzerinde eğitilmiş modelin görmediği bir kişide başarı oranı.
- [ ] **Farklı Işık Koşulları:** Düşük ışık / güneş ışığı altında MediaPipe el takip kararlılığı.
- [ ] **Cihaz FPS ve Gecikme:** Orta seviye bir Android cihazda 15 FPS kamera işleme akıcılığı.

---

## ⚠️ Telif ve Yasal Sorumluluk Reddi (TDK)
TDK (Türk Dil Kurumu) Türk İşaret Dili Sözlüğü yayınları telif hakları nedeniyle koruma altındadır. TDK web sitesi üzerinden scraping yapılması veya görsellerin modele ham eğitim verisi olarak beslenmesi yasaktır. TDK sözlüğü **sadece kelime listesi seçimi ve işaret doğruluğu teyidi için MANUEL REFERANS** olarak kullanılmıştır.

---

## 🗺️ Yol Haritası (Roadmap)

- **Faz 1 (Mevcut Sürüm):** Türkçe TİD, 50 kelime dağarcığı, cihaz üstü DTW özel işaret ekleme ve çevrimdışı çalışma.
- **Faz 2 (Gelecek Aşama):** Topluluk katkı backend platformu (moderasyon paneli + sunucu), model güncelleme CDN altyapısı ve çoklu işaret dili desteği (ASL, BSL vb.).
