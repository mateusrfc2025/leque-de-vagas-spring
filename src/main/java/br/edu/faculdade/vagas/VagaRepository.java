package br.edu.faculdade.vagas;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    // Aula 07: busca a empresa e as tecnologias JUNTO com a vaga (um select com join).
    // Sem isto, cada empresa diferente vira mais um select (o problema N+1).
    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findAll();

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Optional<Vaga> findById(Long id);

    // Aula 08 · frente 1: GET /vagas paginado (?page=0&size=5&sort=titulo,asc)
    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Page<Vaga> findAll(Pageable pageable);

    // Aula 08 · frente 2: as vagas de uma empresa num select só, e a contagem sem carregar a lista
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findByEmpresaSlugOrderById(String slug);

    long countByEmpresaSlug(String slug);

    // Aula 08 · frente 4: os cinco filtros no where. Filtro que não veio (null) vale para todas.
    // cast(... as String): sem ele o PostgreSQL recebe um null sem tipo e dá "lower(bytea)".
    // tecnologia usa "exists", e não "join", para não esconder vagas sem tecnologia.
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    @Query("""
            select v from Vaga v
            where (cast(:area as String) is null
                   or lower(v.area) = lower(cast(:area as String)))
              and (cast(:senioridade as String) is null
                   or lower(v.senioridade) = lower(cast(:senioridade as String)))
              and (:aceitaIniciante is null
                   or v.aceitaIniciante = :aceitaIniciante)
              and (cast(:empresa as String) is null
                   or v.empresa.slug = cast(:empresa as String))
              and (cast(:tecnologia as String) is null
                   or exists (select t from v.tecnologias t
                              where lower(t.nome) = lower(cast(:tecnologia as String))))
            order by v.id
            """)
    List<Vaga> buscar(@Param("area") String area,
                      @Param("senioridade") String senioridade,
                      @Param("aceitaIniciante") Boolean aceitaIniciante,
                      @Param("empresa") String empresa,
                      @Param("tecnologia") String tecnologia);

    // Aula 08 · frente 4: o banco conta (group by) e devolve só os números
    long countByAceitaInicianteTrue();

    @Query("""
            select new br.edu.faculdade.vagas.Contagem(v.area, count(v))
            from Vaga v
            group by v.area
            order by v.area
            """)
    List<Contagem> contarPorArea();

    @Query("""
            select new br.edu.faculdade.vagas.Contagem(v.senioridade, count(v))
            from Vaga v
            group by v.senioridade
            order by v.senioridade
            """)
    List<Contagem> contarPorSenioridade();

    @Query("""
            select new br.edu.faculdade.vagas.Contagem(e.slug, count(v))
            from Vaga v join v.empresa e
            group by e.slug
            order by e.slug
            """)
    List<Contagem> contarPorEmpresa();
}