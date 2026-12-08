package br.com.catalogo.jogos.jogo;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/jogos")
public class JogoController {

    private static final Logger log = LoggerFactory.getLogger(JogoController.class);
    private final JogoService service;

    public JogoController(JogoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<JogoResposta> cadastrar(@Valid @RequestBody JogoEntrada entrada) {
        JogoResposta jogo = service.cadastrar(entrada);
        log.info("Jogo cadastrado. id={}", jogo.id());
        return ResponseEntity.created(URI.create("/jogos/" + jogo.id())).body(jogo);
    }

    @GetMapping
    public List<JogoResposta> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public JogoResposta buscar(@PathVariable long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    public JogoResposta atualizar(@PathVariable long id, @Valid @RequestBody JogoEntrada entrada) {
        JogoResposta jogo = service.atualizar(id, entrada);
        log.info("Jogo atualizado. id={}", id);
        return jogo;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable long id) {
        service.excluir(id);
        log.info("Jogo excluído. id={}", id);
        return ResponseEntity.noContent().build();
    }
}
