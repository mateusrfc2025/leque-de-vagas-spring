package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PessoaService {

    private final PessoaRepository repositorio;
    private final CandidaturaRepository candidaturas;

    public PessoaService(PessoaRepository repositorio, CandidaturaRepository candidaturas) {
        this.repositorio = repositorio;
        this.candidaturas = candidaturas;
    }

    public List<PessoaResposta> listar() {
        return repositorio.findAll().stream().map(this::paraResposta).toList();
    }

    public Optional<PessoaResposta> buscarPorId(Long id) {
        return repositorio.findById(id).map(this::paraResposta);
    }

    public PessoaResposta criar(PessoaEntrada entrada) {
        Pessoa nova = new Pessoa(
                entrada.nome(), entrada.email(), entrada.area(), entrada.senioridade());
        return paraResposta(repositorio.save(nova));
    }

    public Optional<PessoaResposta> trocar(Long id, PessoaEntrada nova) {
        return repositorio.findById(id).map(p -> {
            p.trocarDados(nova.nome(), nova.email(), nova.area(), nova.senioridade());
            return paraResposta(repositorio.save(p));
        });
    }

    // aula 08 · frente 3: apaga as candidaturas e a pessoa JUNTAS, numa transação.
    // Se o delete da pessoa falhar, as candidaturas voltam (rollback).
    @Transactional
    public boolean apagar(Long id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        candidaturas.apagarTodasDaPessoa(id);
        repositorio.deleteById(id);
        return true;
    }

    private PessoaResposta paraResposta(Pessoa p) {
        return new PessoaResposta(p.id(), p.nome(), p.email(), p.area(), p.senioridade());
    }
}