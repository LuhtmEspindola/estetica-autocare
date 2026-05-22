package com.estetica.repository;

import com.estetica.model.Funcionario;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FuncionarioRepository extends MongoRepository<Funcionario, String> {
    List<Funcionario> findByAtivoTrue();
    boolean existsByEmail(String email);
}
