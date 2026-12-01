package br.edu.faculdade.vagas;

import java.time.LocalDateTime;

public record CandidaturaResposta(
        Long id,
        Long vagaId,
        String vagaTitulo,
        String empresaSlug,
        LocalDateTime criadaEm
) {
    public static CandidaturaResposta de(Candidatura c) {
        Vaga v = c.vaga();
        return new CandidaturaResposta(c.id(), v.id(), v.titulo(),
                v.empresa().getSlug(), c.criadaEm());
    }
}