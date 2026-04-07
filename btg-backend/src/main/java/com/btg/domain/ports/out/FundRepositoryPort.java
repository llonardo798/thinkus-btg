package com.btg.domain.ports.out;

import com.btg.domain.model.Fund;
import java.util.List;
import java.util.Optional;

public interface FundRepositoryPort {
    Optional<Fund> findById(String id);
    List<Fund> findAll();
    Fund save(Fund fund);
}
