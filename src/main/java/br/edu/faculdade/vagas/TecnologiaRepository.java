package br.edu.faculdade.vagas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TecnologiaRepository extends JpaRepository<Tecnologia, Long> {

    // "java", "JAVA" e "Java" acham a mesma tecnologia
    Optional<Tecnologia> findByNomeIgnoreCase(String nome);
}