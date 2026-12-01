package br.edu.faculdade.vagas;

import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vagas")
@Validated
public class BuscaController {

    private final BuscaService servico;

    public BuscaController(BuscaService servico) {
        this.servico = servico;
    }

    @GetMapping("/busca")
    public List<VagaResposta> buscar(
            @RequestParam(required = false)
            @Size(max = 60, message = "a área passa de 60 caracteres")
            String area,

            @RequestParam(required = false)
            @Size(max = 60, message = "a senioridade passa de 60 caracteres")
            String senioridade,

            @RequestParam(required = false)
            Boolean aceitaIniciante,

            // desafio 07 · frente 4: slug da empresa (exato)
            @RequestParam(required = false)
            @Size(max = 60, message = "o slug da empresa passa de 60 caracteres")
            String empresa,

            // desafio 07 · frente 4: nome da tecnologia (sem diferenciar maiúscula)
            @RequestParam(required = false)
            @Size(max = 40, message = "a tecnologia passa de 40 caracteres")
            String tecnologia) {

        return servico.buscar(area, senioridade, aceitaIniciante, empresa, tecnologia);
    }
}