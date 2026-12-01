package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuscaService {

    private final VagaRepository repositorio;

    public BuscaService(VagaRepository repositorio) {
        this.repositorio = repositorio;
    }

    // aula 08: quem filtra é o banco (um select com where). O Java só converte para a resposta.
    @Transactional(readOnly = true)
    public List<VagaResposta> buscar(String area, String senioridade, Boolean aceitaIniciante,
                                     String empresa, String tecnologia) {
        return repositorio.buscar(vazioViraNull(area), vazioViraNull(senioridade), aceitaIniciante,
                        vazioViraNull(empresa), vazioViraNull(tecnologia))
                .stream()
                .map(VagaResposta::de)
                .toList();
    }

    // ?area= (vazio) é tratado como "sem filtro", igual a não mandar o parâmetro
    private String vazioViraNull(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.strip();
    }
}