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
    @Test
    void testBonusInicial() throws Exception {
        // Testa que o bônus está dentro de um range esperado para soma com 75 acertos
        // bonusUsuario(75) = 0.3, bonusOperacao(soma) = 0.1
        // valor = (rand * 9 + 0.1) * (1 + 0.3) = (rand * 9 + 0.1) * 1.3
        // range: (0 + 0.1) * 1.3 = 0.13 até (9 + 0.1) * 1.3 = 11.83
        when(jDao.getAllAcertosUser(anyInt())).thenReturn(75L);
        
        BigDecimal resultado = jogoService.bonusInicial(EOperator.soma, 1);
        
        assertTrue(resultado.compareTo(new BigDecimal("0.13")) >= 0, 
            "Bônus deve ser >= 0.13, mas foi: " + resultado);
        assertTrue(resultado.compareTo(new BigDecimal("11.83")) <= 0, 
            "Bônus deve ser <= 11.83, mas foi: " + resultado);
    }
    
    @Test
    void testeSomaInicialSomaComMenosQue10Acertos() throws Exception {
        // Testa que o bônus está dentro de um range esperado para soma com 8 acertos
        // bonusUsuario(8) = 0, bonusOperacao(soma) = 0.1
        // valor = (rand * 9 + 0.1) * (1 + 0) = rand * 9 + 0.1
        // range: 0.1 até 9.1
        when(jDao.getAllAcertosUser(anyInt())).thenReturn(8L);
        
        BigDecimal resultado = jogoService.bonusInicial(EOperator.soma, 1);
        
        assertTrue(resultado.compareTo(new BigDecimal("0.10")) >= 0, 
            "Bônus deve ser >= 0.10, mas foi: " + resultado);
        assertTrue(resultado.compareTo(new BigDecimal("9.10")) <= 0, 
            "Bônus deve ser <= 9.10, mas foi: " + resultado);
    }

    @Test
    void testBonusInicialSubtracaoCom75Acertos() throws Exception {
        // Testa que o bônus está dentro de um range esperado para subtração com 75 acertos
        // bonusUsuario(75) = 0.3, bonusOperacao(subtracao) = 0.2
        // valor = (rand * 9 + 0.2) * (1 + 0.3) = (rand * 9 + 0.2) * 1.3
        // range: (0 + 0.2) * 1.3 = 0.26 até (9 + 0.2) * 1.3 = 11.96
        when(jDao.getAllAcertosUser(anyInt())).thenReturn(75L);
        
        BigDecimal resultado = jogoService.bonusInicial(EOperator.subtracao, 1);
        
        assertTrue(resultado.compareTo(new BigDecimal("0.26")) >= 0, 
            "Bônus deve ser >= 0.26, mas foi: " + resultado);
        assertTrue(resultado.compareTo(new BigDecimal("11.96")) <= 0, 
            "Bônus deve ser <= 11.96, mas foi: " + resultado);
    }



}
