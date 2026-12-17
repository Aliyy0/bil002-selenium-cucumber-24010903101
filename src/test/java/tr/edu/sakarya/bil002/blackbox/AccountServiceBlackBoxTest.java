package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnizca docs/GEREKSINIMLER.md belgesine bakarak yazilmistir.
 * EP, BVA, Durum Gecis Testi ve Karar Tablosu tekniklerini kapsar.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    // ===================== EP TESTLERI — Denklik Sinifi Bolumleme =====================

    @Test
    void createAccount_gecerliStandard_basarili() {
        Account hesap = accountService.createAccount("Ali Akyuz", "STANDARD", 500.0);
        assertNotNull(hesap.getAccountNumber());
        assertEquals(10, hesap.getAccountNumber().length());
        assertEquals(AccountStatus.ACTIVE, hesap.getStatus());
        assertEquals(500.0, hesap.getBalance(), 0.001);
    }

    @Test
    void createAccount_nullBaslangicBakiyesi_sifirKabulEdilmeli() {
        Account hesap = accountService.createAccount("Ali Akyuz", "PREMIUM", null);
        assertEquals(0.0, hesap.getBalance(), 0.001);
    }

    @Test
    void createAccount_bosAd_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("   ", "STANDARD", 100.0));
    }

    @Test
    void createAccount_gecersizHesapTuru_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali Akyuz", "GOLD", 100.0));
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBaslangicBakiyesi_reddedilmeli() {
        // R-1.4: initialBalance negatif ise reddedilir. Rapor: H-01
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali Akyuz", "STANDARD", -50.0));
    }

    @Test
    void deposit_gecerliMiktar_basarili() {
        Account hesap = accountService.createAccount("Ayse Yilmaz", "STANDARD", 1000.0);
        Account guncel = accountService.deposit(hesap.getAccountNumber(), 500.0);
        assertEquals(1500.0, guncel.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        // R-2.2: amount <= 0 (0 dahil) reddedilir. Rapor: H-02
        Account hesap = accountService.createAccount("Ayse Yilmaz", "STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        Account hesap = accountService.createAccount("Ayse Yilmaz", "STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), -100.0));
        assertEquals(1000.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        Account hesap = accountService.createAccount("Ayse Yilmaz", "STANDARD", 1000.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 100.0));
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        Account hesap = accountService.createAccount("Ayse Yilmaz", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 100.0));
    }

    @Test
    void deposit_olmayanHesap_reddedilmeli() {
        assertThrows(AccountNotFoundException.class,
                () -> accountService.deposit("9999999999", 100.0));
    }

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_reddedilmeli() {
        // R-3.3: Hesap ACTIVE olmalidir, FROZEN hesaptan cekim reddedilir. Rapor: H-04
        Account hesap = accountService.createAccount("Mehmet Demir", "STANDARD", 1000.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void withdraw_kapaliHesap_reddedilmeli() {
        // R-3.3: Hesap ACTIVE olmalidir, CLOSED hesaptan cekim reddedilir. Rapor: H-04
        Account hesap = accountService.createAccount("Mehmet Demir", "STANDARD", 1000.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 100.0));
    }

    // ===================== BVA TESTLERI — Sinir Deger Analizi =====================

    @Tag("hata")
    @Test
    void deposit_sifirTL_sinirDegeri() {
        // R-2.2: 0.0 TL sinir degeri reddedilmelidir. Rapor: H-02
        Account hesap = accountService.createAccount("Ali Kaya", "STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        Account hesap = accountService.createAccount("Ali Kaya", "STANDARD", 500.0);
        Account guncel = accountService.deposit(hesap.getAccountNumber(), 0.01);
        assertEquals(500.01, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        Account hesap = accountService.createAccount("Ali Kaya", "STANDARD", 0.0);
        Account guncel = accountService.deposit(hesap.getAccountNumber(), 10000.0);
        assertEquals(10000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimumuAsan_10001TL() {
        Account hesap = accountService.createAccount("Ali Kaya", "STANDARD", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 10000.01));
    }

    @Test
    void deposit_premiumMaksimum_50000TL() {
        Account hesap = accountService.createAccount("Zeynep Ak", "PREMIUM", 0.0);
        Account guncel = accountService.deposit(hesap.getAccountNumber(), 50000.0);
        assertEquals(50000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000_01TL() {
        Account hesap = accountService.createAccount("Zeynep Ak", "PREMIUM", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 50000.01));
    }

    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        // R-3.4: Bakiyenin tamami cekilebilir (cekim sonrasi bakiye 0 olabilir). Rapor: H-05
        Account hesap = accountService.createAccount("Can Yildiz", "STANDARD", 1000.0);
        Account guncel = accountService.withdraw(hesap.getAccountNumber(), 1000.0);
        assertEquals(0.0, guncel.getBalance(), 0.001);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        Account hesap = accountService.createAccount("Can Yildiz", "STANDARD", 1000.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 1000.01));
    }

    @Test
    void withdraw_standartGunlukLimitTam_5000TL() {
        Account hesap = accountService.createAccount("Can Yildiz", "STANDARD", 6000.0);
        Account guncel = accountService.withdraw(hesap.getAccountNumber(), 5000.0);
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void withdraw_standartGunlukLimitAsimi_5000_01TL() {
        Account hesap = accountService.createAccount("Can Yildiz", "STANDARD", 6000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 5000.01));
    }

    @Tag("hata")
    @Test
    void withdraw_premiumGunlukLimitTam_20000TL() {
        // R-3.5: PREMIUM hesaptan gunde tam 20.000 TL cekilebilir. Rapor: H-06
        Account hesap = accountService.createAccount("Elif Oz", "PREMIUM", 25000.0);
        Account guncel = accountService.withdraw(hesap.getAccountNumber(), 20000.0);
        assertEquals(5000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void withdraw_premiumGunlukLimitAsimi_20000_01TL() {
        Account hesap = accountService.createAccount("Elif Oz", "PREMIUM", 25000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 20000.01));
    }

    // ===================== DURUM GECIS TESTLERI (GEREKSINIMLER 4.2) =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 500.0);
        Account guncel = accountService.freezeAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.FROZEN, guncel.getStatus());
        assertEquals(500.0, guncel.getBalance(), 0.001);
    }

    @Test
    void hesap_aktifHesapCozulemez() {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 500.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_aktiftenKapali() {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 0.0);
        Account guncel = accountService.closeAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, guncel.getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_aktifBakiyeliHesapKapatilamaz() {
        // R-7.2: Bakiye tam olarak 0 olmalidir; bakiyeli hesap kapatilamaz. Rapor: H-12
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 250.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(hesap.getAccountNumber()));
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusTekrarDondurulemez() {
        // R-5.1: Zaten FROZEN olan hesap tekrar dondurulemez. Rapor: H-11
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 500.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_donduruldutanAktife() {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 500.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        Account guncel = accountService.unfreezeAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE, guncel.getStatus());
        assertEquals(500.0, guncel.getBalance(), 0.001);
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 0.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        Account guncel = accountService.closeAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, guncel.getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusBakiyeliHesapKapatilamaz() {
        // R-7.2: FROZEN hesapta bakiye != 0 ise kapatilamaz. Rapor: H-12
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 100.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapDondurulamaz() {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(hesap.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapTekrarKapatilamaz() {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(hesap.getAccountNumber()));
    }

    // ===================== KARAR TABLOSU — Transfer kurallari =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 400.0);
        assertEquals(600.0, accountService.getAccount(kaynak.getAccountNumber()).getBalance(), 0.001);
        assertEquals(600.0, accountService.getAccount(hedef.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void transfer_tamBakiye_basarili() {
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 0.0);
        accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 1000.0);
        assertEquals(0.0, accountService.getAccount(kaynak.getAccountNumber()).getBalance(), 0.001);
        assertEquals(1000.0, accountService.getAccount(hedef.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void transfer_yetersizBakiye_reddedilmeli() {
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 300.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 200.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 500.0));
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.freezeAccount(kaynak.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // R-4.3: Hedef hesap FROZEN ise transfer reddedilmelidir. Rapor: H-09
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.freezeAccount(hedef.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_hedefKapali_reddedilmeli() {
        // R-4.3: Hedef hesap CLOSED ise transfer reddedilmelidir. Rapor: H-09
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 0.0);
        accountService.closeAccount(hedef.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // R-4.4: Bir hesaptan ayni hesaba transfer reddedilir. Rapor: H-10
        Account hesap = accountService.createAccount("Ali", "STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(hesap.getAccountNumber(), hesap.getAccountNumber(), 100.0));
    }
}