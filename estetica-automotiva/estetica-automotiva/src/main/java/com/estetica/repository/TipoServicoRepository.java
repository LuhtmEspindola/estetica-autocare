package com.estetica.repository;

import com.estetica.model.TipoServico;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TipoServicoRepository extends MongoRepository<TipoServico, String> {

    List<TipoServico> findByAtivoTrue();
    boolean existsByNomeIgnoreCase(String nome);
}
