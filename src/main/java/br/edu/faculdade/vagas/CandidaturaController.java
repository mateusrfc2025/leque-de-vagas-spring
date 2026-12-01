package br.edu.faculdade.vagas;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pessoas/{pessoaId}/candidaturas")
public class CandidaturaController {

    private final CandidaturaService servico;

    public CandidaturaController(CandidaturaService servico) {
        this.servico = servico;
    }

    // 200 com a lista, ou 404 se a pessoa não existe
    @GetMapping
    public ResponseEntity<List<CandidaturaResposta>> listar(@PathVariable Long pessoaId) {
        return servico.listarDa(pessoaId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 201 com Location; 404 se a pessoa não existe; 400 se a vaga não existe; 409 se repetida
    @PostMapping
    public ResponseEntity<CandidaturaResposta> candidatar(@PathVariable Long pessoaId,
                                                          @Valid @RequestBody CandidaturaEntrada entrada) {
        return servico.candidatar(pessoaId, entrada)
                .map(c -> ResponseEntity
                        .created(URI.create("/pessoas/" + pessoaId + "/candidaturas/" + c.id()))
                        .body(c))
                .orElse(ResponseEntity.notFound().build());
    }

    // aula 08: lote numa transação. 201 sem Location (são vários recursos).
    @PostMapping("/lote")
    public ResponseEntity<List<CandidaturaResposta>> candidatarEmLote(@PathVariable Long pessoaId,
                                                                      @Valid @RequestBody LoteDeCandidaturas lote) {
        return servico.candidatarEmLote(pessoaId, lote)
                .map(lista -> ResponseEntity.status(HttpStatus.CREATED).body(lista))
                .orElse(ResponseEntity.notFound().build());
    }

    // 204, ou 404 se não existe ou não é desta pessoa
    @DeleteMapping("/{candidaturaId}")
    public ResponseEntity<Void> desistir(@PathVariable Long pessoaId, @PathVariable Long candidaturaId) {
        return servico.desistir(pessoaId, candidaturaId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}