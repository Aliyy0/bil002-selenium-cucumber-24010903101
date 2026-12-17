Feature: Para Cekme Islemleri

  Scenario: Aktif hesaptan gecerli miktarda para cekme
    Given "STANDARD" turunde 1000.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabindan 400.0 TL cekilir
    Then musteri hesabinin bakiyesi 600.0 TL olmalidir
    And musteri islem gecmisinde "WITHDRAWAL" kaydi bulunmalidir

  Scenario: Bakiyeden fazla para cekme girisimi reddedilmeli
    Given "STANDARD" turunde 1000.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabindan 1500.0 TL cekilmeye calisilir
    Then bdd islemi reddedilmelidir
    And musteri hesabinin bakiyesi 1000.0 TL olmalidir

  @hata
  Scenario: Dondurulmus hesaptan para cekme girisimi reddedilmeli
    Given "STANDARD" turunde 1000.0 TL bakiyeli dondurulmus bir musteri hesabi vardir
    When musteri hesabindan 100.0 TL cekilmeye calisilir
    Then bdd islemi reddedilmelidir

  @hata
  Scenario: Hesaptaki bakiyenin tamami cekilebilmeli
    Given "STANDARD" turunde 500.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabindan 500.0 TL cekilir
    Then musteri hesabinin bakiyesi 0.0 TL olmalidir
