package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Entegrasyon testleri: HTTP katmanindan veritabanina kadar tum akisi test eder.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Tag("hata")
    @Test
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        // R-10.2: Bulunamayan hesap icin 404 Not Found donmelidir (200 OK donuyor). Rapor: H-14
        mockMvc.perform(get("/api/accounts/9999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        String body = "{\"ownerName\":\"Ali Akyuz\",\"accountType\":\"STANDARD\",\"initialBalance\":500.0}";
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerName").value("Ali Akyuz"))
                .andExpect(jsonPath("$.accountType").value("STANDARD"))
                .andExpect(jsonPath("$.balance").value(500.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void getAllAccountsVeGetAccount_mevcutHesap_200Donmeli() throws Exception {
        Account hesap = accountService.createAccount("Veli Kaya", "PREMIUM", 1200.0);

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/accounts/{no}", hesap.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(hesap.getAccountNumber()))
                .andExpect(jsonPath("$.balance").value(1200.0));
    }

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        Account hesap = accountService.createAccount("Ayse Demir", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/{no}/deposit", hesap.getAccountNumber())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":250.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1250.0));
    }

    @Test
    void withdraw_aktifHesap_200Donmeli() throws Exception {
        Account hesap = accountService.createAccount("Can Yilmaz", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/{no}/withdraw", hesap.getAccountNumber())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":300.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(700.0));
    }

    @Test
    void freezeUnfreezeCloseVeInterest_endpointleri_200Donmeli() throws Exception {
        Account hesap = accountService.createAccount("Ece Su", "STANDARD", 12000.0);
        String no = hesap.getAccountNumber();

        mockMvc.perform(post("/api/accounts/{no}/interest", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(12030.0));

        mockMvc.perform(post("/api/accounts/{no}/freeze", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));

        mockMvc.perform(post("/api/accounts/{no}/unfreeze", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        Account sifirHesap = accountService.createAccount("Sifir Bakiye", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts/{no}/close", sifirHesap.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void transferVeTransactionHistory_200Donmeli() throws Exception {
        Account kaynak = accountService.createAccount("Kaynak", "STANDARD", 1000.0);
        Account hedef = accountService.createAccount("Hedef", "STANDARD", 200.0);
        String body = String.format("{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":400.0}",
                kaynak.getAccountNumber(), hedef.getAccountNumber());

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(400.0));

        mockMvc.perform(get("/api/accounts/{no}/transactions", kaynak.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("TRANSFER"));

        mockMvc.perform(get("/api/transactions/{no}", hedef.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("TRANSFER"));
    }

    @Test
    void hataDurumlari_400_404_409_422Donmeli() throws Exception {
        Account hesap = accountService.createAccount("Hata Test", "STANDARD", 500.0);
        String no = hesap.getAccountNumber();

        // 400 Bad Request - validasyon (@NotNull amount eksik)
        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        // 400 Bad Request - bozuk JSON
        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bozuk-json"))
                .andExpect(status().isBadRequest());

        // 404 Not Found - olmayan hesaba para yatirma
        mockMvc.perform(post("/api/accounts/9999999992/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.0}"))
                .andExpect(status().isNotFound());

        // 422 Unprocessable Entity - yetersiz bakiye
        mockMvc.perform(post("/api/accounts/{no}/withdraw", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":900.0}"))
                .andExpect(status().isUnprocessableEntity());

        // 409 Conflict - dondurulmus hesaba para yatirma
        accountService.freezeAccount(no);
        mockMvc.perform(post("/api/accounts/{no}/deposit", no)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.0}"))
                .andExpect(status().isConflict());
    }
}
