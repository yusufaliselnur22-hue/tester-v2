# HT3 Client — Minecraft 1.21.1 Fabric Mod

## Özellikler

### ✦ Özel Nametag
Sadece sende görünen özel isim etiketi:
```
✦ HT3 | ismin
```
- ✦ → Mor
- HT3 → Kahverengi  
- | → Gri
- İsmin → Beyaz

### 🔍 Hile Tespiti
Yakındaki oyuncuları otomatik tarar:
- **Speed** — normalin 1.8x üstü hareket hızı
- **Fly** — uzun süre havada kalma
- **KillAura** — aynı anda çok oyuncuya vurma
- **NoClip** — duvara doğru hareket

Ekranın sol üstünde kırmızı uyarı gösterir:
```
⚠ HT3 Hile Tespiti
» Oyuncu1 - Speed
» Oyuncu2 - KillAura
```

### 🎛️ Menü
**Sağ Shift** tuşuna bas — aç/kapat paneli açılır:
- Hile Tespiti: AÇIK / KAPALI
- Özel Nametag: AÇIK / KAPALI
- Tespit Mesafesi: 10m ~ 50m (10'ar artar)
- Özel isim yazma alanı

## Kurulum

1. [Fabric Loader 1.21.1](https://fabricmc.net/use/installer/) kur
2. [Fabric API 1.21.1](https://modrinth.com/mod/fabric-api) `mods/` klasörüne koy
3. Release'ten `.zip` indir, içindeki `.jar` dosyasını `mods/` klasörüne koy
4. Minecraft'ı Fabric profiliyle başlat

## Build (Kendin Derleme)

```bash
./gradlew build
```

Çıktı: `build/libs/ht3client-*.jar`

## Gereksinimler

- Minecraft 1.21.1
- Fabric Loader ≥ 0.16.0
- Fabric API
- Java 21
