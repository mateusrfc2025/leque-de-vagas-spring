package br.edu.faculdade.vagas;

// aula 07: um campo do corpo aponta para algo que não existe (slug de empresa,
// nome de tecnologia, id de vaga). O TratadorDeErros transforma em 400 com "campos".
public class CampoInvalido extends RuntimeException {

    private final String campo;

    public CampoInvalido(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String campo() {
        return campo;
    }
}