package br.com.fiap.sfzpacientes.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class CpfJaCadastradoException extends RuntimeException {

    public CpfJaCadastradoException() {
        super("Já existe um paciente cadastrado com este CPF");
    }
}
