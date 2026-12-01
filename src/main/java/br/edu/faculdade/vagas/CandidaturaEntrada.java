package br.edu.faculdade.vagas;

import jakarta.validation.constraints.NotNull;

public record CandidaturaEntrada(

        @NotNull(message = "o id da vaga é obrigatório")
        Long vagaId
) { }