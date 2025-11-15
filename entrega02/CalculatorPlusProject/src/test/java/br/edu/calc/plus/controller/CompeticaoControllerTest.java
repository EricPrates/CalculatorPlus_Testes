package br.edu.calc.plus.controller;

import br.edu.calc.plus.domain.EOperator;
import br.edu.calc.plus.domain.Jogo;
import br.edu.calc.plus.domain.Partida;
import br.edu.calc.plus.domain.Usuario;
import br.edu.calc.plus.domain.dto.JogoListDTO;
import br.edu.calc.plus.service.JogoService;
import br.edu.calc.plus.service.PartidaService;
import br.edu.calc.plus.util.LogadoUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompeticaoControllerTest {

    @Mock
    private JogoService jogoService;

    @Mock
    private PartidaService partidaService;

    @Mock
    private LogadoUtil logadoUtil;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CompeticaoController competicaoController;

    private ModelMap modelMap;
    private RedirectAttributes redirectAttributes;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        modelMap = new ModelMap();
        redirectAttributes = new RedirectAttributesModelMap();
        session = new MockHttpSession();
    }

    @Test
    void deveListarPartidasDoUsuario() {

        List<JogoListDTO> listaPartidas = new ArrayList<>();
        listaPartidas.add(new JogoListDTO(1, LocalDateTime.now(), 100.0, 8, 2, 120L));
        listaPartidas.add(new JogoListDTO(2, LocalDateTime.now(), 150.0, 10, 0, 90L));

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);
        when(partidaService.getMeusJogos(1)).thenReturn(listaPartidas);


        String viewName = competicaoController.meusJogos(modelMap, authentication);


        Assertions.assertEquals("minhasCompeticoes", viewName);
        Assertions.assertTrue(modelMap.containsAttribute("lista"));
        Assertions.assertEquals(listaPartidas, modelMap.get("lista"));
        Assertions.assertEquals(2, listaPartidas.size());

    }
    @Test
    void deveExibirDetalhesDaPartida() throws Exception {

        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("Teste User");

        List<Jogo> jogos = new ArrayList<>();
        jogos.add(new Jogo(1, 10, 5, EOperator.soma, 15, 15, 0.5));
        jogos.add(new Jogo(2, 20, 10, EOperator.subtracao, 10, 10, 0.2));

        Partida partida = new Partida();
        partida.setId(1);
        partida.setUsuario(usuario);
        partida.setData(LocalDateTime.now());
        partida.setBonificacao(100.0);
        partida.setJogoList(jogos);
        partida.setTempo(120L);

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);
        when(partidaService.getPartida(1, 1)).thenReturn(partida);


        String viewName = competicaoController.detalhePartida(1, modelMap, authentication, redirectAttributes);


        Assertions.assertEquals("detalheJogo", viewName);
        Assertions.assertTrue(modelMap.containsAttribute("partida"));
        Assertions.assertEquals(partida, modelMap.get("partida"));
        Assertions.assertEquals(1, partida.getId());
        Assertions.assertEquals(2, partida.getJogoList().size());


    }
    @Test
    void deveRedirecionarQuandoPartidaNaoEncontrada() throws Exception {

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);
        when(partidaService.getPartida(999, 1)).thenThrow(new Exception("partida não encontrada"));


        String viewName = competicaoController.detalhePartida(999, modelMap, authentication, redirectAttributes);


        Assertions.assertEquals("redirect:/competicao", viewName);
        Assertions.assertFalse(modelMap.containsAttribute("partida"));
        Assertions.assertTrue(redirectAttributes.getFlashAttributes().containsKey("error"));


        verify(logadoUtil).getIdUserLogado(authentication);
        verify(partidaService).getPartida(999, 1);
    }
    @Test
    void deveIniciarNovaPartidaQuandoUsuarioNaoCompetiuHoje() throws Exception {

        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("Teste User");

        List<Jogo> jogos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            jogos.add(new Jogo(i + 1, 10, 5, EOperator.soma, 15, -1111, 0.5));
        }

        Partida partida = new Partida();
        partida.setId(1);
        partida.setUsuario(usuario);
        partida.setData(LocalDateTime.now());
        partida.setBonificacao(0.0);
        partida.setJogoList(jogos);

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);
        when(partidaService.userJaCompetiuHoje(1)).thenReturn(false);
        when(partidaService.iniciarPartida(1)).thenReturn(partida);


        String viewName = competicaoController.novoJogo(modelMap, authentication, redirectAttributes, session);


        Assertions.assertEquals("jogar", viewName);
        Assertions.assertTrue(modelMap.containsAttribute("idPartida"));
        Assertions.assertTrue(modelMap.containsAttribute("jogo"));
        Assertions.assertTrue(modelMap.containsAttribute("pergunta"));
        Assertions.assertEquals(1, modelMap.get("idPartida"));
        Assertions.assertEquals(1, modelMap.get("pergunta"));
        Assertions.assertEquals(jogos.get(0), modelMap.get("jogo"));
        Assertions.assertNotNull(session.getAttribute("tempoInicio"));


        verify(logadoUtil).getIdUserLogado(authentication);
        verify(partidaService).userJaCompetiuHoje(1);
        verify(partidaService).iniciarPartida(1);
    }   @Test
    void deveImpedirNovaPartidaQuandoUsuarioJaCompetiuHoje() throws Exception {

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);
        when(partidaService.userJaCompetiuHoje(1)).thenReturn(true);


        String viewName = competicaoController.novoJogo(modelMap, authentication, redirectAttributes, session);


        Assertions.assertEquals("redirect:/competicao", viewName);
        Assertions.assertFalse(modelMap.containsAttribute("idPartida"));
        Assertions.assertFalse(modelMap.containsAttribute("jogo"));
        Assertions.assertFalse(modelMap.containsAttribute("pergunta"));
        Assertions.assertTrue(redirectAttributes.getFlashAttributes().containsKey("success"));
        Assertions.assertEquals("Já Participou da competição hoje!!! Aguarde até amanhã",
                redirectAttributes.getFlashAttributes().get("success"));

    }
    @Test
    void deveSalvarRespostaEAvancarParaProximaPergunta() throws Exception {

        Usuario usuario = new Usuario();
        usuario.setId(1);

        List<Jogo> jogos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            jogos.add(new Jogo(i + 1, 10, 5, EOperator.soma, 15, -1111, 0.5));
        }

        Partida partida = new Partida();
        partida.setId(1);
        partida.setUsuario(usuario);
        partida.setJogoList(jogos);

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);
        when(partidaService.savePartida(1, 1, 1, 1, 15.0)).thenReturn(partida);


        String viewName = competicaoController.nextJogo(
                "15.0",
                "1",
                "1",
                "1",
                modelMap, authentication, redirectAttributes, session
        );


        Assertions.assertEquals("jogar", viewName);
        Assertions.assertTrue(modelMap.containsAttribute("idPartida"));
        Assertions.assertTrue(modelMap.containsAttribute("jogo"));
        Assertions.assertTrue(modelMap.containsAttribute("pergunta"));
        Assertions.assertEquals(1, modelMap.get("idPartida"));
        Assertions.assertEquals(2, modelMap.get("pergunta"));
        Assertions.assertEquals(jogos.get(1), modelMap.get("jogo"));


    }

    @Test
    void deveFinalizarPartidaNaDecimaPergunta() throws Exception {

        LocalDateTime tempoInicio = LocalDateTime.now().minusSeconds(120);
        session.setAttribute("tempoInicio", tempoInicio);

        Usuario usuario = new Usuario();
        usuario.setId(1);

        List<Jogo> jogos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            jogos.add(new Jogo(i + 1, 10, 5, EOperator.soma, 15, 15, 0.5));
        }

        Partida partida = new Partida();
        partida.setId(1);
        partida.setUsuario(usuario);
        partida.setJogoList(jogos);
        partida.setTempo(120L);

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);
        when(partidaService.savePartida(1, 1, 10, 10, 15.0)).thenReturn(partida);
        when(partidaService.FinalizaPartida(eq(1), eq(1), any(LocalDateTime.class))).thenReturn(partida);


        String viewName = competicaoController.nextJogo(
                "15.0",
                "1",
                "10",
                "10",
                modelMap, authentication, redirectAttributes, session
        );


        Assertions.assertEquals("redirect:/competicao/1/detalhe", viewName);
        Assertions.assertTrue(redirectAttributes.getFlashAttributes().containsKey("success"));
        Assertions.assertEquals("Fim da participação por hoje, Até amanhã",
                redirectAttributes.getFlashAttributes().get("success"));



    }
    @Test
    void deveValidarParametrosDeEntrada() {

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);


        String viewName = competicaoController.nextJogo(
                "15.0",
                "1",
                "1",
                "15",
                modelMap, authentication, redirectAttributes, session
        );


        Assertions.assertEquals("redirect:/competicao", viewName);
        Assertions.assertTrue(redirectAttributes.getFlashAttributes().containsKey("error"));


    }

    @Test
    void deveRedirecionarQuandoErroAoSalvarResposta() throws Exception {

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);
        when(partidaService.savePartida(1, 1, 1, 1, 15.0))
                .thenThrow(new Exception("Erro ao salvar a resposta"));


        String viewName = competicaoController.nextJogo(
                "15.0",
                "1",
                "1",
                "1",
                modelMap, authentication, redirectAttributes, session
        );


        Assertions.assertEquals("redirect:/competicao", viewName);
        Assertions.assertTrue(redirectAttributes.getFlashAttributes().containsKey("error"));
        String errorMessage = (String) redirectAttributes.getFlashAttributes().get("error");
        Assertions.assertTrue(errorMessage.contains("Erro ao salvar a resposta"));


    }
    @Test
    void deveValidarParametrosNumericos() {

        when(logadoUtil.getIdUserLogado(authentication)).thenReturn(1);


        String viewName = competicaoController.nextJogo(
                "abc",
                "1",
                "1",
                "1",
                modelMap, authentication, redirectAttributes, session
        );


        Assertions.assertEquals("redirect:/competicao", viewName);
        Assertions.assertTrue(redirectAttributes.getFlashAttributes().containsKey("error"));


    }


}
