package com.estetica.service;

import com.estetica.model.TipoServico;
import com.estetica.repository.TipoServicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TipoServicoService {

    @Autowired
    private TipoServicoRepository tipoServicoRepository;

    public List<TipoServico> listarAtivos() {
        return tipoServicoRepository.findByAtivoTrue();
    }

    public List<TipoServico> listarTodos() {
        return tipoServicoRepository.findAll();
    }

    public Optional<TipoServico> buscarPorId(String id) {
        return tipoServicoRepository.findById(id);
    }

    public TipoServico salvar(String nome, String descricao, double preco, int duracaoMinutos) {
        if (tipoServicoRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe um serviço com esse nome.");
        }
        return tipoServicoRepository.save(new TipoServico(nome, descricao, preco, duracaoMinutos));
    }

    public TipoServico atualizar(String id, String nome, String descricao, double preco, int duracaoMinutos) {
        TipoServico ts = tipoServicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de serviço não encontrado."));
        ts.setNome(nome);
        ts.setDescricao(descricao);
        ts.setPreco(preco);
        ts.setDuracaoMinutos(duracaoMinutos);
        return tipoServicoRepository.save(ts);
    }

    public void desativar(String id) {
        TipoServico ts = tipoServicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de serviço não encontrado."));
        ts.setAtivo(false);
        tipoServicoRepository.save(ts);
    }

    public void reativar(String id) {
        TipoServico ts = tipoServicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de serviço não encontrado."));
        ts.setAtivo(true);
        tipoServicoRepository.save(ts);
    }
}
