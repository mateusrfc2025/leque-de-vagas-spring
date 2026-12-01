package br.edu.faculdade.vagas;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController //indica que essa classe recebe requisições da API e devolve respostas, geralmente em formato JSON.
@RequestMapping("/empresas")//define o caminho principal das rotas dessa classe.
public class EmpresaController {

    private final EmpresaService servico;//Essa linha cria um atributo chamado servico, que permite ao Controller utilizar as funções do EmpresaService.

    public EmpresaController(EmpresaService servico) {
        this.servico = servico;
    }

    @GetMapping//Lista todas as empresas. Com ?nome=aur, filtra pelo nome (aula 08).
    public List<EmpresaResposta> listar(@RequestParam(required = false) String nome) {
        return servico.listar(nome);
    }

    @GetMapping("/{slug}")//Esse metodo busca uma empresa pelo slug. Se encontrar, retorna os dados dela; caso contrario, retorna um erro informando que ela nao foi encontrada
    public ResponseEntity<EmpresaResposta> porSlug(@PathVariable String slug) {
        return servico.buscarPorSlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{slug}/vagas")//aula 07: vagas da empresa. 404 se a empresa não existe; [] se não tem vagas.
    public ResponseEntity<List<VagaResposta>> vagasDa(@PathVariable String slug) {
        return servico.vagasDa(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping//Esse metodo recebe os dados de uma nova empresa, valida essas informações, solicita a criação ao serviço e retorna os dados da empresa cadastrada
    public ResponseEntity<EmpresaResposta> criar(@Valid @RequestBody EmpresaEntrada nova) {
        EmpresaResposta salva = servico.criar(nova);
        URI onde = URI.create("/empresas/" + salva.slug());
        return ResponseEntity.created(onde).body(salva);
    }

    @DeleteMapping("/{slug}")//Apaga a empresa pelo slug: 204, 404 se não existe, 409 se ainda tem vagas.
    public ResponseEntity<Void> apagar(@PathVariable String slug) {
        return servico.apagar(slug)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}