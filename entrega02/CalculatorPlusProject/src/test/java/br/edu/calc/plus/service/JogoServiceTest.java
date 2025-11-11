package br.edu.calc.plus.service;

import br.edu.calc.plus.repo.JogoRepo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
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
void testGetAcertosUltimos10Dias() {

    for (int i = 0; i < 10; i++) {
        LocalDateTime dtIni = LocalDate.now().minusDays(9 - i).atStartOfDay();
        LocalDateTime dtFim = LocalDate.now().minusDays(9 - i).atTime(23, 59, 59);
        when(jDao.getAcertosDia(dtIni, dtFim)).thenReturn(5L);
    }


    long[] result = jogoService.getAcertosUltimos10Dias();


    long[] expected = {5L, 5L, 5L, 5L, 5L, 5L, 5L, 5L, 5L, 5L};
    assertArrayEquals(expected, result);
}
}