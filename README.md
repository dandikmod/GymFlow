# GymFlow - Çevrimdışı Android Fitness Uygulaması

GymFlow, tamamen **çevrimdışı** çalışan bir Android fitness uygulamasıdır. Hesap
oluşturmanız gerekmez, hiçbir veri cihazdan dışarı çıkmaz. Antrenman programı
oluşturma, canlı set takibi, dinlenme sayacı, 153 egzersizlik fotoğraflı kütüphane
ve günlük beslenme/makro takibi tek uygulamada toplanmıştır.

## ✨ Özellikler

### 🎯 Akıllı Program Oluşturma
- Yaş, hedef, deneyim, ekipman ve gün sayısına göre yerel algoritma ile program üretimi
- Full Body, Upper/Lower, Push/Pull/Legs ve ev antrenmanı şablonları
- Aynı kas grubunu üst üste yüklemeyen, dinlenmeyi gözeten yerleşim
- 18 yaş altı için güvenli program: ağırlık artırma hedefi ve agresif kalori açığı yok

### 🏋️ Egzersiz Kütüphanesi
- **153 egzersiz**, **306 yerel WebP görsel** (başlangıç + bitiş pozisyonu)
- Kas grubu, ekipman, zorluk, ev/spor salonu ve favorilere göre arama/filtreleme
- Her egzersizde: açıklama, adım adım uygulama, nefes tekniği, sık hatalar,
  güvenlik uyarıları ve alternatif hareketler
- Görseller uygulamanın içinde paketlidir; internet izni yoktur

### ⏱️ Canlı Antrenman
- Set bazlı takip (tekrar, kilo, RPE, tamamlandı işareti)
- Önceki antrenmandan son kilo/tekrar bilgisini gösterme
- Set ekleme/silme, hareket değiştirme
- Otomatik dinlenme sayacı: bildirim + titreşim + ses, kilit ekranında görünür
- Uygulama kapansa bile devam eden dinlenme süresi

### 🥗 Beslenme Takibi
- 113 besinlik yerel veritabanı (Türkçe + İngilizce adlar), 100 g başına
  kalori/protein/karbonhidrat/yağ/lif değerleri
- Kahvaltı, öğle, akşam ve ara öğün bazında kayıt; porsiyon gramı seçimi
- Günlük kalori ve makro hedefleri (hazır şablonlar veya elle giriş)
- Su takibi, geçmiş güne gidip kayıtları görme/düzeltme
- Özel besin ekleme (markası bilinmeyen yemekler için)

### 📊 İstatistikler
- Haftalık/aylık antrenman sayısı, süre ve toplam hacim
- Kas grubu dağılımı, en çok çalışılan hareketler
- Hareket bazlı ağırlık ilerlemesi ve kişisel rekorlar
- Tüm hesaplar gerçek kayıtlardan üretilir; örnek/uydurma veri yoktur

### 📅 Takvim
- Tamamlanan ve planlanan antrenman günleri
- Güne dokunarak o günün antrenman detayını görme

### ⚙️ Profil ve Ayarlar
- Tema (Açık/Koyu/Sistem), dil (Türkçe/İngilizce), birim (kg/lb)
- Dinlenme süresi, otomatik başlatma, titreşim/ses/haptik tercihleri
- Hatırlatma bildirimi saati
- Tüm verileri sıfırlama ve onboarding'i yeniden başlatma

## 🏗️ Teknik Altyapı

| Teknoloji | Kullanım Alanı |
|-----------|----------------|
| **Kotlin 2.0.0** | Ana programlama dili |
| **Jetpack Compose + Material 3** | Arayüz |
| **MVVM + StateFlow** | Durum yönetimi |
| **Room 2.6.1** | Yerel veritabanı (egzersizler, antrenmanlar, besinler) |
| **DataStore Preferences** | Kullanıcı ayarları |
| **Coroutines + Flow** | Asenkron işler |
| **AndroidX SplashScreen** | Açılış ekranı |
| **AGP 8.5.0 / Gradle 8.7** | Derleme |

Bilinçli olarak kullanılmayanlar: Hilt (manuel `AppContainer`), Coil (özel bitmap
yükleyici), WorkManager (AlarmManager + bildirim), MPAndroidChart (Compose Canvas).
Bu sayede APK küçük kalır ve internet izni gerekmez.

## 📋 Gereksinimler

- JDK 17
- Android SDK 34 (compileSdk/targetSdk)
- Minimum Android 7.0 (API 24)
- Gradle 8.7 (wrapper dahil)

## 🚀 Derleme

```bash
# Debug APK
./gradlew :app:assembleDebug

# Release APK (imzasız, imzalama anahtarı verilmezse)
./gradlew :app:assembleRelease

# Birim testleri
./gradlew :app:testDebugUnitTest

# Lint
./gradlew :app:lintDebug
```

Windows'ta `./gradlew` yerine `.\gradlew.bat` kullanın.

### Debug ve release paket adları

| Tür | Paket adı | Sürüm adı |
|-----|-----------|-----------|
| Debug | `com.gymflow.app.debug` | `1.2.0-debug` |
| Release | `com.gymflow.app` | `1.2.0` |

Debug derlemesi ayrı bir paket olduğu için telefonda **ikinci bir GymFlow simgesi**
oluşturur ve release sürümünün üzerine kurulmaz. Yeni özellikleri görmek için doğru
simgeyi açtığınızdan emin olun veya eski sürümü kaldırıp tek paket kullanın:

```bash
adb uninstall com.gymflow.app
adb uninstall com.gymflow.app.debug
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Release imzalama

`app/build.gradle.kts` imzalama bilgilerini ortam değişkenlerinden okur. Vermezseniz
release APK imzasız üretilir ve cihaza kurulamaz.

```bash
export GYMFLOW_RELEASE_STORE_FILE=/yol/gymflow.jks
export GYMFLOW_RELEASE_STORE_PASSWORD=...
export GYMFLOW_RELEASE_KEY_ALIAS=...
export GYMFLOW_RELEASE_KEY_PASSWORD=...
./gradlew :app:assembleRelease
```

Aynı değişkenler GitHub Actions'ta secret olarak tanımlanabilir.

### GitHub Actions

`.github/workflows/android-build.yml` her push ve pull request'te JDK 17 + SDK 34
kurulumu yapar, birim testlerini çalıştırır ve debug/release APK'larını artifact
olarak yükler.

## 📁 Proje Yapısı

```
app/src/main/java/com/gymflow/app/
├── MainActivity.kt            # Tek activity, Compose girişi
├── GymFlowApplication.kt      # AppContainer + veri tohumlama
├── data/
│   ├── Models.kt              # Entity'ler, enum'lar, birim dönüşümleri
│   ├── Daos.kt                # Antrenman/program DAO'ları
│   ├── GymFlowDatabase.kt     # Room veritabanı + egzersiz tohumlama
│   ├── NutritionModels.kt     # Besin, öğün, hedef modelleri
│   ├── NutritionDaos.kt       # Besin/günlük DAO'ları
│   ├── NutritionRepository.kt # Beslenme veri erişimi
│   ├── NutritionSeeder.kt     # assets/nutrition/foods.json yükleme
│   ├── SettingsStore.kt       # DataStore ayarları
│   ├── GymRepository.kt       # Antrenman/istatistik sorguları
│   └── ProgramGenerator.kt    # Yerel program algoritması
├── notifications/             # Dinlenme sayacı bildirimleri
└── ui/
    ├── GymFlowApp.kt          # Navigasyon + alt sekmeler
    ├── Labels.kt              # TR/EN metin ve biçimlendirme
    ├── components/            # Ortak Compose bileşenleri
    ├── screens/               # Home, Program, Exercises, Nutrition, Stats, ...
    ├── viewmodel/             # Ekran ViewModel'leri
    └── theme/                 # Renkler, tipografi, tema
```

## 🎨 Tasarım

- Pastel yeşil (#4E9F7A), krem (#FAF7F1), adaçayı ve şeftali tonları
- Yumuşak köşeler, düşük gölgeli kartlar, sakin boşluklar
- Inter font ailesi (SIL Open Font License)
- Açık/koyu tema ve sistem teması desteği

## 🔒 Gizlilik

- Tüm veriler cihazda: Room + DataStore
- `INTERNET` izni **yok**, hiçbir ağ isteği yapılmaz
- Hesap, reklam, analytics, crash reporting yok
- İzinler yalnızca bildirim ve yeniden başlatma sonrası alarm için

## 📦 Çıktılar

| Tür | Dosya |
|-----|-------|
| Debug | `app/build/outputs/apk/debug/app-debug.apk` |
| Release | `app/build/outputs/apk/release/app-release-unsigned.apk` (imza yoksa) |

## 🧪 Test

`app/src/test` altında program üretimi ve etiket/biçimlendirme birim testleri vardır:

```bash
./gradlew :app:testDebugUnitTest
```

## 📄 Lisans ve Kaynaklar

- Uygulama kodu: MIT
- Egzersiz verisi ve görselleri: [yuhonas/free-exercise-db](https://github.com/yuhonas/free-exercise-db) — **Unlicense** (kamu malı)
- Inter fontu: SIL Open Font License 1.1
- Besin değerleri: USDA FoodData Central ve yaygın referans değerlerden derlenmiş
  yaklaşık 100 g değerleri; markaya ve pişirme yöntemine göre değişebilir

Ayrıntılı lisans metinleri `app/src/main/assets/licenses/` altındadır.

---

**GymFlow** - Kendi temporda, kendi kurallarınla güçlen. 💪
