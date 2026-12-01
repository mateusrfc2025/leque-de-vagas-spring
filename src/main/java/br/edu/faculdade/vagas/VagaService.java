package br.edu.faculdade.vagas;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class VagaService {

    private final VagaRepository repositorio;
    private final EmpresaRepository empresas;
    private final TecnologiaRepository tecnologias;

    public VagaService(VagaRepository repositorio,
                       EmpresaRepository empresas,
                       TecnologiaRepository tecnologias) {
        this.repositorio = repositorio;
        this.empresas = empresas;
        this.tecnologias = tecnologias;
    }

    // Aula 08 · frente 1: uma página por vez. readOnly: o Hibernate não vigia o que só foi lido.
    @Transactional(readOnly = true)
    public Pagina<VagaResposta> listar(Pageable pageable) {
        return Pagina.de(repositorio.findAll(pageable).map(VagaResposta::de));
    }

    @Transactional(readOnly = true)
    public Optional<VagaResposta> buscarPorId(Long id) {
        return repositorio.findById(id).map(VagaResposta::de);
    }

    @Transactional
    public VagaResposta criar(VagaEntrada e) {
        Empresa empresa = empresaDo(e.empresaSlug());
        Set<Tecnologia> techs = tecnologiasDe(e.tecnologias());

        Vaga nova = new Vaga(e.titulo(), e.descricao(), e.area(), e.senioridade(),
                e.local(), e.aceitaIniciante(), empresa);
        nova.trocarTecnologias(techs);
        return VagaResposta.de(repositorio.save(nova));
    }

    // Aula 07: @Transactional, senão o PUT grava e depois falha com LazyInitializationException (500).
    // Aula 08 · frente 1: sem save(). Dentro da transação a vaga é vigiada (dirty checking)
    // e o Hibernate escreve o update sozinho no fim do método.
    @Transactional
    public Optional<VagaResposta> trocar(Long id, VagaEntrada e) {
        return repositorio.findById(id).map(vaga -> {
            Empresa empresa = empresaDo(e.empresaSlug());
            Set<Tecnologia> techs = tecnologiasDe(e.tecnologias());

            vaga.trocarDados(e.titulo(), e.descricao(), e.area(), e.senioridade(),
                    e.local(), e.aceitaIniciante(), empresa);
            vaga.trocarTecnologias(techs);
            return VagaResposta.de(vaga);
        });
    }

    public boolean apagar(Long id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        repositorio.deleteById(id);
        return true;
    }

    // Aula 07: o cliente manda o slug; aqui ele vira a Empresa. Slug que não existe = 400.
    private Empresa empresaDo(String slug) {
        return empresas.findBySlug(slug)
                .orElseThrow(() -> new CampoInvalido("empresaSlug",
                        "não existe empresa com o slug '" + slug + "'"));
    }

    // Desafio 07 · frente 1: nomes viram entidades. Nome desconhecido = 400 (não cria na hora).
    private Set<Tecnologia> tecnologiasDe(List<String> nomes) {
        Set<Tecnologia> encontradas = new LinkedHashSet<>();
        if (nomes == null) {
            return encontradas;
        }
        for (String nome : nomes) {
            String limpo = nome.strip();
            Tecnologia t = tecnologias.findByNomeIgnoreCase(limpo)
                    .orElseThrow(() -> new CampoInvalido("tecnologias",
                            "tecnologia desconhecida: '" + limpo + "'"));
            encontradas.add(t);
        }
        return encontradas;
    }
}