package br.edu.faculdade.vagas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false)
    private String area;

    @Column(nullable = false)
    private String senioridade;

    private String local;

    private boolean aceitaIniciante;

    // aula 07: antes era "String empresaSlug". Agora é uma chave estrangeira (coluna empresa_id).
    // LAZY: a empresa só é buscada quando alguém pede (o @EntityGraph do repositório busca junto).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    // aula 07: muitos-para-muitos. Cria a tabela intermediária vaga_tecnologia.
    // Set (e não List): não há tecnologia repetida e o Hibernate não regrava a tabela inteira.
    @ManyToMany
    @JoinTable(name = "vaga_tecnologia",
            joinColumns = @JoinColumn(name = "vaga_id"),
            inverseJoinColumns = @JoinColumn(name = "tecnologia_id"))
    private Set<Tecnologia> tecnologias = new HashSet<>();

    protected Vaga() { } // a JPA exige

    public Vaga(String titulo, String descricao, String area, String senioridade,
                String local, boolean aceitaIniciante, Empresa empresa) {
        trocarDados(titulo, descricao, area, senioridade, local, aceitaIniciante, empresa);
    }

    // usado pelo PUT: troca tudo, menos o id
    public void trocarDados(String titulo, String descricao, String area, String senioridade,
                            String local, boolean aceitaIniciante, Empresa empresa) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.area = area;
        this.senioridade = senioridade;
        this.local = local;
        this.aceitaIniciante = aceitaIniciante;
        this.empresa = empresa;
    }

    // desafio 07, frente 1: troca o conjunto inteiro de tecnologias
    public void trocarTecnologias(Set<Tecnologia> novas) {
        if (tecnologias.equals(novas)) {
            return; // nada mudou: o Hibernate não precisa escrever nada
        }
        tecnologias.clear();
        tecnologias.addAll(novas);
    }

    public Long id() { return id; }
    public String titulo() { return titulo; }
    public String descricao() { return descricao; }
    public String area() { return area; }
    public String senioridade() { return senioridade; }
    public String local() { return local; }
    public boolean aceitaIniciante() { return aceitaIniciante; }
    public Empresa empresa() { return empresa; }
    public Set<Tecnologia> tecnologias() { return tecnologias; }
}