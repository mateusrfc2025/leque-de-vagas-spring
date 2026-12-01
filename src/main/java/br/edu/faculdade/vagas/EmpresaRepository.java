package br.edu.faculdade.vagas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findBySlug(String slug);

    // Aula 08 · frente 2: ?nome=aur acha "Aurora Tech" (like, sem diferenciar maiúscula)
    List<Empresa> findByNomeContainingIgnoreCaseOrderByNome(String nome);
}