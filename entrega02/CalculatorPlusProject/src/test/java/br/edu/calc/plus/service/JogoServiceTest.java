package br.edu.calc.plus.service;

import br.edu.calc.plus.domain.EOperator;
import br.edu.calc.plus.repo.JogoRepo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JogoServiceTest {

    @Mock
    private JogoRepo jDao;
    @InjectMocks
    private JogoService jogoService;

    @Test
    @DisplayName("Testando formatação de erros")
    public void testarFormatacaoDeErros(){
        when(jDao.getAllErros()).thenReturn(1500L);

        String resultado = jogoService.getAllErros();

        assertEquals("+1k", resultado);
    }
    @Test
    @DisplayName("Testando busca de acertos")
    public void BuscarTodosOsAcertos (){
        when(jDao.getAllAcertos()).thenReturn(5L);

        Long resultado = jogoService.getAllAcertos();

        assertEquals(5L, resultado);
    }
@Test
    @DisplayName ("Teste com acertos dos útimos 10 dias ")
    void testGetAcertosUltimos10Dias() {

    for (int i = 0; i < 10; i++) {
        LocalDateTime dtIni = LocalDate.now().minusDays(9 - i).atStartOfDay();
        LocalDateTime dtFim = LocalDate.now().minusDays(9 - i).atTime(23, 59, 59);
        when(jDao.getAcertosDia(dtIni, dtFim)).thenReturn(i+1L);
    }


    long[] result = jogoService.getAcertosUltimos10Dias();


    long[] expected = {1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L};
    assertArrayEquals(expected, result);
    }
    @Test
    @DisplayName ("Teste com erros dos últimos 10 dias com números altos")
    void testErrosUltimos10Dia(){
        for (int i = 0; i < 10; i++) {
            LocalDateTime dtIni = LocalDate.now().minusDays(9 - i).atStartOfDay();
            LocalDateTime dtFim = LocalDate.now().minusDays(9 - i).atTime(23, 59, 59);
            when(jDao.getErrosDia(dtIni, dtFim)).thenReturn(i*100000L);
        }


        long[] result = jogoService.getErrosUltimos10Dias();


        long[] expected = {0L, 100000L, 200000L, 300000L, 400000L, 500000L, 600000L, 700000L, 800000L, 900000L};
        assertArrayEquals(expected, result);
    }
    private JogoService setupServiceComMocks(double valorAleatorio, long acertosUsuario) throws Exception {
        JogoService service = new JogoService();
        JogoRepo jogoRepoMock = mock(JogoRepo.class);
        Random randomMock = mock(Random.class);
        
        when(randomMock.nextDouble()).thenReturn(valorAleatorio);
        when(jogoRepoMock.getAllAcertosUser(anyInt())).thenReturn(acertosUsuario);
        
        try {
            Field randField = JogoService.class.getDeclaredField("rand");
            randField.setAccessible(true);
            randField.set(service, randomMock);

            Field jDaoField = JogoService.class.getDeclaredField("jDao");
            jDaoField.setAccessible(true);
            jDaoField.set(service, jogoRepoMock);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException("Erro ao configurar mocks via reflection: " + e.getMessage(), e);
        }

        return service;
    }
    @Test
    void testBonusInicial() throws Exception {
        JogoService service = setupServiceComMocks(0.5, 75L);
        BigDecimal resultado = service.bonusInicial(EOperator.soma, 1);
        assertEquals(0, new BigDecimal("5.52").compareTo(resultado), 
            "Esperado 5.52 mas recebeu: " + resultado);
    }
    @Test
    void testeSomaInicialSomaComMenosQue10Acertos() throws Exception {
        JogoService service = setupServiceComMocks(0.5, 8L);
        BigDecimal resultado = service.bonusInicial(EOperator.soma, 1);
        assertEquals(0, new BigDecimal("4.60").compareTo(resultado), 
            "Esperado 4.60 mas recebeu: " + resultado);
    }

    @Test
    void testBonusInicialSubtracaoCom75Acertos() throws Exception {
        JogoService service = setupServiceComMocks(0.3, 75L);
        BigDecimal resultado = service.bonusInicial(EOperator.subtracao, 1);
        assertEquals(0, new BigDecimal("3.48").compareTo(resultado), 
            "Esperado 3.48 mas recebeu: " + resultado);
    }



}
