# 🧮 MatematikAsistan — Görselden Matematik İfadesi Okuyan ve Adım Adım Çözen Mobil Uygulama

> **Kotlin • Jetpack Compose • TensorFlow Lite • JUnit**

`MatematikAsistan`, Android Studio üzerinde Kotlin ve Jetpack Compose ile geliştirilen; kullanıcıdan alınan matematiksel ifadeleri okuyup doğrulama ve düzenleme imkânı sunan, ardından sonucu adım adım açıklayarak hesaplayan ve geçmiş kayıtlarını tutan modüler bir mobil uygulamadır.

---

## ✨ Temel Özellikler

* **🔍 İfade Doğrulama ve Düzenleme:** Okunan veya girilen ifadeyi kullanıcı onayından önce düzenlenebilir alanda gösterir; sembol çipleriyle tek dokunuşla hızlı düzeltme imkânı sunar.
* **🪜 Adım Adım Çözüm Motoru:** Parantez sadeleştirme ve işlem önceliğine (`*`, `/` > `+`, `-`) göre her ara adımı ve ifade durumunu adım adım listeler.
* **🛡️ Uç Durum ve Hata Yönetimi:** Sıfıra bölme, dengesiz parantez, boş ifade ve geçersiz karakter gibi durumlarda uygulamanın çökmeden anlaşılır uyarı üretmesini sağlar.
* **🕘 Geçmiş Ekranı:** Çözülen ifadeleri ve adım sayılarını geçmişte listeler; tek dokunuşla yeniden yükleyip düzenlemeye olanak tanır.

---

## 🏛️ Mimari Yapı (`com.example.matematik`)

| Katman | Paket / Dosyalar | Sorumluluk |
| :--- | :--- | :--- |
| **Arayüz (`ui/`)** | `MathUiState.kt`, `SolverScreens.kt`, `MainActivity.kt` | Doğrulama/çözüm ekranı, sembol çipleri, adım kartları, geçmiş sekmesi ve uygulama giriş noktası. |
| **İş Mantığı (`domain/`)** | `ExpressionParser.kt`, `SolutionModels.kt`, `ExampleUnitTest.kt` | İfade normalizasyonu, parantez/öncelik çözümleme, adım üretimi, uç durum denetimi ve JUnit testleri. |
| **Veri & Model (`data/`)** | `MathClassifierRepository.kt`, `ClassificationResult.kt`, `HistoryRecord.kt` | Colab'de açık veri setiyle (MNIST) eğitilip `.tflite` olarak dışa aktarılan modelin varlık/durum kontrolü ve geçmiş kayıt modelleri. |

---

## 📥 İndirme ve Kurulum Adımları

### 1. Depoyu Bilgisayara İndirin (`Clone`)
Terminal veya Git Bash üzerinden projeyi indirin:

```bash
git clone [https://github.com/resul-uyanik/MatematikAsistan.git](https://github.com/resul-uyanik/MatematikAsistan.git)
cd MatematikAsistan
app/src/main/assets/math_symbol_classifier.tflite