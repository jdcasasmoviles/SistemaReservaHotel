package com.jdcasas.reservas.hotel.service;

import com.jdcasas.reservas.hotel.model.Client;
import com.jdcasas.reservas.hotel.repository.ClientRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClientService {
    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Client findById(Long id) {
        return clientRepository.findById(id).orElse(null);
    }

    public Client findByDocumento(String documento) {
        return clientRepository.findByDocumento(documento).orElse(null);
    }

    public Client save(Client client) {
        return clientRepository.save(client);
    }

    public void deleteById(Long id) {
        clientRepository.deleteById(id);
    }

    public boolean existsByDocumento(String documento) {
        return clientRepository.findByDocumento(documento).isPresent();
    }
}