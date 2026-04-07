package com.btg.infrastructure.adapters.out.db.nitrite;

import com.btg.domain.model.Fund;
import com.btg.domain.ports.out.FundRepositoryPort;
import org.dizitart.no2.Nitrite;
import org.dizitart.no2.objects.ObjectRepository;
import org.dizitart.no2.objects.filters.ObjectFilters;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class NitriteFundRepository implements FundRepositoryPort {

    private final ObjectRepository<Fund> repository;

    public NitriteFundRepository(Nitrite db) {
        this.repository = db.getRepository(Fund.class);
    }

    @Override
    public Optional<Fund> findById(String id) {
        return Optional.ofNullable(repository.find(ObjectFilters.eq("id", id)).firstOrDefault());
    }

    @Override
    public List<Fund> findAll() {
        return repository.find().toList();
    }

    @Override
    public Fund save(Fund fund) {
        if (findById(fund.getId()).isPresent()) {
            repository.update(fund);
        } else {
            repository.insert(fund);
        }
        return fund;
    }
}
