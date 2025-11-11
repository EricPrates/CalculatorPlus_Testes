package funcional;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TelaDeLoginTest {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void setUp() {

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }


    private void irParaLogin() {
        driver.get("http://localhost:9000/login");
    }


    private void tentarLogin(String usuario, String senha) {
        irParaLogin();
        driver.findElement(By.id("username")).sendKeys(usuario);
        driver.findElement(By.id("password")).sendKeys(senha);
        driver.findElement(By.cssSelector(".btn")).click();
    }

    @Test
    public void credenciaisInvalidas_DeveMostrarErro() {
        tentarLogin("ric", "123");

        WebElement alerta = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".alert")));
        String mensagem = alerta.getText();
        Assertions.assertEquals("Login ou senha incorreta", mensagem);
    }

    @Test
    public void credenciaisValidas_DeveLogar() {
        tentarLogin("daves", "123456");

        WebElement boasVindas = wait.until(
            ExpectedConditions.presenceOfElementLocated(By.cssSelector(".navbar-brand > span"))
        );
        Assertions.assertEquals("Bem Vindo, Daves Martins", boasVindas.getText());
    }

    @Test
    public void devemSerAcessiveisSemLogin() {
        irParaLogin();

        // Dashboard - deve ser acessível
        clicarNoMenu(1);
        wait.until(ExpectedConditions.urlContains("home"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("home"));

        // Competição - deve redirecionar para login
        clicarNoMenu(2);
        wait.until(ExpectedConditions.urlContains("login"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("login"));
        
        // Cadastro - deve ser acessível
        clicarNoMenu(3);
        wait.until(ExpectedConditions.urlContains("user"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("user"));

    }


    private void clicarNoMenu(int numero) {
        driver.findElement(By.cssSelector("li:nth-child(" + numero + ") p")).click();
    }
}