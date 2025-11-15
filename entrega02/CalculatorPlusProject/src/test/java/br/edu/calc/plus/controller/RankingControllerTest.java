package br.edu.calc.plus.controller;

import br.edu.calc.plus.domain.dto.RankingDTO;
import br.edu.calc.plus.service.PartidaService;
import br.edu.calc.plus.util.LogadoUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ModelMap;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RankingControllerTest {

    @Mock
    private PartidaService partidaService;

    @Mock
    private LogadoUtil logadoUtil;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private RankingController rankingController;

    private ModelMap modelMap;
    private List<RankingDTO> rankingMock;

    @BeforeEach
    void setUp() {
        modelMap = new ModelMap();
        rankingMock = new ArrayList<>();
    }

    @Test
    void deveExibirRankingOrdenadoPorPontuacao() {

        RankingDTO primeiro = new RankingDTO(1, "Maria Silva", 1500.0, 15L, 5L);
        RankingDTO segundo = new RankingDTO(2, "João Santos", 1200.0, 12L, 8L);
        RankingDTO terceiro = new RankingDTO(3, "Pedro Costa", 800.0, 10L, 10L);

        rankingMock.add(primeiro);
        rankingMock.add(segundo);
        rankingMock.add(terceiro);

        when(partidaService.getRanking()).thenReturn(rankingMock);


        String viewName = rankingController.ranking(modelMap, authentication);


        Assertions.assertEquals("ranking", viewName);
        Assertions.assertTrue(modelMap.containsAttribute("lista"));

        List<RankingDTO> lista = (List<RankingDTO>) modelMap.get("lista");
        Assertions.assertEquals(3, lista.size());
        Assertions.assertEquals("Maria Silva", lista.get(0).getNome());
        Assertions.assertEquals(1500.0, lista.get(0).getBonusTotal());


    }
    @Test
    void deveExibirRankingVazioQuandoNaoHaPartidas() {

        List<RankingDTO> rankingVazio = new ArrayList<>();
        when(partidaService.getRanking()).thenReturn(rankingVazio);


        String viewName = rankingController.ranking(modelMap, authentication);


        Assertions.assertEquals("ranking", viewName);
        Assertions.assertTrue(modelMap.containsAttribute("lista"));

        List<RankingDTO> lista = (List<RankingDTO>) modelMap.get("lista");
        Assertions.assertEquals(0, lista.size());
        Assertions.assertNotNull(lista);


    }

    @Test
    void deveCarregarRankingComMultiplosUsuarios() {

        for (int i = 1; i <= 10; i++) {
            RankingDTO ranking = new RankingDTO(
                    i,
                    "Usuario " + i,
                    1000.0 - (i * 50),
                    10L - i,
                    i * 2L
            );
            rankingMock.add(ranking);
        }

        when(partidaService.getRanking()).thenReturn(rankingMock);


        String viewName = rankingController.ranking(modelMap, authentication);


        Assertions.assertEquals("ranking", viewName);

        List<RankingDTO> lista = (List<RankingDTO>) modelMap.get("lista");
        Assertions.assertEquals(10, lista.size());


        Assertions.assertEquals("Usuario 1", lista.get(0).getNome());
        Assertions.assertEquals(950.0, lista.get(0).getBonusTotal());
        Assertions.assertEquals("Usuario 10", lista.get(9).getNome());
        Assertions.assertEquals(500.0, lista.get(9).getBonusTotal());


    }
    @Test
    void deveRetornarViewCorreta() {

        when(partidaService.getRanking()).thenReturn(rankingMock);

        String viewName = rankingController.ranking(modelMap, authentication);


        Assertions.assertEquals("ranking", viewName);
        Assertions.assertNotEquals("home", viewName);
        Assertions.assertNotEquals("competicao", viewName);
    }

    @Test
    void deveAdicionarListaAoModel() {

        RankingDTO usuario = new RankingDTO(1, "Teste", 500.0, 5L, 5L);
        rankingMock.add(usuario);

        when(partidaService.getRanking()).thenReturn(rankingMock);


        rankingController.ranking(modelMap, authentication);


        Assertions.assertTrue(modelMap.containsAttribute("lista"));
        Assertions.assertFalse(modelMap.containsAttribute("ranking"));
        Assertions.assertFalse(modelMap.containsAttribute("usuarios"));

    }
    @Test
    void deveExibirRankingComUsuarioUnico() {

        RankingDTO unico = new RankingDTO(1, "Usuario Solitario", 2000.0, 20L, 0L);
        rankingMock.add(unico);

        when(partidaService.getRanking()).thenReturn(rankingMock);


        String viewName = rankingController.ranking(modelMap, authentication);


        Assertions.assertEquals("ranking", viewName);

        List<RankingDTO> lista = (List<RankingDTO>) modelMap.get("lista");
        Assertions.assertEquals(1, lista.size());
        Assertions.assertEquals("Usuario Solitario", lista.get(0).getNome());
        Assertions.assertEquals(2000.0, lista.get(0).getBonusTotal());
        Assertions.assertEquals(20L, lista.get(0).getCompeticoes());

    }

    @Test
    void deveExibirRankingComDiferentesPontuacoes() {

        RankingDTO perfeito = new RankingDTO(1, "Perfeito", 5000.0, 50L, 0L);
        RankingDTO medio = new RankingDTO(2, "Medio", 1000.0, 15L, 15L);
        RankingDTO iniciante = new RankingDTO(3, "Iniciante", 100.0, 5L, 25L);

        rankingMock.add(perfeito);
        rankingMock.add(medio);
        rankingMock.add(iniciante);

        when(partidaService.getRanking()).thenReturn(rankingMock);


        String viewName = rankingController.ranking(modelMap, authentication);


        List<RankingDTO> lista = (List<RankingDTO>) modelMap.get("lista");


        Assertions.assertEquals(3, lista.size());
        Assertions.assertEquals(5000.0, lista.get(0).getBonusTotal());
        Assertions.assertEquals(1000.0, lista.get(1).getBonusTotal());
        Assertions.assertEquals(100.0, lista.get(2).getBonusTotal());
    }

}