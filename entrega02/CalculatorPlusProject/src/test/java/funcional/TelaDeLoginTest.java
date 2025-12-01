package funcional;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;

public class TelaDeLoginTest {
    WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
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

        String mensagem = driver.findElement(By.cssSelector(".alert")).getText();
        Assertions.assertEquals("Login ou senha incorreta", mensagem);
    }

    @Test
    public void credenciaisValidas_DeveLogar() {
        tentarLogin("daves", "123456");

        String boasVindas = driver.findElement(By.cssSelector(".navbar-brand > span")).getText();
        Assertions.assertEquals("Bem Vindo, Daves Martins", boasVindas);
    }

    @Test
    public void devemSerAcessiveisSemLogin() {
        irParaLogin();

        clicarNoMenu(1); // Dashboard
        Assertions.assertTrue(driver.getCurrentUrl().contains("home"));

        clicarNoMenu(2); // Competição
        Assertions.assertTrue(driver.getCurrentUrl().contains("login"));
        clicarNoMenu(3); // Cadastro
        Assertions.assertTrue(driver.getCurrentUrl().contains("user"));

    }


    private void clicarNoMenu(int numero) {
        driver.findElement(By.cssSelector("li:nth-child(" + numero + ") p")).click();
    }
}
