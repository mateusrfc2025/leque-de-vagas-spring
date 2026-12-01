package br.edu.faculdade.vagas;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    // desafio 07 · frente 3: vaga e empresa da vaga vêm junto (sem N+1)
    @EntityGraph(attributePaths = {"vaga", "vaga.empresa"})
    List<Candidatura> findByPessoaIdOrderByCriadaEm(Long pessoaId);

    // só acha se a candidatura for DESSA pessoa
    Optional<Candidatura> findByIdAndPessoaId(Long id, Long pessoaId);

    // aula 08 · frente 3: um único "delete ... where" no banco, em vez de um delete por linha.
    // @Modifying avisa que a consulta altera dados; precisa rodar dentro de @Transactional.
    @Modifying
    @Query("delete from Candidatura c where c.pessoa.id = :pessoaId")
    int apagarTodasDaPessoa(@Param("pessoaId") Long pessoaId);
}