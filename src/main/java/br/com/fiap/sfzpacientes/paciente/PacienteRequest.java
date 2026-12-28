package br.com.fiap.sfzpacientes.paciente;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PacienteRequest(
        @NotBlank
        @Size(max = 120)
        String nome,

        @NotBlank
        @Pattern(regexp = "(?:\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2})")
        String cpf,

        @NotNull
        @Past
        LocalDate dataNascimento,

        @Email
        @Size(max = 120)
        String email,

        @Size(max = 20)
        String telefone
) {
}
