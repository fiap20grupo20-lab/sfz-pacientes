package br.com.fiap.sfzpacientes.controller;

import br.com.fiap.sfzpacientes.dto.PacienteRequest;
import br.com.fiap.sfzpacientes.exception.CpfJaCadastradoException;
import br.com.fiap.sfzpacientes.model.Paciente;
import br.com.fiap.sfzpacientes.service.PacienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PacienteController.class)
class PacienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PacienteService service;

    @Test
    void cadastrarValidoRetornaCreatedELocation() throws Exception {
        Paciente paciente = new Paciente(
                "Maria da Silva",
                "12345678901",
                LocalDate.of(1990, 5, 20),
                "maria@example.com",
                "11999999999"
        );
        paciente.setId(42L);
        when(service.cadastrar(any(PacienteRequest.class))).thenReturn(paciente);
        PacienteRequest request = new PacienteRequest(
                "Maria da Silva",
                "123.456.789-01",
                LocalDate.of(1990, 5, 20),
                "maria@example.com",
                "11999999999"
        );

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/pacientes/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.cpf").value("12345678901"));
    }

    @Test
    void cadastrarComDadosInvalidosRetornaBadRequest() throws Exception {
        PacienteRequest request = new PacienteRequest(
                " ",
                "123",
                LocalDate.now(),
                "email-invalido",
                "11999999999"
        );

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(service, never()).cadastrar(any(PacienteRequest.class));
    }

    @Test
    void cadastrarComCpfDuplicadoRetornaConflict() throws Exception {
        PacienteRequest request = new PacienteRequest(
                "Maria da Silva",
                "12345678901",
                LocalDate.of(1990, 5, 20),
                "maria@example.com",
                "11999999999"
        );
        when(service.cadastrar(any(PacienteRequest.class))).thenThrow(new CpfJaCadastradoException());

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
}
