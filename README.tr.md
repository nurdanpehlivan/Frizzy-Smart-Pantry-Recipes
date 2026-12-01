# Frizzy — Akıllı Kiler ve Tarif

🇬🇧 [English](README.md) · 🇹🇷 Türkçe

Frizzy, aldıklarını çöpe atmak yerine yemene yardım eden bir Android uygulaması. Buzdolabının,
rafının ya da market fişinin fotoğrafını çek; ürünler son kullanma tarihleriyle eklensin.
Buzdolabı maskotumuz Frizzy, yiyecekler bozulmadan seni uyarır ve bozulmak üzere olanları hızlı,
gerçek tariflere dönüştürür.

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.nurdanpehlivan.shelfie"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/tr_badge_web_generic.png" height="80" alt="Google Play'den indirin"></a>
</p>

<p align="center">
  <img src="store-assets/tr/tanitim-grafigi-1024x500-v2.png" width="720" alt="Frizzy: kilerini takip et, israfı bitir">
</p>

<p align="center">
  <img src="store-assets/tr/ekran-1.png" width="200" alt="Kiler tek bakışta">
  <img src="store-assets/tr/ekran-2.png" width="200" alt="Fotoğrafla ekle">
  <img src="store-assets/tr/ekran-3.png" width="200" alt="Aile paylaşımı">
  <img src="store-assets/tr/ekran-4.png" width="200" alt="Kurtarma tarifleri">
</p>
<p align="center">
  <img src="store-assets/tr/ekran-5.png" width="200" alt="Alışveriş listesi">
  <img src="store-assets/tr/ekran-6.png" width="200" alt="İstatistikler ve seri">
  <img src="store-assets/tr/ekran-7.png" width="200" alt="Koyu tema">
</p>

> Depo ve koddaki paketler hâlâ uygulamanın çalışma adı olan *Shelfie* adını taşıyor. Play'deki
> paket adı `com.nurdanpehlivan.shelfie`; kullanıcılar her yerde **Frizzy** görür.

## Özellikler

- **Fotoğraf, barkod ya da elle ekleme.** Gemini; buzdolabı, raf ya da fiş fotoğrafındaki
  yiyecekleri tahmini raf ömrüyle listeler, bozulmuş ya da tarihi geçmiş görünenleri işaretler.
  Paketteki tarih telefonda (ML Kit) okunur; barkodlar Open Food Facts'te aranır.
- **Tazelik tek bakışta.** Her ürünün etrafında tazelik halkası, yeşil-sarı-kırmızı özet çubuğu;
  buzdolabı, dondurucu ve kiler filtreleri; son günü gelenler için günlük hatırlatma ve ana
  ekran widget'ı.
- **Dondur, çöz, "açtım", yarısını kullandım.** Tarihler yaptığın işe göre güncellenir; geri
  alınabilir. Satırı kaydırarak tüketildi ya da
  çöpe gitti diye işaretle.
- **Kurtarma tarifleri.** Bozulmak üzere olan ya da seçtiğin ürünlerle hızlı tarifler,
  zamanlayıcılı adım adım pişirme, video ve tarif sitelerine bağlantı, artanları kilere geri
  kaydetme, tarif geçmişi ve favoriler.
- **Haftalık plan ve reyonlara göre alışveriş listesi;** alınanlar doğrudan kilere geçer.
- **Aile paylaşımı.** Hane başına tek kiler, liste, plan ve tarif geçmişi; davet kodu, Play
  kurulumu üzerinden linkle taşınır.
- **İstatistikler.** Tüketilen ve çöpe giden, kurtarılan kilo, önlenen CO₂ ve telefonun
  bulunduğu ülkenin para biriminde tahmini tasarruf. İsrafsız gün serisi, Frizzy'nin başındaki
  filizi fidandan çiçeğe büyütür.
- **Beş dil** (TR, EN, DE, ES, FR) ve uygulama içi dil seçici; ürün adları ve kayıtlı tarifler
  seçilen dile çevrilip saklanır.
- **İsteğe bağlı hesap:** diğer telefonlarla ve web panelle senkron. Hesap yoksa veriler
  telefonda kalır.
- **Frizzy Premium** (Google Play Faturalandırma): günde 3 yerine 50 yapay zekâ taraması ve tarif,
  2 yerine 6 kişiye kadar hane; sunucuda doğrulanır.

## Tasarım

Frizzy hazır Material görünümünü kullanmaz. `core:ui` içinde kendi küçük tasarım sistemi var:
boşluk ve köşe ölçüleri, liste satırları, butonlar, sekmeler, ilk kullanımda ipucu gösteren
kaydırma eylemleri ve kontrastı ölçülmüş açık ve koyu renk paletleri. Yiyecekler 3D Fluent
Emoji (MIT) ile gösterilir, buzdolabı maskotu kodla çizilir. Her ekranın uyduğu kurallar
[DESIGN.md](DESIGN.md) dosyasında.

## Mimari

Temiz katmanlı MVVM, Gradle modüllerine bölünmüş: `core:domain` (saf Kotlin), `core:data`,
`core:ui`, her özellik için bir modül ve `app` kabuğu; ortak derleme ayarları `build-logic`'te.
Ayrıntılar: [ARCHITECTURE.md](ARCHITECTURE.md).

**Teknolojiler:** Kotlin, Jetpack Compose (Material 3 üzerinde kendi tasarım sistemi), Hilt, Room, DataStore, WorkManager,
Retrofit + kotlinx.serialization, Coil, Glance, ML Kit, Play Billing, Play Install Referrer.

**Sunucu:** [`backend/`](backend/README.md) altında D1 veritabanlı bir Cloudflare Worker. Gemini
isteklerine aracılık eder (API anahtarı uygulamaya hiç girmez); hesapları, senkronu, haneleri,
günlük yapay zekâ haklarını ve Play abonelik doğrulamasını yönetir; web panelini, gizlilik
politikasını ve davet sayfalarını sunar.

## Derleme

Gerekenler: JDK 21 ile Android Studio, Android SDK 36.

1. Proje kökünde `local.properties` oluştur (git'e girmez):

   ```properties
   sdk.dir=C\:\\Users\\sen\\AppData\\Local\\Android\\Sdk
   SHELFIE_PROXY_URL=https://senin-worker-adresin.workers.dev/
   SHELFIE_PROXY_TOKEN=Worker'ındaki APP_TOKEN gizli anahtarı
   # İsteğe bağlı: GEMINI_MODEL=..., GEMINI_FALLBACK_MODELS=...
   ```

2. Firebase ayar dosyasını `app/google-services.json` olarak koy (Firebase konsolu → Project settings →
   Your apps → Android; bu da git'e girmez). Aile bildirimleri için gerekli.

3. `app` yapılandırmasını çalıştır ya da `./gradlew :app:assembleDebug`.

Debug sürümü adb ile demo verisiyle doldurulabilir:

```sh
adb shell am broadcast -n com.nurdanpehlivan.shelfie/com.shelfie.app.debug.SeedDemoDataReceiver --es lang tr
```

### Yayın sürümü

Proje kökünde git'e girmeyen bir `keystore.properties` varsa release sürümleri otomatik
imzalanır:

```properties
storeFile=C:/yol/upload-key.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Yoksa *Build → Generate Signed App Bundle* kullan. Play'e her yüklemede
`app/build.gradle.kts` içindeki `versionCode`'u artır.

## Testler

```sh
./gradlew testDebugUnitTest :core:domain:test      # birim testleri
./gradlew :core:data:connectedDebugAndroidTest      # Room göçleri ve senkron, emülatörde
```

## Mağaza sayfası

`store-assets/` klasöründe Play Store simgesi, tanıtım grafikleri ve yedi ekran görüntüsü
(`tr/`, `en/`; `-v2` ile biten dosyalar en yeni simge ve tanıtım grafiği) ile beş dilde ad ve açıklamaların yer aldığı
[`listing-texts.md`](store-assets/listing-texts.md) bulunur.

## Gizlilik

Gizlilik politikası: <https://shelfie-gemini-proxy.shelfie-app.workers.dev/privacy>

## Lisans

Tüm hakları saklıdır; açık kaynak değildir. Ayrıntılar: [LICENSE](LICENSE).
