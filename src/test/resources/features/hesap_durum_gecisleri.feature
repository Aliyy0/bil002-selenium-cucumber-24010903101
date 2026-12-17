Feature: Hesap Durum Gecisleri

  Scenario: Aktif hesabin dondurulmasi ve tekrar aktiflestirilmesi
    Given "STANDARD" turunde 500.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabi dondurulur
    Then musteri hesabi durumu "FROZEN" olmalidir
    When musteri hesabi tekrar aktiflestirilir
    Then musteri hesabi durumu "ACTIVE" olmalidir

  Scenario: Bakiyesi sifir olan aktif hesabin kapatilmasi
    Given "STANDARD" turunde 0.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabi kapatilir
    Then musteri hesabi durumu "CLOSED" olmalidir

  @hata
  Scenario: Bakiyesi sifir olmayan hesabin kapatilmasi reddedilmeli
    Given "STANDARD" turunde 250.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabi kapatilmaya calisilir
    Then bdd islemi reddedilmelidir
