package br.edu.faculdade.vagas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// aula 07: catálogo de tecnologias (Java, React, SQL...). Liga-se à Vaga por @ManyToMany.
@Entity
public class Tecnologia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String nome;

    protected Tecnologia() { } // a JPA exige

    public Tecnologia(String nome) {
        this.nome = nome;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
}