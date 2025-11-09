package br.edu.calc.plus.service;

import br.edu.calc.plus.repo.UsuarioRepo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepo uDao;
    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void ContarUsuarios(){
        when(uDao.count()).thenReturn(5L);
        long resposta = usuarioService.getCountUsers();
        Assertions.assertEquals(resposta, uDao.count());

    }
}