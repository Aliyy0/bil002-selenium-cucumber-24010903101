# BIL 002 — Banka Hesap Yönetim API'si Test ve Kalite Raporu

- **Öğrenci:** Ali Akyüz (24010903101)
- **Proje:** `bil002-bankaccount-24010903101` (`bankaccount-api`, Java 17, Spring Boot 3.3.4, Maven)
- **Depo:** `https://github.com/Aliyy0/bil002-bankaccount-24010903101`

---

## 1. Kapsama Özeti (JaCoCo)

Servis katmanı hedefi olan **>= %80 dal kapsamı (branch coverage)** `tr.edu.sakarya.bil002.service` paketinde **%96,43** dal kapsamı ve **%100,00** satır kapsamı ile aşılmıştır.

| Paket | Dal Kapsama (%) | Satır Kapsama (%) |
| :--- | :---: | :---: |
| `tr.edu.sakarya.bil002.service` | 96,43 | 100,00 |
| `tr.edu.sakarya.bil002.exception` | 50,00 | 89,29 |
| `tr.edu.sakarya.bil002.controller` | 100,00 | 100,00 |
| `tr.edu.sakarya.bil002.model` | 100,00 | 71,11 |
| `tr.edu.sakarya.bil002.dto` | 100,00 | 60,71 |
| `tr.edu.sakarya.bil002` | 100,00 | 33,33 |

---

## 2. Tespit Edilen Kasıtlı Hatalar (Kaynak Kod Düzeltilmemiştir)

Kaynak koddaki kasıtlı hatalar ilgili testlerde `@Tag("hata")` / `@hata` ile kanıtlanmış, üretim koduna (`src/main/`) müdahale edilmemiştir.

| Hata ID | İlgili Gereksinim / Sınıf | Tespit Edilen Kusur | Etki |
| :--- | :--- | :--- | :--- |
| **H-01** | `R-1.4` / `AccountService.createAccount` | Negatif `initialBalance` değeri reddedilmiyor. | Yüksek |
| **H-02** | `R-2.2` / `AccountService.deposit` | `amount == 0` için `amount < 0` kontrolü yapıldığı için sıfır tutar reddedilmiyor. | Orta |
| **H-03** | `R-2.7` / `AccountService.deposit` | Reddedilen para yatırma denemesinde `FAILED` işlem kaydı oluşturulmuyor. | Düşük |
| **H-04** | `R-3.3` / `AccountService.withdraw` | Çekim öncesi hesabın `ACTIVE` durumu doğrulanmıyor (`FROZEN`/`CLOSED` hesaptan çekim yapılabiliyor). | Kritik |
| **H-05** | `R-3.4` / `AccountService.ensureSufficientBalance` | `amount >= balance` koşulu nedeniyle bakiyenin tamamı çekilemiyor. | Orta |
| **H-06** | `R-3.5` / `AccountService.checkDailyWithdrawalLimit` | `PREMIUM` hesapta günlük limit tam `20000.0` TL iken `total >= limit` hatasıyla reddediliyor. | Orta |
| **H-07** | `R-3.5` / `TransactionService.getDailyWithdrawalTotal` | Tarih filtresi olmadığı için önceki günlerin çekimleri bugünkü günlük limite ekleniyor. | Yüksek |
| **H-08** | `R-3.8` / `AccountService.withdraw` | Reddedilen para çekme denemesinde `FAILED` işlem kaydı oluşturulmuyor. | Düşük |
| **H-09** | `R-4.3` / `AccountService.validateTransferParties` | Hedef hesabın `ACTIVE` durumu kontrol edilmiyor (`FROZEN`/`CLOSED` hesaba transfer yapılabiliyor). | Yüksek |
| **H-10** | `R-4.4` / `AccountService.transfer` | Kaynak ve hedef hesap aynı olduğunda (`fromAccount.equals(toAccount)`) transfer reddedilmiyor. | Yüksek |
| **H-11** | `R-5.1` / `AccountService.freezeAccount` | Zaten `FROZEN` olan hesap tekrar dondurulabiliyor (`CLOSED` kontrolü yetersiz). | Orta |
| **H-12** | `R-7.2` / `AccountService.closeAccount` | Bakiyesi sıfır olmayan (`balance != 0`) hesap kapatılabiliyor. | Kritik |
| **H-13** | `R-8.3` / `AccountService.calculateInterest` | `balance.longValue()` ile tamsayı bölmesi yapıldığı için kuruşlu faizler eksik/yanlış hesaplanıyor. | Kritik |
| **H-14** | `R-10.2` / `AccountController.getAccount` | Bulunamayan hesapta `404 Not Found` yerine `200 OK` (`null` gövde) dönülüyor. | Orta |

---

## 3. TDD Döngüsü Kayıtları (`GET /api/accounts/{accountNumber}/summary`)

- **RED (`bf59b18`):** `AccountSummaryTddTest` eklendi; uç nokta henüz bulunmadığı için `404` ile başarısız oldu.
- **GREEN (`0eb8c68`):** `AccountSummary` DTO'su, `AccountService.getAccountSummary` ve `AccountController.getSummary` eklendi; testler geçti.
- **REFACTOR (`57024ac`):** Özet hesaplama mantığı `TransactionService.calculateSummary` metoduna taşındı ve kullanılmayan import temizlendi.

---

## 4. BDD / Cucumber ve Entegrasyon Testleri

- `src/test/resources/features/` altında `hesap_acma.feature`, `para_cekme.feature`, `transfer.feature`, `hesap_durum_gecisleri.feature` ve `faiz_ve_ozet.feature` dosyaları ile `BankaBddAdimlari` eklendi (`6261d56`).
- `AccountControllerIntegrationTest` ile HTTP `200`, `201`, `400`, `404`, `409`, `422` akışları ve `H-14` kusuru doğrulandı (`8658906`).
- `mvn checkstyle:check` 0 ihlal ile tamamlandı.

