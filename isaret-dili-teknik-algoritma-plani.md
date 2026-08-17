# Türk İşaret Dili Çeviri Uygulaması — Teknik Algoritma ve Uygulama Planı
## Gemini / Codex ile Geliştirme İçin Uçtan Uca Spesifikasyon

> Bu doküman önceki "sade plan"ın üzerine inşa edilmiştir. Amaç: bir kod asistanına (Gemini, Codex vb.) verildiğinde sıfırdan başlanabilecek kadar net bir teknik talimat seti sunmak.

---

## 0. Karar Özeti (Neden Bu Seçimler)

| Karar | Seçim | Gerekçe |
|---|---|---|
| Platform | Android (native Kotlin) önce, Flutter değil | MediaPipe Tasks API'nin Android entegrasyonu resmi ve en olgun; Flutter köprüsü ekstra karmaşıklık ve gecikme katar. İlk sürümü native yaz, kanıtlandıktan sonra iOS/Flutter'a genişlet. |
| El takip motoru | Google MediaPipe **Tasks — Hand Landmarker** (eski "MediaPipe Hands" değil, güncel Tasks API) | Google'ın 2023 sonrası resmi, bakımı süren API'si. Eski "MediaPipe Hands" legacy çözümü artık önerilmiyor. |
| Mobil model çalıştırma motoru | **LiteRT** (Google, 2024'te TensorFlow Lite'ı bu isimle yeniden markaladı; .tflite dosya formatı aynı kalıyor) | Google'ın güncel resmi adlandırması bu; kod ve dosya formatı (.tflite) değişmedi, sadece kütüphane/marka adı LiteRT oldu. Codex/Gemini'a talimat verirken "TensorFlow Lite (LiteRT)" diye anmak karışıklığı önler. |
| Sınıflandırma modeli mimarisi | Küçük **GRU tabanlı zaman serisi sınıflandırıcı** (Transformer değil) | GRU, LSTM'e göre daha az parametre ister, mobilde daha hızlı; 30-50 sınıflık küçük kelime haznesi için Transformer'ın kapasitesi gereksiz ve eğitim verisi ihtiyacını artırır. |
| Model eğitim dili/çerçevesi | Python + TensorFlow/Keras (eğitim tarafı) → LiteRT dönüşümü | Endüstri standardı, dönüştürme araçları (TFLiteConverter) doğrudan destekleniyor. |
| STT/TTS | Android'in yerleşik `SpeechRecognizer` (offline dil paketiyle) ve `TextToSpeech` API'leri | Ekstra model eğitmeye gerek yok, cihazda hazır, ücretsiz, offline çalışabiliyor. |
| Veri formatı | Ham video değil, **landmark koordinat dizileri (.npy/.json)** | Depolama ve işlem yükünü ciddi azaltır, gizlilik riskini düşürür. |

---

## 1. Üst Seviye Sistem Algoritması (Pseudocode)

```
UYGULAMA_BAŞLAT():
    kamera_izni_iste()
    mikrofon_izni_iste()
    model = LiteRT_modelini_yukle("sign_model.tflite")
    hand_landmarker = MediaPipeHandLandmarker.olustur()
    metin_kutusu = bos_dizi()

ANA_DONGU (kamera_akisi_varken):
    kare = kameradan_kare_al()
    landmarks = hand_landmarker.tespit_et(kare)   # 21 nokta x,y,z veya "el yok"

    EĞER landmarks bulunamadıysa:
        bekleme_sayacini_artir()
        DEVAM

    landmark_buffer.ekle(landmarks)   # kayan pencere (sliding window)

    EĞER landmark_buffer.uzunluk >= PENCERE_BOYUTU (örn. 30 kare):
        girdi = normalize_et(landmark_buffer.son_N_kare)
        tahmin, guven = model.calistir(girdi)

        EĞER guven >= ESIK_DEGERI (örn. 0.80):
            EĞER tahmin != son_eklenen_kelime:   # tekrar tahminleri süz
                metin_kutusu.ekle(tahmin)
                ekrani_guncelle(metin_kutusu)
                titret(kisa)
        # guven düşükse: hiçbir şey yazma (sessiz kal)

        landmark_buffer.kaydir(ADIM_BOYUTU)   # örtüşmeli pencere ilerlet

    EĞER hareketsizlik_suresi >= BITIS_ESIGI (örn. 2.5 sn) VE metin_kutusu boş değil:
        cumle_tamamlandi_olayi_tetikle()

CUMLE_TAMAMLANDI_OLAYI():
    EĞER otomatik_okuma_ayari == acik:
        TextToSpeech.oku(metin_kutusu.birlestir())

MIKROFON_BUTONUNA_BASILDI():
    SpeechRecognizer.dinlemeye_basla(offline=True)
    sonuc_metni al -> metin_kutusu.ekle(sonuc_metni)
    ekrani_guncelle(metin_kutusu)

OKU_BUTONUNA_BASILDI():
    TextToSpeech.oku(metin_kutusu.birlestir())

TEMIZLE_BUTONUNA_BASILDI():
    metin_kutusu = bos_dizi()
    ekrani_guncelle(metin_kutusu)
```

Bu pseudocode, Gemini/Codex'e verilecek gerçek kodun iskeletidir. Aşağıdaki bölümler her adımı derinleştirir.

---

## 2. Veri Toplama ve Ön İşleme Algoritması

### 2.1 Landmark Çıkarımı
- MediaPipe Hand Landmarker her karede **21 nokta**, her nokta için **(x, y, z)** koordinat döndürür → tek elde **63 değerlik vektör**.
- İki el destekleniyorsa 126 değer; MVP'de **tek el yeterli** (TİD'de bazı kelimeler iki el ister, ama kapsamı MVP'de tek elle sınırlı 30-50 kelimeyle başlatıyoruz — kelime listesini seçerken buna dikkat et).

### 2.2 Normalizasyon (Kritik Adım)
Ham koordinatlar kameraya göre mutlak konumdadır (biri sol üstte el gösterse, biri sağ altta gösterse farklı sayılar çıkar). Model bunun yerine **göreli şekli** öğrenmeli:

```
normalize_et(landmarks_21_nokta):
    bilek = landmarks[0]  # 0. nokta bilek noktasıdır
    goreli = her_nokta - bilek   # bilek merkezli konuma çevir
    olcek = max(goreli üzerindeki öklid mesafesi)
    normalize_edilmis = goreli / olcek   # el büyüklüğünden bağımsız hale getir
    DÖN normalize_edilmis
```

Bu adım olmadan model, elin ekrandaki konumuna ve kameraya uzaklığına göre yanlış öğrenir.

### 2.3 Zaman Serisi Penceresi (Windowing)
- Sabit uzunlukta pencere: **30 kare** (yaklaşık 1-1.5 saniyelik hareket, 15-20 FPS varsayımıyla)
- Kelime bu pencereden kısa biterse: son karede sabit kalmış gibi doldurma (padding) yapılır
- Kelime daha uzun sürerse: kayan pencere (sliding window) örtüşmeli şekilde ilerler (örnek: her 10 karede bir yeni tahmin denenir)

### 2.4 Veri Etiketleme Formatı
```
dataset/
  merhaba/
    ornek_001.npy   # shape: (30, 63)
    ornek_002.npy
    ...
  tesekkurler/
    ornek_001.npy
    ...
  A/  (alfabe harfleri statik olabilir, tek kare de yeterli olabilir)
    ornek_001.npy
```
Her `.npy` dosyası `(30, 63)` boyutunda bir numpy dizisi (30 kare x 63 koordinat).

---

## 3. Model Mimarisi (Eğitilecek Yapay Zeka)

### 3.1 Neden Bu Mimari
- Görüntü değil, **sayısal koordinat dizisi** sınıflandırılıyor → CNN gerekmez
- Zaman serisi (hareketin sırası önemli) → RNN ailesi (LSTM/GRU) uygun
- Küçük veri seti (kelime başına ~50-200 örnek) → derin/büyük ağ overfit eder, **küçük GRU** yeterli ve mobilde hızlı

### 3.2 Model Şeması (Keras, pseudocode)
```python
model = Sequential([
    Input(shape=(30, 63)),          # 30 kare, kare başına 63 koordinat
    Masking(mask_value=0.0),        # padding karelerini yok say
    GRU(64, return_sequences=True),
    Dropout(0.3),
    GRU(32),
    Dropout(0.3),
    Dense(32, activation='relu'),
    Dense(NUM_SINIF, activation='softmax')   # NUM_SINIF = kelime + harf sayısı
])

model.compile(
    optimizer='adam',
    loss='sparse_categorical_crossentropy',
    metrics=['accuracy']
)
```

### 3.3 Eğitim Algoritması
```
1. Veri setini yükle (klasör adı = etiket)
2. Eğitim/doğrulama/test böl: %70 / %15 / %15
3. Veri çoğaltma (augmentation) uygula:
   - Küçük rastgele döndürme (±10 derece simülasyonu koordinatlar üzerinde)
   - Küçük gürültü ekleme (koordinatlara ±0.01 rastgele sapma)
   - Zaman ekseninde hafif hızlandırma/yavaşlatma (kare atlama/tekrar)
4. EarlyStopping ile eğit (val_loss izlenerek, patience=10)
5. En iyi checkpoint'i sakla
6. Test setinde doğruluk ve karışıklık matrisi (confusion matrix) çıkar
7. Confusion matrix'te en çok karıştırılan kelime çiftlerini incele
   → gerekirse o kelimeler için ekstra veri topla, 4-6 arası tekrar et
```

### 3.4 Mobil Formata Dönüştürme (LiteRT Kuantizasyon)
```python
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.optimizations = [tf.lite.Optimize.DEFAULT]
converter.representative_dataset = temsil_veri_uretici  # INT8 için gerekli
converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS_INT8]
converter.inference_input_type = tf.int8
converter.inference_output_type = tf.int8
tflite_model = converter.convert()

with open("sign_model.tflite", "wb") as f:
    f.write(tflite_model)
```
> `temsil_veri_uretici`: eğitim setinden ~100-200 örnek örnekleyip converter'a besleyen bir fonksiyon; INT8 kuantizasyon için gereken kalibrasyon adımı budur.

---

## 4. Mobil Çıkarım (Inference) Algoritması — Android Tarafı

### 4.1 Bileşenler
```
com.google.mediapipe:tasks-vision   → Hand Landmarker
org.tensorflow:tensorflow-lite      → LiteRT çalıştırıcı (interpreter)
```

### 4.2 Çalışma Zamanı Akışı
```kotlin
// Kavramsal Kotlin iskeleti — Codex bu iskelet üzerine gerçek kodu yazacak

class SignRecognizer(context: Context) {
    private val handLandmarker = HandLandmarker.createFromOptions(context, options)
    private val interpreter = Interpreter(loadModelFile(context, "sign_model.tflite"))
    private val frameBuffer = ArrayDeque<FloatArray>(maxSize = 30)

    fun onCameraFrame(bitmap: Bitmap) {
        val result = handLandmarker.detect(bitmap)
        if (result.landmarks().isEmpty()) {
            idleFrameCount++
            checkSentenceEnd()
            return
        }
        idleFrameCount = 0
        val normalized = normalizeLandmarks(result.landmarks()[0])
        frameBuffer.addLast(normalized)
        if (frameBuffer.size > 30) frameBuffer.removeFirst()

        if (frameBuffer.size == 30) {
            val (label, confidence) = runInference(frameBuffer)
            if (confidence >= CONFIDENCE_THRESHOLD && label != lastAddedWord) {
                appendToTextBox(label)
                lastAddedWord = label
                vibrate(short = true)
            }
        }
    }

    private fun checkSentenceEnd() {
        if (idleFrameCount >= IDLE_THRESHOLD_FRAMES && textBox.isNotEmpty()) {
            onSentenceComplete()
        }
    }
}
```

### 4.3 Performans Parametreleri (Başlangıç Değerleri — Test Ederek Ayarlanacak)
| Parametre | Başlangıç Değeri | Not |
|---|---|---|
| FPS | 15 | 12-20 arası test edilip cihaza göre ayarlanabilir |
| Pencere boyutu | 30 kare | ~1.5-2 sn hareket |
| Confidence threshold | 0.80 | Çok düşükse yanlış kelime yazar, çok yüksekse hiç yazmaz — test ile ayarlanmalı |
| Idle threshold (cümle bitişi) | 2.5 sn | Kullanıcı testinde ayarlanacak |
| Model boyutu hedefi | < 15 MB (INT8 sonrası) | Uygulama toplam boyutunu 50-60 MB altında tutmak için |

---

## 5. Karşı Yön: Mikrofon → Metin (Basit, YZ Eğitimi Gerektirmez)

```kotlin
val speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)   // cihazda dil paketi indirilmişse offline çalışır
}
speechRecognizer.startListening(intent)
// onResults callback'inde metni al, textBox'a ekle
```

> Not: Tam offline çalışması için kullanıcının Android ayarlarından Türkçe offline dil paketini önceden indirmiş olması gerekir. Uygulama ilk açılışta bunu kontrol edip kullanıcıyı yönlendirebilir (basit bir uyarı: "Offline ses tanıma için Türkçe dil paketini indirin").

---

## 6. Veri Seti Toplama Planı (Adım Adım)

1. **Kelime listesini kesinleştir** (30-50 kelime + 29 harf) — önceliği günlük hayatta en çok geçen kelimeler (yardım, su, acil, teşekkürler, evet, hayır, hasta, tuvalet, para, nerede vb.)
2. **BosphorusSign22k / TurkSign446** gibi hazır veri setlerini indir, lisans şartlarını oku, kullanılabilir kelimeleri işaretle
3. Hazır veri setinde eksik kalan kelimeler için **kendi kayıt aracını yaz**: basit bir Python scripti, webcam açar, kullanıcı bir tuşa basılı tuttuğu sürece kareleri MediaPipe ile işleyip `.npy` olarak kaydeder
4. Her kelime için en az **50-100 örnek**, farklı kişi/açı/ışıkta (mümkünse en az 3-5 farklı kişiden kayıt — model genelleme yapabilsin diye)
5. Kayıtları %70/15/15 eğitim/doğrulama/test olarak böl
6. Bir işitme engelliler derneğiyle iletişime geçip **doğruluk kontrolü** yaptır (hareketlerin gerçekten doğru TİD hareketi olduğunu teyit ettir)

---

## 7. Proje Klasör Yapısı (Codex/Gemini'a Verilecek İskelet)

```
isaret-dili-app/
├── training/                      # Python — model eğitimi
│   ├── data_collection.py         # Webcam'den landmark toplama scripti
│   ├── preprocess.py              # Normalizasyon, windowing
│   ├── train_model.py             # Keras model tanımı ve eğitim döngüsü
│   ├── convert_to_litert.py       # .h5 → .tflite (INT8) dönüştürücü
│   ├── evaluate.py                # Confusion matrix, doğruluk raporu
│   └── dataset/                   # Kelime klasörleri (.npy dosyaları)
│
├── android-app/                   # Kotlin — mobil uygulama
│   ├── app/src/main/java/.../
│   │   ├── camera/CameraController.kt
│   │   ├── ml/SignRecognizer.kt
│   │   ├── ml/LandmarkNormalizer.kt
│   │   ├── speech/SpeechToTextManager.kt
│   │   ├── speech/TextToSpeechManager.kt
│   │   ├── ui/MainActivity.kt
│   │   └── ui/TextBoxView.kt
│   └── app/src/main/assets/
│       └── sign_model.tflite      # Eğitilmiş model buraya kopyalanır
│
└── docs/
    ├── proje-plani.md             # (önceki sohbette oluşturduğumuz sade plan)
    └── teknik-algoritma-plani.md  # (bu doküman)
```

---

## 8. Codex/Gemini'a Verilecek Görev Sırası (Prompt Sırası Önerisi)

Kod asistanına tek seferde her şeyi yazdırmak yerine, sırayla küçük görevler vermen hem daha kararlı sonuç verir hem hataları erken yakalarsın:

1. `training/data_collection.py` — webcam'den MediaPipe landmark toplayıp `.npy` kaydeden script
2. `training/preprocess.py` — normalizasyon ve windowing fonksiyonları + birim testleri
3. `training/train_model.py` — Bölüm 3.2-3.3'teki model ve eğitim döngüsü
4. `training/convert_to_litert.py` — Bölüm 3.4'teki dönüştürücü
5. `training/evaluate.py` — confusion matrix ve doğruluk raporu
6. Android projesi iskeleti (boş Activity + kamera izni + CameraX entegrasyonu)
7. `ml/LandmarkNormalizer.kt` — Bölüm 2.2'nin Kotlin karşılığı
8. `ml/SignRecognizer.kt` — Bölüm 4.2'deki akışın gerçek kodu
9. `speech/TextToSpeechManager.kt` ve `speech/SpeechToTextManager.kt` — Bölüm 5
10. `ui/MainActivity.kt` — kamera görüntüsü + metin kutusu + 2 buton (🔊 Oku, 🎤 Konuş) arayüzü, önceki planın Bölüm 3'ündeki ekran tasarımı

Her adımda kod asistanına şunu ekle: *"Sadece bu dosyayı yaz, önceki adımlardaki fonksiyon imzalarını değiştirme."* — bu, parça parça inşa ederken tutarlılığı korur.

---

## 9. Test ve Doğrulama Kontrol Listesi

- [ ] Model, eğitim setinde olmayan bir kişinin elinde en az %75 doğruluk veriyor mu?
- [ ] Farklı ışık koşullarında (karanlık oda, güneş ışığı) test edildi mi?
- [ ] Confidence threshold altında hiçbir yanlış kelime ekrana yazılmıyor mu?
- [ ] Aynı kelime art arda tekrar tahmin edildiğinde metin kutusuna sadece bir kez ekleniyor mu?
- [ ] Cümle bitişi (idle threshold) çok erken veya çok geç tetiklenmiyor mu?
- [ ] Uygulama arka plana alındığında kamera gerçekten kapanıyor mu (pil/gizlilik testi)?
- [ ] Mikrofon offline modda çalışıyor mu (uçak modunda test et)?
- [ ] APK/model toplam boyutu hedef sınırın (50-60 MB) altında mı?
- [ ] Orta seviye bir cihazda (bütçe telefon) FPS ve gecikme kabul edilebilir mi?

---

## 10. Sonraki Adım

Bu dokümanı ve önceki "sade plan"ı birlikte Gemini/Codex'e vererek Bölüm 8'deki sırayla ilerlemeni öneririm. İlk kod çıktısı `training/data_collection.py` olmalı — çünkü her şey veri toplamadan başlıyor; model olmadan hiçbir mobil kod test edilemez.
