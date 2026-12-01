package br.edu.faculdade.vagas;

import org.springframework.data.domain.Page;

import java.util.List;

// Aula 08 · frente 1: o nosso formato de página. O JSON do Page do Spring é detalhe
// interno e pode mudar de versão para versão, então ele não sai pela API.
public record Pagina<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalDeElementos,
        int totalDePaginas
) {
    public static <T> Pagina<T> de(Page<T> p) {
        return new Pagina<>(p.getContent(), p.getNumber(), p.getSize(),
                p.getTotalElements(), p.getTotalPages());
    }
}