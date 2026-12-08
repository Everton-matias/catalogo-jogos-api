package br.com.catalogo.jogos.jogo;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JogoService {

    private final JogoRepository repository;

    public JogoService(JogoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public JogoResposta cadastrar(JogoEntrada entrada) {
        Jogo jogo = new Jogo(entrada.titulo().strip(), entrada.plataforma().strip(),
                entrada.genero().strip(), entrada.anoLancamento());
        return JogoResposta.de(repository.save(jogo));
    }

    @Transactional(readOnly = true)
    public List<JogoResposta> listar() {
        return repository.findAll(Sort.by("id")).stream().map(JogoResposta::de).toList();
    }

    @Transactional(readOnly = true)
    public JogoResposta buscar(long id) {
        return JogoResposta.de(buscarEntidade(id));
    }

    @Transactional
    public JogoResposta atualizar(long id, JogoEntrada entrada) {
        Jogo jogo = buscarEntidade(id);
        jogo.atualizar(entrada.titulo().strip(), entrada.plataforma().strip(),
                entrada.genero().strip(), entrada.anoLancamento());
        return JogoResposta.de(jogo);
    }

    @Transactional
    public void excluir(long id) {
        repository.delete(buscarEntidade(id));
    }

    private Jogo buscarEntidade(long id) {
        return repository.findById(id).orElseThrow(() -> new JogoNaoEncontradoException(id));
    }
}
