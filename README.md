# Windroid Win11 Launcher + Root System UI

Tamamen Jetpack Compose + Hilt + Room + DataStore + **topjohnwu/libsu (Magisk / KernelSU)** ile yazılmış çok modüllü Windows 11 tarzı Android sistem kabuğu.

## Modüller
- `:core-ui` — Windows 11 Light/Dark tema, Mica (`RenderEffect` API 31+), ripple'sız Fluent kontroller, scrollbar, TR/EN `strings.xml`
- `:core-data` — Room (`windroid.db`: sabitlenmişler, masaüstü ikonları, `audit_logs`, zamanlanmış SMS, favoriler) ve DataStore
- `:core-root` — `RootCommands` (whitelist + `escapeShell` + API dallanması), `RootManager`, `RootRepository`, 15 ayrı UseCase, debug-only `RootTestScreen`
- `:feature-wifi` — Wi-Fi tarama ve aç/kapa (root fallback ile)
- `:feature-hotspot` — Hotspot aç/kapa (`cmd tethering` / eski API fallback)
- `:feature-settings` — Windows 11 Settings birebir klonu (11 kategori, root durum kartı, Audit Log ekranı)
- `:feature-files` — Windows 11 Explorer klonu (hızlı erişim, grid/liste, önizleme paneli, `/system`/`/data` root modu)
- `:feature-dialer` — Tuş takımı, T9 arama, arama geçmişi, kişiler, favoriler, arama içi UI
- `:feature-messaging` — Sol sohbet listesi + sağ sohbet baloncukları, doğrudan SMS okuma/gönderme
- `:feature-launcher` — Sola hizalı Başlat Menüsü (480x640dp), Görev Çubuğu (48dp + R rozeti), Action Center (380dp), Alt+Tab overlay
- `:app` — `MainActivity`, tam izinli `AndroidManifest.xml`, `FileProvider`, `NotificationListenerService`, `AccessibilityService`

## Derleme
```bash
./gradlew assembleDebug
```
> Not: `libsu` için `settings.gradle.kts` içinde `maven("https://jitpack.io")` tanımlıdır.
