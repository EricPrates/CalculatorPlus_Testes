package br.edu.calc.plus.service;

import br.edu.calc.plus.domain.EOperator;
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

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@SpringBootTest
@Transactional
public class JogoIntegrationServiceTest {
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


    private Jogo jg;
    private Jogo jg2;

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

        partida = new Partida();
        partida.setUsuario(usuario);
        partida.setData(LocalDateTime.now());
        partida.setBonificacao(10);
        partida = partidaRepo.save(partida);

    }

    @Test
    void verificarBuscaDeErros(){
        Jogo jg1 = criarJogoComErro(partida);
        Jogo jg2 = criarJogoComErro(partida);
        Jogo jg3 = criarJogoComAcerto(partida);
        jogoRepo.save(jg1);
        jogoRepo.save(jg2);
        jogoRepo.save(jg3);
        String erros = jogoService.getAllErros();
        Assertions.assertEquals("2", erros);
        Assertions.assertEquals(1, jogoService.getAllAcertos());


    }
    private Jogo criarJogoComErro(Partida partida) {
        Jogo jogo = new Jogo();
        jogo.setPartida(partida);
        jogo.setValor1(10);
        jogo.setValor2(5);
        jogo.setResposta(15);
        jogo.setResultado(10);
        jogo.setOperador(EOperator.soma);
        return jogo;
    }
    private Jogo criarJogoComAcerto(Partida partida){
        Jogo jogo = new Jogo();
        jogo.setPartida(partida);
        jogo.setValor1(10);
        jogo.setValor2(5);
        jogo.setResposta(15);
        jogo.setResultado(15);
        jogo.setOperador(EOperator.soma);
        return jogo;
    }
}
