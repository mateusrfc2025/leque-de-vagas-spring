package br.edu.faculdade.vagas;

// desafio 07 · frente 2: o recurso não pode ser apagado porque outros dependem dele
// (ex.: empresa com vagas). O TratadorDeErros transforma em 409 "Recurso em uso".
public class RecursoEmUso extends RuntimeException {
    public RecursoEmUso(String message) {
        super(message);
    }
}