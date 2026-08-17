# 🤟 Engelsiz — Türk İşaret Dili (TİD) Gerçek Zamanlı Çeviri Sistemi

<p align="center">
  <img src="assets/screenshots/home_screen.png" alt="Engelsiz Ana Ekran" width="300"/>
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="assets/screenshots/translate_screen.png" alt="Engelsiz Çeviri Ekranı" width="300"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-Kotlin-blue?logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/AI-Google%20MediaPipe-0097A7?logo=google&logoColor=white" alt="MediaPipe"/>
  <img src="https://img.shields.io/badge/Model-LiteRT%20%2F%20TFLite-FFA800?logo=tensorflow&logoColor=white" alt="LiteRT"/>
  <img src="https://img.shields.io/badge/Training-Python%203.12-3776AB?logo=python&logoColor=white" alt="Python"/>
  <img src="https://img.shields.io/badge/License-MIT-green.svg" alt="License"/>
</p>

---

## 📖 Proje Hakkında

**Engelsiz**, işitme ve konuşma engelli bireyler ile toplum arasındaki iletişim bariyerlerini ortadan kaldırmak amacıyla geliştirilmiş, **cihaz üzerinde (On-Device)** çalışan yapay zeka destekli Türk İşaret Dili (TİD) çeviri ve iletişim platformudur.

Kamera üzerinden alınan el hareketlerini Google MediaPipe Landmarker ile anlık olarak işler, normalize eder ve derin öğrenme tabanlı zaman serisi sınıflandırma modeli (GRU / LiteRT) ile yüksek doğrulukla metne ve sese çevirir.

---

## ✨ Temel Özellikler

- 🖐 **Gerçek Zamanlı El Takibi**: Google MediaPipe Hand Landmarker (Tasks API) ile her karede 21 eklem noktası tespiti.
- 🧠 **Cihaz İçi Derin Öğrenme (LiteRT/TFLite)**: İnternet bağlantısına ihtiyaç duymadan, sıfır gecikmeyle çalışan optimize edilmiş sınıflandırma modeli.
- 📐 **Akıllı Normalizasyon**: Kamera mesafesinden ve el boyutundan bağımsızlaştıran bilek merkezli öklid normalizasyonu.
- 🗣 **İki Yönlü İletişim**:
  - **İşaret Dili ➡️ Metin & Ses**: Hareketler algılanır, metne dökülür ve Android TTS (Text-to-Speech) ile seslendirilir.
  - **Ses ➡️ Metin**: Karşı tarafın konuşması Android SpeechRecognizer ile metne çevrilerek ekranda gösterilir.
- 📱 **Modern Arayüz**: Jetpack Compose ve Material Design 3 ile geliştirilmiş yüksek erişilebilirlikli mobil UI.
- 🛠 **Uçtan Uca Eğitim Hattı**: Python tabanlı veri toplama (`data_collection.py`), veri seti ön işleme (`preprocess.py`), model eğitimi (`train_model.py`) ve LiteRT dönüştürme araçları.

---

## 🏗 Mimari ve Çalışma Prensibi

```
[ Kamera / Video Akışı ]
          │
          ▼
[ MediaPipe Hand Landmarker (21 Nokta - x, y, z) ]
          │
          ▼
[ Normalizasyon (Bilek Merkezli + Ölçekleme) ]
          │
          ▼
[ Kayan Pencere (Sliding Window - 30 Kare) ]
          │
          ▼
[ LiteRT (TFLite) GRU Sınıflandırma Modeli ]
          │
    ┌─────┴────────────────┐
    ▼                      ▼
[ Güven >= %80 ]     [ Güven < %80 ]
    │                      │
    ▼                      ▼
[ Ekrana Metin Yaz & ]   [ Filtrele / Sessiz Kal ]
[ Android TTS ile Oku ]
```

---

## 📁 Proje Yapısı

```
engelsiz/
├── android-app/             # Android Studio Kotlin / Jetpack Compose Projesi
│   ├── app/src/main/
│   │   ├── java/com/linguscribe/app/
│   │   │   ├── ml/          # LiteRT model yöneticisi & MediaPipe işleyici
│   │   │   ├── ui/          # Jetpack Compose ekranları & temaları
│   │   │   └── ...
│   │   └── assets/          # sign_model_tr.tflite ve vocab_tr.json
│   └── build.gradle.kts
├── training/                # Yapay Zeka Model Eğitim Boru Hattı (Python)
│   ├── data_collection.py   # Web kamerası ile yeni kelime verisi toplama
│   ├── preprocess.py        # Landmark normalizasyonu & veri zenginleştirme
│   ├── train_model.py       # GRU/LSTM model eğitimi (TensorFlow/Keras)
│   ├── convert_to_litert.py # Modeli mobilde çalışan .tflite formatına çevirme
│   └── dataset/             # Örnek landmark veri setleri (JSON)
├── docs/                    # Mimari kararlar ve teknik dokümanlar
├── sign_model_tr.tflite     # Üretilen güncel LiteRT modeli
├── vocab_tr.json            # Kelime dağarcığı ve etiket eşlemeleri
└── LICENSE                  # MIT Açık Kaynak Lisansı
```

---

## 🚀 Kurulum ve Başlangıç

### 1. Android Uygulamasını Çalıştırma
1. **Android Studio**'yu açın (Hedgehog veya daha yeni bir sürüm önerilir).
2. `android-app` klasörünü proje olarak içe aktarın (Open Project).
3. Gradle senkronizasyonunu tamamlayın.
4. Fiziksel bir Android cihazı (Kamera ve Mikrofon izinleri için) bağlayın veya emülatörde çalıştırın:
   ```bash
   cd android-app
   ./gradlew installDebug
   ```

### 2. Model Eğitimini Çalıştırma (Python)
Gereksinimleri yükleyin ve eğitim ortamını hazırlayın:
```bash
cd training
python3 -m venv venv
source venv/bin/activate
pip install tensorflow mediapipe opencv-python numpy scikit-learn

# 1. Yeni işaret dili verisi kaydetmek için:
python data_collection.py --label "tesekkurler" --samples 30

# 2. Modeli eğitmek için:
python train_model.py

# 3. Eğitilen modeli LiteRT (.tflite) formatına dönüştürmek için:
python convert_to_litert.py
```

---

## 🤝 Katkıda Bulunma

Açık kaynak katkılarınızı memnuniyetle kabul ediyoruz!
1. Bu depoyu Fork'layın (`Fork`).
2. Yeni bir özellik dalı oluşturun (`git checkout -b feature/yeni-ozellik`).
3. Değişikliklerinizi commit edin (`git commit -m 'feat: yeni jest algılama eklendi'`).
4. Dalınıza push yapın (`git push origin feature/yeni-ozellik`).
5. Bir **Pull Request** açın.

---

## 📄 Lisans

Bu proje **[MIT Lisansı](LICENSE)** kapsamında lisanslanmıştır.

---

<p align="center">
  Geliştirici: <b>Suat Tenbel</b>
</p>
