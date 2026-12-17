package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.dto.AccountSummary;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

public class BankaBddAdimlari {

    @Autowired
    private AccountService accountService;

    private Account musteriHesabi;
    private Account kaynakHesap;
    private Account hedefHesap;
    private Exception yakalananHata;

    @When("{string} adina {string} turunde {double} TL bakiye ile hesap acilir")
    public void hesapAcilir(String ad, String tur, double bakiye) {
        musteriHesabi = accountService.createAccount(ad, tur, bakiye);
    }

    @When("{string} adina {string} turunde bakiye belirtilmeden hesap acilir")
    public void bakiyeBelirtilmedenHesapAcilir(String ad, String tur) {
        musteriHesabi = accountService.createAccount(ad, tur, null);
    }

    @When("{string} adina {string} turunde {double} TL bakiye ile hesap acilmaya calisilir")
    public void hesapAcilmayaCalisilir(String ad, String tur, double bakiye) {
        yakalananHata = null;
        try {
            musteriHesabi = accountService.createAccount(ad, tur, bakiye);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("acilan hesap aktif ve bakiyesi {double} TL olmalidir")
    public void acilanHesapDogrulanir(double beklenenBakiye) {
        assertEquals(AccountStatus.ACTIVE, musteriHesabi.getStatus());
        assertEquals(beklenenBakiye, musteriHesabi.getBalance(), 0.001);
    }

    @Given("{string} turunde {double} TL bakiyeli aktif bir musteri hesabi vardir")
    public void aktifMusteriHesabiVardir(String tur, double bakiye) {
        musteriHesabi = accountService.createAccount("BDD Musteri", tur, bakiye);
    }

    @Given("{string} turunde {double} TL bakiyeli dondurulmus bir musteri hesabi vardir")
    public void dondurulmusMusteriHesabiVardir(String tur, double bakiye) {
        musteriHesabi = accountService.createAccount("BDD Musteri", tur, bakiye);
        accountService.freezeAccount(musteriHesabi.getAccountNumber());
    }

    @When("musteri hesabindan {double} TL cekilir")
    public void musteriHesabindanCekilir(double tutar) {
        accountService.withdraw(musteriHesabi.getAccountNumber(), tutar);
    }

    @When("musteri hesabindan {double} TL cekilmeye calisilir")
    public void musteriHesabindanCekilmeyeCalisilir(double tutar) {
        yakalananHata = null;
        try {
            accountService.withdraw(musteriHesabi.getAccountNumber(), tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("musteri hesabinin bakiyesi {double} TL olmalidir")
    public void musteriHesabiBakiyesiOlmali(double beklenen) {
        double gercek = accountService.getAccount(musteriHesabi.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.001);
    }

    @Then("musteri islem gecmisinde {string} kaydi bulunmalidir")
    public void musteriIslemGecmisindeKayitBulunmalidir(String tip) {
        TransactionType beklenenTip = TransactionType.valueOf(tip);
        boolean varMi = accountService.getTransactionHistory(musteriHesabi.getAccountNumber()).stream()
                .anyMatch(t -> t.getType() == beklenenTip);
        assertTrue(varMi, "Islem gecmisinde " + tip + " kaydi bulunamadi");
    }

    @Given("{double} TL bakiyeli aktif kaynak hesap ve {double} TL bakiyeli aktif hedef hesap vardir")
    public void ikiAktifHesapVardir(double kaynakBakiye, double hedefBakiye) {
        kaynakHesap = accountService.createAccount("Kaynak", "STANDARD", kaynakBakiye);
        hedefHesap = accountService.createAccount("Hedef", "STANDARD", hedefBakiye);
    }

    @Given("{double} TL bakiyeli aktif kaynak hesap ve {double} TL bakiyeli dondurulmus hedef hesap vardir")
    public void kaynakAktifHedefDondurulmusVardir(double kaynakBakiye, double hedefBakiye) {
        kaynakHesap = accountService.createAccount("Kaynak", "STANDARD", kaynakBakiye);
        hedefHesap = accountService.createAccount("Hedef", "STANDARD", hedefBakiye);
        accountService.freezeAccount(hedefHesap.getAccountNumber());
    }

    @When("kaynak hesaptan hedef hesaba {double} TL transfer edilir")
    public void transferEdilir(double tutar) {
        accountService.transfer(kaynakHesap.getAccountNumber(), hedefHesap.getAccountNumber(), tutar);
    }

    @When("kaynak hesaptan hedef hesaba {double} TL transfer edilmeye calisilir")
    public void transferEdilmeyeCalisilir(double tutar) {
        yakalananHata = null;
        try {
            accountService.transfer(kaynakHesap.getAccountNumber(), hedefHesap.getAccountNumber(), tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @When("musteri hesabindan kendi hesabina {double} TL transfer edilmeye calisilir")
    public void kendiHesabinaTransferEdilmeyeCalisilir(double tutar) {
        yakalananHata = null;
        try {
            accountService.transfer(musteriHesabi.getAccountNumber(), musteriHesabi.getAccountNumber(), tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("kaynak hesap bakiyesi {double} TL ve hedef hesap bakiyesi {double} TL olmalidir")
    public void transferBakiyeleriDogrulanir(double beklenenKaynak, double beklenenHedef) {
        assertEquals(beklenenKaynak, accountService.getAccount(kaynakHesap.getAccountNumber()).getBalance(), 0.001);
        assertEquals(beklenenHedef, accountService.getAccount(hedefHesap.getAccountNumber()).getBalance(), 0.001);
    }

    @When("musteri hesabi dondurulur")
    public void musteriHesabiDondurulur() {
        accountService.freezeAccount(musteriHesabi.getAccountNumber());
    }

    @When("musteri hesabi tekrar aktiflestirilir")
    public void musteriHesabiAktiflestirilir() {
        accountService.unfreezeAccount(musteriHesabi.getAccountNumber());
    }

    @When("musteri hesabi kapatilir")
    public void musteriHesabiKapatilir() {
        accountService.closeAccount(musteriHesabi.getAccountNumber());
    }

    @When("musteri hesabi kapatilmaya calisilir")
    public void musteriHesabiKapatilmayaCalisilir() {
        yakalananHata = null;
        try {
            accountService.closeAccount(musteriHesabi.getAccountNumber());
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("musteri hesabi durumu {string} olmalidir")
    public void musteriHesabiDurumuOlmalidir(String beklenenDurum) {
        AccountStatus gercek = accountService.getAccount(musteriHesabi.getAccountNumber()).getStatus();
        assertEquals(AccountStatus.valueOf(beklenenDurum), gercek);
    }

    @When("musteri hesabina aylik faiz uygulanir")
    public void musteriHesabinaAylikFaizUygulanir() {
        accountService.calculateInterest(musteriHesabi.getAccountNumber());
    }

    @When("musteri hesabina {double} TL yatirilir ve {double} TL cekilir")
    public void yatirmaVeCekmeYapilir(double yatirilan, double cekilen) {
        accountService.deposit(musteriHesabi.getAccountNumber(), yatirilan);
        accountService.withdraw(musteriHesabi.getAccountNumber(), cekilen);
    }

    @Then("hesap ozetinde toplam yatirilan {double} TL toplam cekilen {double} TL ve islem sayisi {int} olmalidir")
    public void hesapOzetiDogrulanir(double beklenenYatirilan, double beklenenCekilen, int beklenenSayi) {
        AccountSummary ozet = accountService.getAccountSummary(musteriHesabi.getAccountNumber());
        assertEquals(beklenenYatirilan, ozet.totalDeposited(), 0.001);
        assertEquals(beklenenCekilen, ozet.totalWithdrawn(), 0.001);
        assertEquals(beklenenSayi, ozet.transactionCount());
    }

    @Then("bdd islemi reddedilmelidir")
    public void bddIslemiReddedilmelidir() {
        assertNotNull(yakalananHata, "Islemin reddedilmesi bekleniyordu ama basarili oldu");
    }
}
