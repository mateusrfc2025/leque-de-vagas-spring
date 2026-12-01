package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CandidaturaService {

    private final CandidaturaRepository repositorio;
    private final PessoaRepository pessoas;
    private final VagaRepository vagas;

    public CandidaturaService(CandidaturaRepository repositorio,
                              PessoaRepository pessoas,
                              VagaRepository vagas) {
        this.repositorio = repositorio;
        this.pessoas = pessoas;
        this.vagas = vagas;
    }

    // vazio = a pessoa não existe (404)
    @Transactional(readOnly = true)
    public Optional<List<CandidaturaResposta>> listarDa(Long pessoaId) {
        if (!pessoas.existsById(pessoaId)) {
            return Optional.empty();
        }
        return Optional.of(repositorio.findByPessoaIdOrderByCriadaEm(pessoaId).stream()
                .map(CandidaturaResposta::de)
                .toList());
    }

    // vazio = pessoa não existe (404); vaga não existe = 400 em "vagaId";
    // candidatura repetida = a restrição única do banco recusa e vira 409.
    @Transactional
    public Optional<CandidaturaResposta> candidatar(Long pessoaId, CandidaturaEntrada entrada) {
        Optional<Pessoa> pessoa = pessoas.findById(pessoaId);
        if (pessoa.isEmpty()) {
            return Optional.empty();
        }
        Vaga vaga = vagaDo(entrada.vagaId(), "vagaId");
        Candidatura salva = repositorio.save(new Candidatura(pessoa.get(), vaga));
        return Optional.of(CandidaturaResposta.de(salva));
    }

    // aula 08: tudo ou nada. Se uma vaga do lote não existir, as anteriores são desfeitas
    // (rollback), porque o método inteiro é uma transação só.
    @Transactional
    public Optional<List<CandidaturaResposta>> candidatarEmLote(Long pessoaId, LoteDeCandidaturas lote) {
        Optional<Pessoa> pessoa = pessoas.findById(pessoaId);
        if (pessoa.isEmpty()) {
            return Optional.empty();
        }
        List<CandidaturaResposta> salvas = new ArrayList<>();
        for (Long vagaId : lote.vagaIds()) {
            Vaga vaga = vagaDo(vagaId, "vagaIds");
            Candidatura salva = repositorio.save(new Candidatura(pessoa.get(), vaga));
            salvas.add(CandidaturaResposta.de(salva));
        }
        return Optional.of(salvas);
    }

    // só apaga se a candidatura for da pessoa da URL; senão false (404)
    @Transactional
    public boolean desistir(Long pessoaId, Long candidaturaId) {
        return repositorio.findByIdAndPessoaId(candidaturaId, pessoaId)
                .map(c -> {
                    repositorio.delete(c);
                    return true;
                })
                .orElse(false);
    }

    private Vaga vagaDo(Long vagaId, String campo) {
        return vagas.findById(vagaId)
                .orElseThrow(() -> new CampoInvalido(campo, "não existe vaga com o id " + vagaId));
    }
}