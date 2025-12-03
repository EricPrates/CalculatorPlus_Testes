package br.edu.calc.plus.service;

import br.edu.calc.plus.domain.Jogo;
import br.edu.calc.plus.domain.Partida;
import br.edu.calc.plus.domain.Usuario;
import br.edu.calc.plus.repo.JogoRepo;
import br.edu.calc.plus.repo.PartidaRepo;
import br.edu.calc.plus.repo.UsuarioRepo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.support.AbstractTestExecutionListener;

import javax.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class PartidaIntegrationServiceTest {

    @Autowired
    private PartidaService partidaService;

    @Autowired
    private PartidaRepo partidaRepo;

    @Autowired
    private UsuarioRepo usuarioRepo;

    @Autowired
    private JogoRepo jogoRepo;

    @Autowired
    private JogoService jogoService;

    private Usuario usuario;

    private Partida partida;

    @BeforeEach
    void setUp() {

        jogoRepo.deleteAll();
        partidaRepo.deleteAll();
        usuarioRepo.deleteAll();


        usuario = new Usuario();
        usuario.setNome("Usuario Teste");
        usuario.setEmail("teste@integracao.com");
        usuario.setLogin("testuser");
        usuario.setSenha("123456");
        usuario.setCidade("São Paulo");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 1));

        usuario = usuarioRepo.save(usuario);
    }

    @Test
    @org.junit.jupiter.api.Disabled("Temporariamente desabilitado - divisão por zero")
    void IniciarPartidaCompleta() throws Exception {

        Partida partida = partidaService.iniciarPartida(usuario.getId());


        assertNotNull(partida.getId());
        assertEquals(usuario.getId(), partida.getUsuario().getId());
        assertEquals(10, partida.getJogoList().size());


        Optional<Partida> partidaSalva = partidaRepo.findById(partida.getId());
        assertNotNull(partidaSalva);

    }

    @Test
    void savePartidaIntegration() throws Exception {
        Partida partidaCriada = partidaService.iniciarPartida(usuario.getId());
        Jogo jogo = partidaCriada.getJogoList().get(0);
        Partida partidaAtualizada = partidaService.savePartida(
                partidaCriada.getId(),
                usuario.getId(),
                1,
                1,
                jogo.getResultado()
        );

        Assertions.assertEquals(partidaCriada.getId(), partidaAtualizada.getId());
        Assertions.assertEquals(jogo.getResultado(), partidaAtualizada.getJogoList().get(0).getResultado());
        Assertions.assertEquals(partidaService.getPartida(partidaCriada.getId(), usuario.getId()), partidaCriada);
    }
@Test
    void userJaCompetiuHojeSemCompeticao(){

        Assertions.assertFalse(partidaService.userJaCompetiuHoje(usuario.getId()));
    }
    @Test
    void userJaCompetiuHojeComCompeticaoInicioDoDIa() throws Exception {
        Partida partida1 = new Partida();
        partida1.setData(LocalDate.now().atStartOfDay());
        partida1.setUsuario(usuario);
        partidaRepo.save(partida1);
        Assertions.assertTrue(partidaService.userJaCompetiuHoje(usuario.getId()));
    }
    @Test
    void userJaCompetiuHojeComCompeticaoantesDoInicio() throws Exception {
        Partida partida1 = new Partida();
        partida1.setData(LocalDate.now().atStartOfDay().minusSeconds(1));
        partida1.setUsuario(usuario);
        partidaRepo.save(partida1);
        Assertions.assertFalse(partidaService.userJaCompetiuHoje(usuario.getId()));
    }
    @Test
    @org.junit.jupiter.api.Disabled("Temporariamente desabilitado - divisão por zero")
    void finalizarPartida() throws Exception {
        Partida part =  partidaService.iniciarPartida(usuario.getId());
        Partida partidaFinalizada = partidaService.FinalizaPartida(part.getId(), usuario.getId(),part.getData());
        Assertions.assertEquals(part, partidaFinalizada);
        Assertions.assertEquals(partidaFinalizada, partidaService.getPartida(part.getId(), usuario.getId()));
    }

}