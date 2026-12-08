package br.com.catalogo.jogos.jogo;

public class JogoNaoEncontradoException extends RuntimeException {

    public JogoNaoEncontradoException(long id) {
        super("Jogo de ID " + id + " não encontrado.");
    }
}
