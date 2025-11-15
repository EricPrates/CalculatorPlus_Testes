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
}