package br.com.catalogo.jogos.jogo;

public record JogoResposta(Long id, String titulo, String plataforma, String genero, int anoLancamento) {

    static JogoResposta de(Jogo jogo) {
        return new JogoResposta(jogo.getId(), jogo.getTitulo(), jogo.getPlataforma(),
                jogo.getGenero(), jogo.getAnoLancamento());
    }
}
