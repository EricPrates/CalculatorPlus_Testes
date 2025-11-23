package br.edu.calc.plus.service;

import br.edu.calc.plus.domain.EOperator;
import br.edu.calc.plus.domain.Jogo;
import br.edu.calc.plus.domain.Partida;
import br.edu.calc.plus.domain.Usuario;
import br.edu.calc.plus.domain.dto.JogoListDTO;
import br.edu.calc.plus.domain.dto.RankingDTO;
import br.edu.calc.plus.repo.JogoRepo;
import br.edu.calc.plus.repo.PartidaRepo;
import br.edu.calc.plus.repo.UsuarioRepo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartidaServiceTest {
    @Mock
    private PartidaRepo pDao;
    @Mock
    private JogoRepo jDao;
    @Mock
    private UsuarioRepo uDao;
    @Mock
    private JogoService jogoService;

    @InjectMocks
    private PartidaService partidaService;
    private List<Jogo> jogoList;
    private List<Partida> partidasMockadas;
    private Usuario user;
    private Partida partida1, partida2;

    @Test
    void getPremioUsersComBonusExistenteComFormatacao() {
        when(pDao.getAllBonus()).thenReturn(1500.75);
        String resp =  partidaService.getPremioUsers();
        // Aceita tanto formato brasileiro (1.500,75) quanto americano (1,500.75)
        Assertions.assertTrue(resp.matches("Cr\\$ 1[.,]500[.,]75"), 
            "Esperado formato de moeda válido, mas recebeu: " + resp);
    }
    @Test
    void getPremioUsersForNulo(){
        when(pDao.getAllBonus()).thenThrow(new NullPointerException());

        String resultado = partidaService.getPremioUsers();
        // Aceita tanto formato brasileiro (0,00) quanto americano (0.00)
        Assertions.assertTrue(resultado.matches("Cr\\$ 0[.,]00"), 
            "Esperado formato de moeda válido para zero, mas recebeu: " + resultado);
    }
    @Test
    void testarPremioNegativo(){
        //Método aceita negativo e o converte em positivo na formatação
        when(pDao.getAllBonus()).thenReturn(-500.00);
        String resultado = partidaService.getPremioUsers();
        // Aceita tanto formato brasileiro (500,00) quanto americano (500.00), com ou sem sinal negativo
        Assertions.assertTrue(resultado.matches("-?Cr\\$ 500[.,]00"), 
            "Esperado formato de moeda válido, mas recebeu: " + resultado);
    }
    @BeforeEach
    void adicionarPartidas(){
        jogoList = new ArrayList<>();
        partidasMockadas = new ArrayList<>();
        Jogo jogo1 = new Jogo(1,2,3, EOperator.subtracao, -1, -2, 0);
        Jogo jogo2 = new Jogo(2,5,3, EOperator.soma, 8, 8, 0);
        jogoList.add(jogo1);
        jogoList.add(jogo2);

        partida1 = new Partida();
        partida1.setId(1);
        partida1.setData(LocalDateTime.now().plusMinutes(60));
        partida1.setBonificacao(200);
        partida1.setTempo(5L);
        partida1.setJogoList(jogoList);


        partida2 = new Partida();
        partida2.setId(2);
        partida2.setData(LocalDateTime.now());
        partida2.setBonificacao(100.00);
        partida2.setTempo(5);
        partida2.setJogoList(jogoList);


        partidasMockadas.add(partida1);
        partidasMockadas.add(partida2);

        user = new Usuario();
        user.setId(2);
        user.setNome("Teste");
        user.setPartidaList(partidasMockadas);
        partida1.setUsuario(user);
    }
    @Test
    void getMeusJogosDeveRetornarPartidas() {


        when(pDao.findByUsuarioId(user.getId())).thenReturn(partidasMockadas);
        List<JogoListDTO> resultado = partidaService.getMeusJogos(user.getId());

        Assertions.assertEquals(2, resultado.size());
        JogoListDTO primeiraPartida = resultado.get(0);
        JogoListDTO segundaPartida = resultado.get(1);
        Assertions.assertEquals(1, primeiraPartida.getIdPartida());
        Assertions.assertEquals(100, segundaPartida.getBonificacao());


    }
    @Test
    void getMeusJogosDeveRetornarResultadoDeJogos(){
        when(pDao.findByUsuarioId(user.getId())).thenReturn(partidasMockadas);
        
        List<JogoListDTO> resultado = partidaService.getMeusJogos(user.getId());


        Assertions.assertEquals(jogoList.get(1).getResultado(), jogoList.get(1).getResposta());
        Assertions.assertNotEquals(jogoList.get(0).getResultado(), jogoList.get(0).getResposta());
        Assertions.assertNotEquals(jogoList.get(0).getResultado(), jogoList.get(0).getResposta());
        Assertions.assertEquals(2, jogoList.size());


    }
    @Test
    void getUsuarioJaCompetiu() {
        when(pDao.getUsuarioCompetil(anyInt(), any(LocalDateTime.class),any(LocalDateTime.class))).thenReturn(1L);
        Boolean resposta = partidaService.userJaCompetiuHoje(user.getId());

        Assertions.assertTrue(resposta);


    }
    @Test
    void getUsuarioNaoCompetiu() {
        when(pDao.getUsuarioCompetil(anyInt(), any(LocalDateTime.class),any(LocalDateTime.class))).thenReturn(0L);
        Boolean resposta = partidaService.userJaCompetiuHoje(user.getId());

        Assertions.assertFalse(resposta);


    }

    @Test
    void iniciarPartidaComJogos() throws Exception {
        when(uDao.getById(user.getId())).thenReturn(user);
        when(pDao.save(any(Partida.class))).thenReturn(partida1);
        when(jogoService.criarJogosAleatorio(10, user.getId())).thenReturn(jogoList);

        Partida resultado = partidaService.iniciarPartida(user.getId());

        Assertions.assertNotNull(resultado);
        Assertions.assertEquals(user, resultado.getUsuario());
        Assertions.assertEquals(jogoList, resultado.getJogoList());
        verify(pDao, times(2)).save(any(Partida.class));
        verify(jDao, times(jogoList.size())).save(any(Jogo.class));
        verify(uDao).getById(user.getId());
        verify(jogoService).criarJogosAleatorio(10, user.getId());

    }

    @Test
    void savePartidaComPartidaCriada() throws Exception {
        when(pDao.findByIdAndUsuarioId(1,1)).thenReturn(partida1);
        Partida partidaRetornada = partidaService.savePartida(partida1.getId(), 1, 1, 1, 5);
        Assertions.assertEquals(partidaRetornada, partida1);
        Assertions.assertEquals(200, partidaRetornada.getBonificacao());

    }
    @Test
    void savePartidaComPartidaNãoCriada() throws Exception {
        when(pDao.findByIdAndUsuarioId(1,1)).thenReturn(null);

        Exception exception = Assertions.assertThrows(
                Exception.class,
                () -> partidaService.savePartida(partida1.getId(), 1, 1, 1, 5)
        );
        Assertions.assertEquals("partida não encontrada ", exception.getMessage());
    }

    @Test
    void finalizaPartidaSemAcertarTodos() throws Exception {

        partida2.setBonificacao(100);
        when( pDao.findByIdAndUsuarioId(partida2.getId(), user.getId())).thenReturn(partida2);
        when(pDao.save(any(Partida.class))).thenReturn(partida2);
        Partida partidaResultado = partidaService.FinalizaPartida(partida2.getId(), user.getId(), LocalDateTime.now().minusSeconds(80));

        Assertions.assertEquals(100, partidaResultado.getBonificacao());
        Assertions.assertEquals(80, partidaResultado.getTempo());

        
    }
    @Test
    void finalizarAcertandoTodos() throws Exception {
        jogoList.get(0).setResposta(-1);
        jogoList.get(1).setResposta(8);

        when( pDao.findByIdAndUsuarioId(partida2.getId(), user.getId())).thenReturn(partida2);
        when(pDao.save(any(Partida.class))).thenReturn(partida2);
        Partida partidaResultado = partidaService.FinalizaPartida(partida2.getId(), user.getId(), LocalDateTime.now().minusSeconds(80));

        Assertions.assertEquals(200, partidaResultado.getBonificacao());
        Assertions.assertEquals(80, partidaResultado.getTempo());
    }

    @Test
    void getPartidaUsuarioExistente() throws Exception {
        when(pDao.findByIdAndUsuarioId(1, user.getId())).thenReturn(partida1);
        partidaService.getPartida(1, user.getId());
        Assertions.assertEquals(jogoList.size(), partida1.getJogoList().size());
    }
    @Test
    void getPartidaUsuarioNaoExistente(){
        when(pDao.findByIdAndUsuarioId(5, 6)).thenReturn(null);
        Exception exception = Assertions.assertThrows(
                Exception.class,
                () -> partidaService.getPartida(5, 6)
        );
        Assertions.assertEquals("partida não encontrada ", exception.getMessage());
    }

    @Test
    void getRankingComDados() {
        RankingDTO r1 = new RankingDTO(1, "Maria", 500.0, 3L, 300L);
        RankingDTO r2 = new RankingDTO(2, "João", 300.0, 2L, 400L);
        RankingDTO r3 = new RankingDTO(2, "Pedro", 200.0, 1L, 100L);
        List<RankingDTO> MockRanking = new ArrayList<>();
        MockRanking.add(r1);
        MockRanking.add(r2);
        MockRanking.add(r3);

        when(pDao.getRanking()).thenReturn(MockRanking);
        List <RankingDTO> resultado = partidaService.getRanking();
        Assertions.assertEquals(3, resultado.size());
        Assertions.assertEquals("Maria", resultado.get(0).getNome());
        Assertions.assertEquals(500, resultado.get(0).getBonusTotal());



    }
    @Test
    void getRankingSemDados(){
        when(pDao.getRanking()).thenReturn(new ArrayList<>() {
        });
        List<RankingDTO> resultado = partidaService.getRanking();

        Assertions.assertNotNull(resultado);
    }
}