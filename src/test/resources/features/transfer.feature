Feature: Hesaplar Arasi Transfer Islemleri

  Scenario: Iki aktif hesap arasinda basarili transfer
    Given 1000.0 TL bakiyeli aktif kaynak hesap ve 200.0 TL bakiyeli aktif hedef hesap vardir
    When kaynak hesaptan hedef hesaba 300.0 TL transfer edilir
    Then kaynak hesap bakiyesi 700.0 TL ve hedef hesap bakiyesi 500.0 TL olmalidir

  Scenario: Yetersiz bakiye ile transfer reddedilmeli
    Given 1000.0 TL bakiyeli aktif kaynak hesap ve 200.0 TL bakiyeli aktif hedef hesap vardir
    When kaynak hesaptan hedef hesaba 1500.0 TL transfer edilmeye calisilir
    Then bdd islemi reddedilmelidir

  @hata
  Scenario: Dondurulmus hedef hesaba transfer reddedilmeli
    Given 1000.0 TL bakiyeli aktif kaynak hesap ve 200.0 TL bakiyeli dondurulmus hedef hesap vardir
    When kaynak hesaptan hedef hesaba 100.0 TL transfer edilmeye calisilir
    Then bdd islemi reddedilmelidir

  @hata
  Scenario: Ayni hesaptan kendisine transfer reddedilmeli
    Given "STANDARD" turunde 1000.0 TL bakiyeli aktif bir musteri hesabi vardir
    When musteri hesabindan kendi hesabina 100.0 TL transfer edilmeye calisilir
    Then bdd islemi reddedilmelidir
