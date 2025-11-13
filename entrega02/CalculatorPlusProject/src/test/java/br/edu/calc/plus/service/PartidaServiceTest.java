package br.edu.calc.plus.service;

import br.edu.calc.plus.domain.EOperator;
import br.edu.calc.plus.domain.Jogo;
import br.edu.calc.plus.domain.Partida;
import br.edu.calc.plus.domain.Usuario;
import br.edu.calc.plus.domain.dto.JogoListDTO;
import br.edu.calc.plus.repo.JogoRepo;
import br.edu.calc.plus.repo.PartidaRepo;
import br.edu.calc.plus.repo.UsuarioRepo;
import org.junit.experimental.theories.suppliers.TestedOn;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.Errors;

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
        Assertions.assertEquals("Cr$ 1.500,75", resp);
    }
    @Test
    void getPremioUsersForNulo(){
        when(pDao.getAllBonus()).thenThrow(new NullPointerException());

        String resultado = partidaService.getPremioUsers();
        Assertions.assertEquals("Cr$ 0,00", resultado);
    }
    @Test
    void testarPremioNegativo(){
        //Método aceita negativo e o converte em positivo na formatação
        when(pDao.getAllBonus()).thenReturn(-500.00);
        String resultado = partidaService.getPremioUsers();
        Assertions.assertEquals("Cr$ 500,00", resultado);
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
  
        verify(pDao).findByUsuarioId(user.getId());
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
    void finalizaPartida() {

    }

    @Test
    void getPartida() {
    }

    @Test
    void getRanking() {
    }
}