package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstatisticasService {

    private final VagaRepository vagas;

    public EstatisticasService(VagaRepository vagas) {
        this.vagas = vagas;
    }

    // aula 08 · frente 4: o banco conta tudo. São 5 selects pequenos e nenhuma vaga
    // atravessa a rede: só voltam os números.
    @Transactional(readOnly = true)
    public Map<String, Object> resumo() {
        Map<String, Object> resumo = new LinkedHashMap<>();
        resumo.put("totalDeVagas", vagas.count());
        resumo.put("aceitamIniciante", vagas.countByAceitaInicianteTrue());
        resumo.put("porArea", paraMapa(vagas.contarPorArea()));
        resumo.put("porSenioridade", paraMapa(vagas.contarPorSenioridade()));
        resumo.put("porEmpresa", paraMapa(vagas.contarPorEmpresa()));
        return resumo;
    }

    // mantém o mesmo formato de antes no JSON: { "Dados": 3, "Front-end": 4, ... }
    private Map<String, Long> paraMapa(List<Contagem> contagens) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        contagens.forEach(c -> mapa.put(c.chave(), c.total()));
        return mapa;
    }
}