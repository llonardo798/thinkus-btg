package com.btg.infrastructure.adapters.out.db.nitrite;

import com.btg.domain.model.Client;
import com.btg.domain.ports.out.ClientRepositoryPort;
import org.dizitart.no2.Nitrite;
import org.dizitart.no2.objects.ObjectRepository;
import org.dizitart.no2.objects.filters.ObjectFilters;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class NitriteClientRepository implements ClientRepositoryPort {

    private final ObjectRepository<Client> repository;

    public NitriteClientRepository(Nitrite db) {
        this.repository = db.getRepository(Client.class);
    }

    @Override
    public Optional<Client> findById(String id) {
        return Optional.ofNullable(repository.find(ObjectFilters.eq("id", id)).firstOrDefault());
    }

    @Override
    public Client save(Client client) {
        if (findById(client.getId()).isPresent()) {
            repository.update(client);
        } else {
            repository.insert(client);
        }
        return client;
    }
}
