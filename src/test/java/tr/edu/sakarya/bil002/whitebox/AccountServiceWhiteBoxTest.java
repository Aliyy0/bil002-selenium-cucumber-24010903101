package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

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
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

/**
 * Beyaz kutu testleri: AccountService ve TransactionService icindeki tum if/else dallarini
 * ve kosullari kapsamak, ayrica kod incelemesiyle bulunan hatalari kanitlamak icin yazilmistir.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    // ===================== createAccount ve sorgulama dallari =====================

    @Test
    void createAccount_nullSahipAdi_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(null, "STANDARD", 100.0));
    }

    @Test
    void createAccount_nullHesapTuru_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", null, 100.0));
    }

    @Test
    void findAccount_mevcutVeMevcutDegil_dallar() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertTrue(accountService.findAccount(hesap.getAccountNumber()).isPresent());
        assertFalse(accountService.findAccount("0000000000").isPresent());
        assertFalse(accountService.getAllAccounts().isEmpty());
    }

    // ===================== deposit dallari ve H-03 =====================

    @Test
    void deposit_nullTutar_reddedilmeli() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), null));
    }

    @Tag("hata")
    @Test
    void deposit_reddedilenDeneme_failedKayitOlusturmali() {
        // R-2.7: Reddedilen para yatirma denemesinde FAILED kaydi olusmalidir. Rapor: H-03
        Account hesap = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 15000.0));
        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());
        boolean failedVarMi = gecmis.stream()
                .anyMatch(t -> t.getType() == TransactionType.DEPOSIT && t.getStatus() == TransactionStatus.FAILED);
        assertTrue(failedVarMi, "Reddedilen deposit icin FAILED islem kaydi olusturulmali");
    }

    // ===================== withdraw dallari, H-07 ve H-08 =====================

    @Test
    void withdraw_nullVeSifirVeNegatifTutar_reddedilmeli() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), -50.0));
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 8000.0);
        accountService.withdraw(hesap.getAccountNumber(), 3000.0);
        accountService.withdraw(hesap.getAccountNumber(), 2000.0);
        assertEquals(5000.0, transactionService.getDailyWithdrawalTotal(hesap.getAccountNumber()), 0.001);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 1.0));
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        Account hesap = accountService.createAccount("Veli", "PREMIUM", 25000.0);
        accountService.withdraw(hesap.getAccountNumber(), 10000.0);
        accountService.withdraw(hesap.getAccountNumber(), 9000.0);
        assertEquals(19000.0, transactionService.getDailyWithdrawalTotal(hesap.getAccountNumber()), 0.001);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 1500.0));
    }

    @Tag("hata")
    @Test
    void withdraw_oncekiGununCekimi_bugunkuLimitiEtkilememeli() {
        // R-3.5 ve G-6: Onceki gunlerin cekimleri bugunku gunluk limite dahil edilmez. Rapor: H-07
        Account hesap = accountService.createAccount("Ali", "STANDARD", 10000.0);
        Transaction dunkuCekim = new Transaction(
                hesap.getAccountNumber(),
                TransactionType.WITHDRAWAL,
                5000.0,
                5000.0,
                "Dunku para cekme",
                TransactionStatus.SUCCESS);
        dunkuCekim.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(dunkuCekim);

        Account guncel = accountService.withdraw(hesap.getAccountNumber(), 1000.0);
        assertEquals(9000.0, guncel.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_reddedilenDeneme_failedKayitOlusturmali() {
        // R-3.8: Reddedilen para cekme denemesinde FAILED kaydi olusmalidir. Rapor: H-08
        Account hesap = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 500.0));
        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());
        boolean failedVarMi = gecmis.stream()
                .anyMatch(t -> t.getType() == TransactionType.WITHDRAWAL && t.getStatus() == TransactionStatus.FAILED);
        assertTrue(failedVarMi, "Reddedilen withdraw icin FAILED islem kaydi olusturulmali");
    }

    // ===================== transfer dallari =====================

    @Test
    void transfer_nullVeGecersizTutar_reddedilmeli() {
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 500.0);
        Account hedef = accountService.createAccount("Veli", "STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), -10.0));
    }

    @Test
    void transfer_olmayanHesap_reddedilmeli() {
        Account kaynak = accountService.createAccount("Ali", "STANDARD", 500.0);
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer("9999999998", kaynak.getAccountNumber(), 100.0));
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer(kaynak.getAccountNumber(), "9999999997", 100.0));
    }

    // ===================== calculateInterest dallari ve H-13 =====================

    @Test
    void calculateInterest_standartHesap_tamBolunenBakiye() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 12000.0);
        Account guncel = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(12030.0, guncel.getBalance(), 0.001);
    }

    @Test
    void calculateInterest_premiumHesap_tamBolunenBakiye() {
        Account hesap = accountService.createAccount("Veli", "PREMIUM", 12000.0);
        Account guncel = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(12050.0, guncel.getBalance(), 0.001);
    }

    @Test
    void calculateInterest_dondurulmusHesap_reddedilmeli() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 1000.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(hesap.getAccountNumber()));
    }

    @Tag("hata")
    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        // R-8.3: 1000 * 0.03 / 12 = 2.50 TL (longValue tamsayi bolmesi nedeniyle 2.00 hesapliyor). Rapor: H-13
        Account hesap = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account guncel = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(1002.50, guncel.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        // R-8.3: 1000 * 0.05 / 12 = 4.17 TL (longValue tamsayi bolmesi nedeniyle 4.00 hesapliyor). Rapor: H-13
        Account hesap = accountService.createAccount("Veli", "PREMIUM", 1000.0);
        Account guncel = accountService.calculateInterest(hesap.getAccountNumber());
        assertEquals(1004.17, guncel.getBalance(), 0.001);
    }

    // ===================== getTransactionHistory dallari =====================

    @Test
    void getTransactionHistory_olmayanHesap_hataDonmeli() {
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getTransactionHistory("9999999991"));
    }

    @Test
    void getTransactionHistory_yeniHesapBosVeIslemSonrasiAzalanSirali() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 1000.0);
        assertTrue(accountService.getTransactionHistory(hesap.getAccountNumber()).isEmpty());

        accountService.deposit(hesap.getAccountNumber(), 200.0);
        accountService.withdraw(hesap.getAccountNumber(), 100.0);

        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());
        assertEquals(2, gecmis.size());
        assertEquals(TransactionType.WITHDRAWAL, gecmis.get(0).getType());
        assertEquals(TransactionType.DEPOSIT, gecmis.get(1).getType());
    }
}