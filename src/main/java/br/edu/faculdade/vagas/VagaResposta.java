package br.edu.faculdade.vagas;

import java.util.List;

public record VagaResposta(
        Long id,
        String titulo,
        String area,
        String senioridade,
        String local,
        boolean aceitaIniciante,
        String empresaSlug,
        List<String> tecnologias
) {
    // a listagem não precisa do texto longo, por isso a descricao fica de fora.
    // aula 07: o contrato não mudou: continua saindo "empresaSlug", agora lido de v.empresa().
    public static VagaResposta de(Vaga v) {
        List<String> nomes = v.tecnologias().stream()
                .map(Tecnologia::nome)
                .sorted()
                .toList();
        return new VagaResposta(v.id(), v.titulo(), v.area(), v.senioridade(),
                v.local(), v.aceitaIniciante(), v.empresa().getSlug(), nomes);
    }
}