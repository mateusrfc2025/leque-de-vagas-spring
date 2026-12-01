package br.edu.faculdade.vagas;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// aula 08: várias candidaturas de uma vez, ex.: { "vagaIds": [2, 3] }
public record LoteDeCandidaturas(

        @NotEmpty(message = "informe pelo menos uma vaga")
        @Size(max = 10, message = "no máximo 10 vagas por lote")
        List<@NotNull(message = "o id da vaga não pode ser nulo") Long> vagaIds
) { }