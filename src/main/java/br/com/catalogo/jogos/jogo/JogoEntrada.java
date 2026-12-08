package br.com.catalogo.jogos.jogo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JogoEntrada(
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 60) String plataforma,
        @NotBlank @Size(max = 60) String genero,
        @NotNull @Min(1950) @Max(2100) Integer anoLancamento
) {
}
