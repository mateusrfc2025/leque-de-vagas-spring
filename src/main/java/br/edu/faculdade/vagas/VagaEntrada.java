package br.edu.faculdade.vagas;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VagaEntrada(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
        String titulo,

        @NotBlank(message = "A área é obrigatória")
        String area,

        @NotBlank(message = "A senioridade é obrigatória")
        String senioridade,

        @NotBlank(message = "O slug da empresa é obrigatório")
        String empresaSlug,

        @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
        String descricao,

        String local,

        @NotNull(message = "aceitaIniciante é obrigatório (true ou false)")
        Boolean aceitaIniciante,

        // desafio 07 · frente 1: nomes das tecnologias, ex.: ["Java", "Spring Boot"].
        // Opcional; no PUT, a lista substitui o conjunto inteiro (ausente = nenhuma).
        @Size(max = 10, message = "no máximo 10 tecnologias")
        List<@NotBlank(message = "o nome da tecnologia não pode ser vazio") String> tecnologias
) { }