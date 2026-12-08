package br.com.catalogo.jogos.jogo;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JogoServiceTest {

    @Mock
    private JogoRepository repository;

    @InjectMocks
    private JogoService service;

    @Test
    void cadastraJogoValido() {
        // Arrange: prepara os dados e simula o retorno do Repository.
        JogoEntrada entrada = new JogoEntrada("  Hollow Knight  ", "PC", "Aventura", 2017);
        Jogo jogoSalvo = new Jogo("Hollow Knight", "PC", "Aventura", 2017);
        when(repository.save(any(Jogo.class))).thenReturn(jogoSalvo);

        // Act: chama o Service real com o Repository simulado.
        JogoResposta resposta = service.cadastrar(entrada);

        // Assert: confere a resposta e os dados enviados ao Repository.
        assertEquals("Hollow Knight", resposta.titulo());
        assertEquals(2017, resposta.anoLancamento());
        ArgumentCaptor<Jogo> captor = ArgumentCaptor.forClass(Jogo.class);
        verify(repository).save(captor.capture());
        assertEquals("Hollow Knight", captor.getValue().getTitulo());
        assertEquals("PC", captor.getValue().getPlataforma());
    }

    @Test
    void buscaJogoExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Jogo("Celeste", "PC", "Plataforma", 2018)));

        JogoResposta jogo = service.buscar(1L);

        assertEquals("Celeste", jogo.titulo());
        assertEquals("Plataforma", jogo.genero());
        verify(repository).findById(1L);
    }

    @Test
    void listaJogosOrdenadosPorIdentificador() {
        Sort ordenacao = Sort.by("id");
        when(repository.findAll(ordenacao)).thenReturn(List.of(new Jogo("Celeste", "PC", "Plataforma", 2018)));

        List<JogoResposta> jogos = service.listar();

        assertEquals(1, jogos.size());
        assertEquals("Celeste", jogos.getFirst().titulo());
        verify(repository).findAll(ordenacao);
    }

    @Test
    void atualizaJogoExistente() {
        Jogo jogo = new Jogo("Celeste", "PC", "Plataforma", 2018);
        when(repository.findById(1L)).thenReturn(Optional.of(jogo));

        JogoResposta atualizado = service.atualizar(1L, new JogoEntrada("Celeste", "Switch", "Plataforma", 2018));

        assertEquals("Switch", atualizado.plataforma());
        assertEquals("Switch", jogo.getPlataforma());
    }

    @Test
    void excluiJogoExistente() {
        Jogo jogo = new Jogo("Celeste", "PC", "Plataforma", 2018);
        when(repository.findById(1L)).thenReturn(Optional.of(jogo));

        service.excluir(1L);

        verify(repository).delete(jogo);
    }

    @Test
    void falhaAoBuscarJogoInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        JogoNaoEncontradoException erro = assertThrows(JogoNaoEncontradoException.class, () -> service.buscar(99L));

        assertEquals("Jogo de ID 99 não encontrado.", erro.getMessage());
    }

    @Test
    void falhaAoAtualizarJogoInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        JogoEntrada entrada = new JogoEntrada("Celeste", "PC", "Plataforma", 2018);

        assertThrows(JogoNaoEncontradoException.class, () -> service.atualizar(99L, entrada));
        verify(repository, never()).save(any(Jogo.class));
    }

    @Test
    void falhaAoExcluirJogoInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(JogoNaoEncontradoException.class, () -> service.excluir(99L));
        verify(repository, never()).delete(any(Jogo.class));
    }
}
