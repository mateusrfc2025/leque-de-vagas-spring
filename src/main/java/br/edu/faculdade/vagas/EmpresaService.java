package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmpresaService {

    private final EmpresaRepository repositorio;
    private final VagaRepository vagas;

    public EmpresaService(EmpresaRepository repositorio, VagaRepository vagas) {
        this.repositorio = repositorio;
        this.vagas = vagas;
    }

    // Aula 08 · frente 2: sem ?nome lista todas; com ?nome faz um like no banco
    public List<EmpresaResposta> listar(String nome) {
        List<Empresa> empresas = (nome == null || nome.isBlank())
                ? repositorio.findAll()
                : repositorio.findByNomeContainingIgnoreCaseOrderByNome(nome.strip());
        return empresas.stream().map(EmpresaResposta::de).toList();
    }

    public Optional<EmpresaResposta> buscarPorSlug(String slug) {
        return repositorio.findBySlug(slug).map(EmpresaResposta::de);
    }

    public EmpresaResposta criar(EmpresaEntrada nova) {
        if (repositorio.findBySlug(nova.slug()).isPresent()) {
            throw new RecursoJaExiste("Empresa " + nova.slug() + " já existe.");
        }
        Empresa salva = repositorio.save(
                new Empresa(nova.nome(), nova.slug(), nova.site(), nova.descricao()));
        return EmpresaResposta.de(salva);
    }

    // aula 07 + aula 08 · frente 2: vazio = empresa não existe (404); [] = existe e não tem vagas.
    // Um select da empresa + um select das vagas (com empresa e tecnologias junto).
    public Optional<List<VagaResposta>> vagasDa(String slug) {
        if (repositorio.findBySlug(slug).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(vagas.findByEmpresaSlugOrderById(slug).stream()
                .map(VagaResposta::de)
                .toList());
    }

    // desafio 07 · frente 2 + aula 08 · frente 2: empresa com vagas não se apaga (409).
    // A contagem é um "select count(*)" no banco: a lista de vagas nem é carregada.
    public boolean apagar(String slug) {
        Optional<Empresa> encontrada = repositorio.findBySlug(slug);
        if (encontrada.isEmpty()) {
            return false;
        }
        long total = vagas.countByEmpresaSlug(slug);
        if (total > 0) {
            throw new RecursoEmUso("A empresa " + slug + " tem " + total
                    + " vaga(s). Apague ou troque a empresa dessas vagas antes de apagá-la.");
        }
        repositorio.delete(encontrada.get());
        return true;
    }
}