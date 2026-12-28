package br.com.fiap.sfzpacientes.service;

import br.com.fiap.sfzpacientes.dto.PacienteRequest;
import br.com.fiap.sfzpacientes.exception.CpfJaCadastradoException;
import br.com.fiap.sfzpacientes.exception.PacienteNaoEncontradoException;
import br.com.fiap.sfzpacientes.model.Paciente;
import br.com.fiap.sfzpacientes.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PacienteService {

    private final PacienteRepository repository;

    public PacienteService(PacienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Paciente> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Paciente buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new PacienteNaoEncontradoException(id));
    }

    public Paciente cadastrar(PacienteRequest request) {
        String cpf = normalizarCpf(request.cpf());
        if (repository.existsByCpf(cpf)) {
            throw new CpfJaCadastradoException();
        }

        Paciente paciente = new Paciente(
                request.nome().trim(),
                cpf,
                request.dataNascimento(),
                request.email(),
                request.telefone()
        );
        return repository.save(paciente);
    }

    public Paciente atualizar(Long id, PacienteRequest request) {
        Paciente paciente = buscarPorId(id);
        String cpf = normalizarCpf(request.cpf());
        if (repository.existsByCpfAndIdNot(cpf, id)) {
            throw new CpfJaCadastradoException();
        }

        paciente.setNome(request.nome().trim());
        paciente.setCpf(cpf);
        paciente.setDataNascimento(request.dataNascimento());
        paciente.setEmail(request.email());
        paciente.setTelefone(request.telefone());
        return repository.save(paciente);
    }

    public void excluir(Long id) {
        repository.delete(buscarPorId(id));
    }

    private String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }
}
