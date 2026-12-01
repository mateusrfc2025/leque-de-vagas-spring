package br.edu.faculdade.vagas;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {

    // Corpo inválido (@Valid no @RequestBody) → 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail campoInvalido(MethodArgumentNotValidException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        e.getBindingResult()
                .getFieldErrors()
                .forEach(f -> erros.put(f.getField(), f.getDefaultMessage()));

        return problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Um ou mais campos estão inválidos.", erros);
    }

    // aula 07: campo que aponta para algo inexistente (slug de empresa, tecnologia, vaga) → 400
    @ExceptionHandler(CampoInvalido.class)
    public ProblemDetail campoQueNaoExiste(CampoInvalido e) {
        return problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Um ou mais campos estão inválidos.", Map.of(e.campo(), e.getMessage()));
    }

    // Parâmetro de URL inválido (@Size no @RequestParam) → 400
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail parametroInvalido(ConstraintViolationException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        e.getConstraintViolations().forEach(v -> {
            String caminho = v.getPropertyPath().toString();   // ex.: "buscar.area"
            String campo = caminho.substring(caminho.lastIndexOf('.') + 1);
            erros.put(campo, v.getMessage());
        });

        return problema(HttpStatus.BAD_REQUEST, "Parâmetros inválidos",
                "Um ou mais parâmetros estão inválidos.", erros);
    }

    // O id da URL é Long, e "abc" não vira número: o Spring recusa antes do controller.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail tipoErrado(MethodArgumentTypeMismatchException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "O valor '" + e.getValue() + "' não serve para o parâmetro '" + e.getName() + "'.");
        p.setTitle("Parâmetro inválido");
        return p;
    }

    // aula 08 · frente 1: ?sort=salario (campo que não existe na Vaga) → 400, e não 500.
    // No Spring Boot 3.5 (o nosso pom) o pacote é org.springframework.data.mapping.
    // (No Spring Boot 4, usado nos slides, ele mudou para org.springframework.data.core.)
    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail ordenacaoInvalida(PropertyReferenceException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Não dá para ordenar por '" + e.getPropertyName() + "'.");
        p.setTitle("Parâmetro inválido");
        return p;
    }

    // Recurso repetido (ex.: slug de empresa) → 409
    @ExceptionHandler(RecursoJaExiste.class)
    public ProblemDetail jaExiste(RecursoJaExiste e) {
        return problema(HttpStatus.CONFLICT, "Já existe", e.getMessage(), Map.of());
    }

    // desafio 07 · frente 2: empresa com vagas não se apaga → 409 explicando o motivo.
    // Fica antes do conflitoNoBanco: é o 409 com mensagem clara; o de baixo é o genérico.
    @ExceptionHandler(RecursoEmUso.class)
    public ProblemDetail emUso(RecursoEmUso e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        p.setTitle("Recurso em uso");
        return p;
    }

    // Restrição do banco (e-mail repetido, candidatura repetida, chave estrangeira) → 409.
    // O nome da constraint fica só no log, nunca na resposta.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail conflitoNoBanco(DataIntegrityViolationException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "O dado conflita com um que já está gravado.");
        p.setTitle("Conflito");
        return p;
    }

    private ProblemDetail problema(HttpStatus status, String titulo,
                                   String detalhe, Map<String, String> campos) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detalhe);
        p.setTitle(titulo);
        p.setProperty("campos", campos);
        return p;
    }
}