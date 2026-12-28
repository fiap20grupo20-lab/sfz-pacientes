package br.com.fiap.sfzpacientes.service;

import br.com.fiap.sfzpacientes.dto.PacienteRequest;
import br.com.fiap.sfzpacientes.exception.CpfJaCadastradoException;
import br.com.fiap.sfzpacientes.exception.PacienteNaoEncontradoException;
import br.com.fiap.sfzpacientes.model.Paciente;
import br.com.fiap.sfzpacientes.repository.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository repository;

    @InjectMocks
    private PacienteService service;

    @Test
    void listarRetornaPacientesCadastrados() {
        List<Paciente> pacientes = List.of(paciente(7L, "Maria", "12345678901"));
        when(repository.findAll()).thenReturn(pacientes);

        assertEquals(pacientes, service.listar());
    }

    @Test
    void buscarPorIdRetornaPacienteExistente() {
        Paciente existente = paciente(7L, "Maria", "12345678901");
        when(repository.findById(7L)).thenReturn(Optional.of(existente));

        assertEquals(existente, service.buscarPorId(7L));
    }

    @Test
    void cadastrarNormalizaCpfETrimNoNome() {
        PacienteRequest request = request("  Maria da Silva  ", "123.456.789-01");
        when(repository.existsByCpf("12345678901")).thenReturn(false);
        when(repository.save(any(Paciente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Paciente paciente = service.cadastrar(request);

        assertEquals("Maria da Silva", paciente.getNome());
        assertEquals("12345678901", paciente.getCpf());
        verify(repository).save(any(Paciente.class));
    }

    @Test
    void cadastrarRejeitaCpfJaUtilizado() {
        when(repository.existsByCpf("12345678901")).thenReturn(true);

        assertThrows(CpfJaCadastradoException.class,
                () -> service.cadastrar(request("Maria", "12345678901")));

        verify(repository, never()).save(any(Paciente.class));
    }

    @Test
    void atualizarAlteraDadosDoPaciente() {
        Paciente existente = paciente(7L, "Maria", "12345678901");
        when(repository.findById(7L)).thenReturn(Optional.of(existente));
        when(repository.existsByCpfAndIdNot("98765432100", 7L)).thenReturn(false);
        when(repository.save(existente)).thenReturn(existente);

        Paciente atualizado = service.atualizar(7L, request("Maria da Silva", "987.654.321-00"));

        assertEquals(7L, atualizado.getId());
        assertEquals("Maria da Silva", atualizado.getNome());
        assertEquals("98765432100", atualizado.getCpf());
        verify(repository).save(existente);
    }

    @Test
    void atualizarRejeitaCpfDeOutroPaciente() {
        when(repository.findById(7L)).thenReturn(Optional.of(paciente(7L, "Maria", "12345678901")));
        when(repository.existsByCpfAndIdNot("98765432100", 7L)).thenReturn(true);

        assertThrows(CpfJaCadastradoException.class,
                () -> service.atualizar(7L, request("Maria", "98765432100")));

        verify(repository, never()).save(any(Paciente.class));
    }

    @Test
    void buscarPorIdInexistenteLancaNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PacienteNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void excluirRemovePacienteExistente() {
        Paciente existente = paciente(7L, "Maria", "12345678901");
        when(repository.findById(7L)).thenReturn(Optional.of(existente));

        service.excluir(7L);

        verify(repository).delete(existente);
    }

    @Test
    void excluirPacienteInexistenteLancaNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PacienteNaoEncontradoException.class, () -> service.excluir(99L));

        verify(repository, never()).delete(any(Paciente.class));
    }

    private PacienteRequest request(String nome, String cpf) {
        return new PacienteRequest(nome, cpf, LocalDate.of(1990, 5, 20), "maria@example.com", "11999999999");
    }

    private Paciente paciente(Long id, String nome, String cpf) {
        Paciente paciente = new Paciente(nome, cpf, LocalDate.of(1990, 5, 20), "maria@example.com", "11999999999");
        paciente.setId(id);
        return paciente;
    }
}
