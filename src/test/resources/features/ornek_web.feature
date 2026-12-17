Feature: Tarayici Uzerinde Sayfa Kontrolu

  Scenario: Ornek web sayfasinin acilmasi ve basliginin dogrulanmasi
    Given "https://example.com" adresi tarayicida acilir
    Then sayfa basligi "Example Domain" icermelidir
