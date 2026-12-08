package br.com.catalogo.jogos.jogo;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JogoController.class)
class JogoControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private JogoService service;

    @Test
    void cadastroRetorna201ComLocation() throws Exception {
        JogoEntrada entrada = new JogoEntrada("Celeste", "PC", "Plataforma", 2018);
        when(service.cadastrar(entrada)).thenReturn(new JogoResposta(7L, "Celeste", "PC", "Plataforma", 2018));

        mvc.perform(post("/jogos").contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"Celeste","plataforma":"PC","genero":"Plataforma","anoLancamento":2018}
                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/jogos/7"))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void cadastroInvalidoRetorna400() throws Exception {
        mvc.perform(post("/jogos").contentType(MediaType.APPLICATION_JSON).content("""
                {"titulo":"","plataforma":"PC","genero":"Plataforma","anoLancamento":2018}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0]").value("titulo"));
        verifyNoInteractions(service);
    }

    @Test
    void jsonMalformadoRetorna400SemExporConteudo() throws Exception {
        mvc.perform(post("/jogos").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Envie um corpo JSON válido."));
        verifyNoInteractions(service);
    }

    @Test
    void listagemRetorna200ComJson() throws Exception {
        when(service.listar()).thenReturn(List.of(new JogoResposta(7L, "Celeste", "PC", "Plataforma", 2018)));

        mvc.perform(get("/jogos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Celeste"));
    }

    @Test
    void buscaInexistenteRetorna404ComDetalhe() throws Exception {
        when(service.buscar(99L)).thenThrow(new JogoNaoEncontradoException(99L));

        mvc.perform(get("/jogos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Jogo de ID 99 não encontrado."));
    }

    @Test
    void exclusaoRetorna204() throws Exception {
        mvc.perform(delete("/jogos/7")).andExpect(status().isNoContent());
        verify(service).excluir(7L);
    }
}
