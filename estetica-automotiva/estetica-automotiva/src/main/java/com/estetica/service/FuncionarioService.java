package com.estetica.service;

import com.estetica.model.Funcionario;
import com.estetica.repository.FuncionarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FuncionarioService {

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    public List<Funcionario> listarAtivos() {
        return funcionarioRepository.findByAtivoTrue();
    }

    public List<Funcionario> listarTodos() {
        return funcionarioRepository.findAll();
    }

    public Optional<Funcionario> buscarPorId(String id) {
        return funcionarioRepository.findById(id);
    }

    public Funcionario salvar(String nome, String cargo, String telefone, String email) {
        if (funcionarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Já existe um funcionário com esse e-mail.");
        }
        return funcionarioRepository.save(new Funcionario(nome, cargo, telefone, email));
    }

    public Funcionario atualizar(String id, String nome, String cargo, String telefone) {
        Funcionario f = funcionarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Funcionário não encontrado."));
        f.setNome(nome);
        f.setCargo(cargo);
        f.setTelefone(telefone);
        return funcionarioRepository.save(f);
    }

    public void desativar(String id) {
        Funcionario f = funcionarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Funcionário não encontrado."));
        f.setAtivo(false);
        funcionarioRepository.save(f);
    }

    public void reativar(String id) {
        Funcionario f = funcionarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Funcionário não encontrado."));
        f.setAtivo(true);
        funcionarioRepository.save(f);
    }
}
