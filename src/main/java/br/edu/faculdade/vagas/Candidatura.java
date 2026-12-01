package br.edu.faculdade.vagas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

// desafio 07 · frente 3: o vínculo pessoa-vaga tem dado próprio (criadaEm),
// por isso é uma entidade com dois @ManyToOne, e não um @ManyToMany.
// A restrição única garante, no banco, que a mesma pessoa não se candidata duas vezes à mesma vaga.
@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_candidatura_pessoa_vaga",
        columnNames = {"pessoa_id", "vaga_id"}))
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vaga_id", nullable = false)
    private Vaga vaga;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    protected Candidatura() { } // a JPA exige

    public Candidatura(Pessoa pessoa, Vaga vaga) {
        this.pessoa = pessoa;
        this.vaga = vaga;
        this.criadaEm = LocalDateTime.now();
    }

    public Long id() { return id; }
    public Pessoa pessoa() { return pessoa; }
    public Vaga vaga() { return vaga; }
    public LocalDateTime criadaEm() { return criadaEm; }
}