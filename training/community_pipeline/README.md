# LinguScribe — Topluluk Katkılı İşaret Modeli Yönetim Süreci (Community Pipeline)

> **DURUM: TODO / GELECEK İŞ (FAZ 2)**  
> Bu doküman, LinguScribe uygulamasından opt-in (açık rıza ile) toplanan kullanıcı katkılı işaret verilerinin sunucu tarafında nasıl işleneceğini, denetleneceğini ve modele nasıl dahil edileceğini tanımlar.

---

## 1. Veri Toplama Akışı (Mobil Taraf)

1. Kullanıcı Ayarlar ekranından **"Katkılarımı topluluğa gönder"** seçeneğini aktif hale getirir.
2. Kullanıcı yeni bir özel işaret (`AddCustomSignScreen`) kaydettiğinde, cihazda oluşturulan normalize edilmiş `(30, 63)` landmark koordinat dizisi JSON olarak kuyruğa alınır.
3. Arka plan servisi, cihaz çevrimiçi olduğunda bu JSON verisini güvenli HTTPS kanalıyla (`POST /api/v1/community-signs/upload`) sunucuya iletir.
4. Yüklenen veride **hiçbir kişisel veri, kamera görüntüsü veya kimlik bilgisi yer almaz**; sadece anonimleştirilmiş landmark koordinatları ve kullanıcı etiketi saklanır.

---

## 2. Moderasyon ve Güvenlik Filtresi (Backend)

Kötü niyetli kişilerin yanlış veya uygunsuz hareketler öğreterek topluluk modelini bozmasını engellemek için **Moderasyon Zorunludur**:

1. **Otomatik Anti-Spam / Outlier Tespiti:**
   - Yüklenen yeni landmark dizisi, mevcut kelime kümesindeki örneklerin ortalama vektörüne göre Öklid/DTW mesafesi analiziyle taranır.
   - Aşırı sapma gösteren veya rastgele gürültü içeren kayıtlar otomatik olarak karantinaya alınır.
2. **İşitme Engelliler Derneği / Hakem Moderasyonu:**
   - Karantinadan geçen işaretler web moderasyon panelinde (`admin.linguscribe.org`) işitme engelliler derneği yetkililerine görselleştirilmiş el animasyonu (3D landmark skeletal replay) olarak sunulur.
   - Hakemler işareti onaylar veya reddeder.

---

## 3. Yeniden Eğitim Pipeline'ı (Periodic Retraining)

1. Onaylanan yeni işaret verileri `training/dataset/` dizinine otomatik olarak senkronize edilir.
2. Ayda bir kez scheduled cron işi `training/train_model.py` scriptini çalıştırarak ana GRU modelini yeniden eğitir.
3. `convert_to_litert.py` ile INT8 kuantize `.tflite` modeli üretilir.
4. Otomatik değerlendirme (`evaluate.py`) çalıştırılır; doğruluk eşiği (%80+) sağlanırsa model sürümü artırılır.

---

## 4. Model Dağıtımı

1. İmzalı `sign_model_tr.tflite` ve `vocab_tr.json` CDN üzerine yüklenir.
2. Mobil uygulama arka planda model güncellemelerini kontrol eder (`GET /api/v1/model/latest`) ve kullanıcıyı bilgilendirerek yeni modeli indirip günceller.
