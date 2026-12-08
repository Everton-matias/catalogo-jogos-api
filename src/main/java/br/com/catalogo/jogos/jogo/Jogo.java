package br.com.catalogo.jogos.jogo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "jogos")
public class Jogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 60)
    private String plataforma;

    @Column(nullable = false, length = 60)
    private String genero;

    @Column(nullable = false)
    private int anoLancamento;

    protected Jogo() {
    }

    public Jogo(String titulo, String plataforma, String genero, int anoLancamento) {
        atualizar(titulo, plataforma, genero, anoLancamento);
    }

    void atualizar(String titulo, String plataforma, String genero, int anoLancamento) {
        this.titulo = titulo;
        this.plataforma = plataforma;
        this.genero = genero;
        this.anoLancamento = anoLancamento;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public String getGenero() {
        return genero;
    }

    public int getAnoLancamento() {
        return anoLancamento;
    }
}
