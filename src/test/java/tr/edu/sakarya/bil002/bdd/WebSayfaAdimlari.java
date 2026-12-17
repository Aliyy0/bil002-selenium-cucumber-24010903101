package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class WebSayfaAdimlari {

    private WebDriver driver;

    @Before
    public void tarayiciyiBaslat() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @After
    public void tarayiciyiKapat() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Given("{string} adresi tarayicida acilir")
    public void adresAcilir(String url) {
        driver.get(url);
    }

    @Then("sayfa basligi {string} icermelidir")
    public void sayfaBasligiDogrulanir(String beklenenMetin) {
        String baslik = driver.getTitle();
        assertTrue(baslik != null && baslik.contains(beklenenMetin),
                "Beklenen baslik icerigi bulunamadi: " + beklenenMetin + ", gercek: " + baslik);
    }
}
