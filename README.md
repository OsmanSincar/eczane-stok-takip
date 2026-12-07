# Eczane Stok Takip Sistemi

[![Java CI](https://github.com/OsmanSincar/eczane-stok-takip/actions/workflows/ci.yml/badge.svg)](https://github.com/OsmanSincar/eczane-stok-takip/actions/workflows/ci.yml)

JavaFX ve SQLite ile geliştirilen Türkçe masaüstü uygulaması. İlaç envanterini, kritik stok seviyelerini, son kullanma tarihlerini (SKT), satışları ve tedarikçi alımlarını izler.

**Java 17+ · JavaFX 21 · SQLite / JDBC · Maven · JUnit 5**

![Eczane Stok Takip Sistemi kontrol paneli](docs/screenshots/kontrol-paneli.png)

## Uygulamayı çalıştırma

JDK 17 veya 21 ve Maven 3.8+ kurulu bir bilgisayarda aşağıdaki komutları çalıştırın.

```bash
git clone https://github.com/OsmanSincar/eczane-stok-takip.git
cd eczane-stok-takip
mvn javafx:run
```

İlk açılışta uygulama `data/eczane.db` dosyasını oluşturup örnek ilaç, tedarikçi ve satış kayıtlarını yükler.

## Kısa demo

1. **Kontrol Paneli** üzerinden kritik stokları, yaklaşan son kullanma tarihlerini, ciroyu ve son işlemleri inceleyin.
2. **Stok Durumu** ekranında kritik stokları filtreleyin veya bir ilacın stok miktarını ve uyarı eşiğini değiştirin.
3. **Satış Yap** ekranında `8699514010012` barkodunu girin, satış miktarını yazın ve satışı kaydedin. **Satış Geçmişi** ve **Stok Durumu** ekranlarından sonucu kontrol edin.
4. **Alım Geçmişi** ekranında tedarikçi veya tarih aralığına göre alımları filtreleyin.

[Stok Durumu ekran görüntüsü](docs/screenshots/stok-yonetimi.png)

## Mimari

```mermaid
flowchart LR
    UI["JavaFX / FXML"] --> C["Controller"]
    C --> S["Service"]
    S --> R["Repository / JDBC"]
    R --> DB[("SQLite")]
```

- **Controller** katmanı ekran olaylarını ve kullanıcı girdisini yönetir.
- **Service** katmanı iş kurallarını uygular. Satış kaydı, stok düşümü ve işlem günlüğü tek veritabanı işlemi içinde yazılır. Stok yetersizse veya ilacın son kullanma tarihi geçmişse satış engellenir.
- **Repository** katmanı parametrik SQL sorgularını çalıştırır. Satış kaydı, ilaç adı daha sonra değişse bile işlem anındaki adı saklar.

## Test ve derleme

```bash
mvn clean verify
```

JUnit testleri geçici SQLite veritabanlarını kullanır. Satış tutarını, stok düşümünü, yetersiz stokta satışın engellenmesini, tarih filtrelerini ve özet hesaplamalarını doğrular. GitHub Actions, Java 17 ve 21 ile derleme ve testleri çalıştırır.

## Lisans

[MIT](LICENSE)
