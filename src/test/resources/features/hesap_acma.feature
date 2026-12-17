Feature: Hesap Acma Islemleri

  Scenario: Gecerli bilgilerle standart hesap acma
    When "Ali Akyuz" adina "STANDARD" turunde 500.0 TL bakiye ile hesap acilir
    Then acilan hesap aktif ve bakiyesi 500.0 TL olmalidir

  Scenario: Baslangic bakiyesi belirtilmeden premium hesap acma
    When "Ayse Demir" adina "PREMIUM" turunde bakiye belirtilmeden hesap acilir
    Then acilan hesap aktif ve bakiyesi 0.0 TL olmalidir

  @hata
  Scenario: Negatif baslangic bakiyesi ile hesap acma reddedilmeli
    When "Ali Akyuz" adina "STANDARD" turunde -100.0 TL bakiye ile hesap acilmaya calisilir
    Then bdd islemi reddedilmelidir
