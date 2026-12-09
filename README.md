# GymFlow - Akıllı Android Fitness Uygulaması

Modern, profesyonel ve akıllı bir Android fitness uygulaması. GymWork'ten ilham alarak geliştirilmiş, kendine özgü tasarımı ve özellikleri bulunan tam çevrimdışı çalışabilen bir fitness takip uygulaması.

## ✨ Özellikler

### 🎯 Kişiselleştirilmiş Antrenman Programı
- 13 adımlık detaylı onboarding süreci
- Yaş, hedef, deneyim seviyesi, ekipmanlar ve tercihlere göre akıllı program oluşturma
- Full Body, Upper/Lower, Push/Pull/Legs, Ev antrenmanları gibi çoklu program sistemleri
- Aşırı antrenmanı önleyen, dinlenme odaklı algoritma

### 🏋️ Kapsamlı Egzersiz Kütüphanesi
- 150+ egzersiz (kas grubu, ekipman, zorluk seviyesine göre kategorize)
- Her egzersiz için: başlangıç/bitiş pozisyonu, animasyon/GIF, anatomik çizim
- Çalışan kas grupları (birincil/ikincil), nefes teknikleri, sık hatalar, güvenlik uyarıları
- Arama, filtreleme (kas grubu, ekipman, zorluk, ev/spor salonu, favoriler)

### ⏱️ Canlı Antrenman Takibi
- Set bazlı takip (tekrar, kilo, RPE, dinlenme süresi)
- Önceki antrenman verilerini gösterme (son kilo, tekrar)
- Set ekleme/silme, hareket değiştirme, sıralama değiştirme
- Otomatik dinlenme sayacı (bildirim + titreşim, kilit ekranında görünür)
- Antrenman yarıda kalırsa kaldığı yerden devam etme

### 📊 İstatistikler ve Gelişim Takibi
- Haftalık/aylık/yıllık antrenman sayısı ve süreleri
- Hareket bazlı ağırlık/tekrar/set grafikleri
- Kas grubu dağılımı, en çok yapılan egzersizler
- Kişisel rekorlar (PR), antrenman devamlılığı (streak)
- Kendi geçmişinizle karşılaştırma (başka kullanıcılarla değil)

### 📅 Takvim Sistemi
- Tamamlanan antrenmanlar (yeşil), planlanan (mavi), dinlenme günleri (gri)
- Herhangi bir güne tıklayarak detay görme
- Antrenman günlerini sonradan değiştirme

### 🛠️ Özel Program Oluşturucu
- Sıfırdan program oluşturma (günler, hareketler, set/tekrar, dinlenme)
- Sürükle-bırak ile hareket sıralama
- Program şablonları, kopyalama, silme, çoklu program kaydetme

### ⚙️ Profil ve Ayarlar
- Tema (Açık/Koyu/Sistem), dil (TR/EN), birim (kg/lb)
- Bildirim ayarları, veri yedekleme/geri yükleme (JSON/CSV)
- Antrenman geçmişi dışa aktarma, hesap silme

## 🏗️ Teknik Altyapı

| Teknoloji | Kullanım Alanı |
|-----------|----------------|
| **Kotlin** | Ana programlama dili |
| **Jetpack Compose** | Modern deklaratif UI |
| **Material 3** | Tasarım sistemi |
| **MVVM + Hilt** | Mimarisi ve dependency injection |
| **Room Database** | Yerel veri saklama (SQLite) |
| **DataStore** | Kullanıcı tercihleri |
| **WorkManager** | Arka plan görevleri (bildirimler, yedekleme) |
| **Coroutines + Flow** | Asenkron programlama |
| **Coil** | Görsel yükleme (WebP destekli) |
| **MPAndroidChart** | Grafikler ve istatistikler |

## 📋 Gereksinimler

- Android Studio Koala (2024.1.1) veya üzeri
- JDK 17
- Android SDK 34 (compileSdk)
- Minimum SDK 24 (Android 7.0)
- Gradle 8.7+

## 🚀 Kurulum ve Derleme

### Android Studio ile

1. Projeyi klonlayın:
```bash
git clone https://github.com/username/gymflow.git
cd gymflow
```

2. Android Studio'da `File > Open` ile projeyi açın

3. Gradle sync tamamlanana kadar bekleyin

4. `Build > Build Bundle(s) / APK(s) > Build APK(s)` seçeneğiyle APK oluşturun

### Komut Satırı ile

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (imzalanmamış)
./gradlew assembleRelease

# Testleri çalıştır
./gradlew testDebugUnitTest

# Lint kontrolü
./gradlew lintDebug
```

### GitHub Actions ile Otomatik Build

Proje `.github/workflows/android-build.yml` dosyasını içerir. Her push/pull request'te:
- Debug ve Release APK otomatik derlenir
- APK'lar artifact olarak yüklenir (30 gün saklanır)
- Gradle cache ile build süreleri optimize edilir
- Lint ve unit testler çalıştırılır

## 📱 Uygulama Mimarisi

```
app/
├── data/
│   ├── database/          # Room entities, DAOs, AppDatabase
│   ├── preferences/       # DataStore preferences
│   └── repository/        # Repository implementations
├── di/                    # Hilt modules
├── domain/
│   ├── model/             # Domain models
│   └── usecase/           # Business logic (use cases)
├── presentation/
│   ├── navigation/        # Navigation graph
│   └── ui/
│       ├── common/        # Shared components, theme
│       ├── home/          # Home screen
│       ├── onboarding/    # 13-step onboarding
│       ├── workout/       # Live workout tracking
│       ├── exercises/     # Exercise library
│       ├── statistics/    # Charts & progress
│       ├── program/       # Program management
│       ├── calendar/      # Workout calendar
│       └── profile/       # Settings & profile
└── util/                  # Extensions, helpers
```

## 🎨 Tasarım Sistemi

- **Renkler**: Pastel yeşil (#4CAF7A), krem, beyaz, koyu gri
- **Köşeler**: 4dp (küçük), 12dp (orta), 16dp (büyük), 24dp (ekstra büyük)
- **Gölgeler**: Yumuşak, katmanlı (elevation 2-8dp)
- **Animasyonlar**: Spring-based (dampingRatio: MediumBouncy)
- **Mikro etkileşimler**: Buton basışında scale (0.98x), kart seçiminde border animasyonu
- **Tipografi**: Inter font ailesi (Regular, Medium, SemiBold, Bold)

## 🔒 Gizlilik ve Güvenlik

- ✅ Tüm veriler cihazda saklanır (Room + DataStore)
- ✅ Hiçbir dış sunucuya veri gönderilmez
- ✅ Hesap oluşturma zorunlu değil
- ✅ Reklam, takip yazılımı, analytics yok
- ✅ API anahtarı kaynak kodunda yok
- ✅ Minimum izinler (bildirim, tam ekran alarm, wake lock)
- ✅ Yaşa uygun egzersiz önerileri (18 altı için kilo verme programı yok)

## 📦 APK Çıktıları

| Tür | Dosya | Boyut (Tahmini) |
|-----|-------|-----------------|
| Debug | `app/build/outputs/apk/debug/app-debug.apk` | ~15-20 MB |
| Release | `app/build/outputs/apk/release/app-release-unsigned.apk` | ~12-18 MB |

**Not**: Release APK'imzalanmamıştır. Play Store'a yüklemek için imzalama anahtarı gerekir.

### Release APK'yi imzalamak

1. **Keystore oluştur** (yerelde, bir kez):
   ```bash
   keytool -genkeypair -v -keystore gymflow-upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias gymflow -storepass SIFRENIZ -keypass SIFRENIZ -dname "CN=GymFlow, O=GymFlow, C=TR"
   ```

2. **Keystore'u `.gitignore`'a ekleyin** (asla repoya commit etme).

3. **GitHub Secrets ekle** (Repo > Settings > Secrets and variables > Actions):
   - `GYMFLOW_RELEASE_STORE_FILE` — keystore dosyasının **base64** hali
   - `GYMFLOW_RELEASE_STORE_PASSWORD` — keystore şifreniz
   - `GYMFLOW_RELEASE_KEY_ALIAS` — `gymflow`
   - `GYMFLOW_RELEASE_KEY_PASSWORD` — anahtar şifreniz

   Keystore'u base64'e çevirmek için:
   ```bash
   base64 gymflow-upload-keystore.jks
   ```

Her push'ta GitHub Actions otomatik olarak imzalı `app-release.apk` artifact olarak yükler.

## 🧪 Test

```bash
# Unit testler
./gradlew testDebugUnitTest

# Enstrümantasyon testleri (cihaz/emülatör gerektirir)
./gradlew connectedAndroidTest
```

## 📄 Lisans

Bu proje MIT lisansı altında lisanslanmıştır. Detaylar için `LICENSE` dosyasına bakın.

## 🤝 Katkıda Bulunma

1. Fork yapın
2. Feature branch oluşturun (`git checkout -b feature/amazing-feature`)
3. Değişikliklerinizi commit edin (`git commit -m 'Add amazing feature'`)
4. Branch'inizi push edin (`git push origin feature/amazing-feature`)
5. Pull Request açın

## 📞 İletişim

Proje ile ilgili sorularınız için: [GitHub Issues](https://github.com/username/gymflow/issues)

---

**GymFlow** - Kendi temporda, kendi kurallarıyla güçlenin. 💪