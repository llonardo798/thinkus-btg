package com.btg.domain.ports.out;

import com.btg.domain.model.Client;
import java.util.Optional;

public interface ClientRepositoryPort {
    Optional<Client> findById(String id);
    Client save(Client client);
}
