Feature: Aylik Faiz ve Hesap Ozeti

  Scenario: Tam bolunen bakiyeli standart hesaba aylik faiz uygulanmasi
    Given "STANDARD" turunde 12000.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabina aylik faiz uygulanir
    Then musteri hesabinin bakiyesi 12030.0 TL olmalidir

  Scenario: Hesap ozeti ile toplam yatirilan ve cekilen tutarlarin dogrulanmasi
    Given "STANDARD" turunde 1000.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabina 500.0 TL yatirilir ve 200.0 TL cekilir
    Then hesap ozetinde toplam yatirilan 500.0 TL toplam cekilen 200.0 TL ve islem sayisi 2 olmalidir

  @hata
  Scenario: Kuruslu aylik faiz hesabinin dogru yapilmasi
    Given "STANDARD" turunde 1000.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabina aylik faiz uygulanir
    Then musteri hesabinin bakiyesi 1002.5 TL olmalidir
