package br.edu.calc.plus.repo;

import br.edu.calc.plus.domain.Usuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.Optional;

@DataJpaTest
class UsuarioRepoTest {

    @Autowired
    private UsuarioRepo uDao;

    @BeforeEach
    public void antesDeExecutar(){
        Usuario user = new Usuario(null, "Eric", "EricP", "eric@prates",  "123456" , "JF",
                LocalDate.now().minusYears(30));
        uDao.save(user);
    }
    @AfterEach
    public void depoisDeExecutar(){
        uDao.deleteAll();
    }
    @Test
    void testarBuscarUsuárioNome() {
        Optional<Usuario> encontrado = uDao.findByNome("Eric");
        Assertions.assertTrue(encontrado.isPresent());
        Assertions.assertEquals("Eric", encontrado.get().getNome());

    }

    @Test
    void findByLogin() {
        Optional<Usuario> encontrado = uDao.findByLogin("EricP");
        Assertions.assertTrue(encontrado.isPresent());
        Assertions.assertEquals("EricP", encontrado.get().getLogin());
    }


}