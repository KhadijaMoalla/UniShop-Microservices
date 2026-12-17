
package tn.unishop.customer.service;

import tn.unishop.customer.model.Client;
import tn.unishop.customer.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> listerClients() {
        return clientRepository.findAll();
    }

    public Optional<Client> trouverClientParId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        return clientRepository.findById(id);
    }

    public Client ajouterClient(Client client) {
        verifierClient(client);
        return clientRepository.save(client);
    }

    public boolean modifierClient(int id, Client client) {
        verifierClient(client);

        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        client.setId(id);
        return clientRepository.update(client);
    }

    public boolean supprimerClient(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        return clientRepository.delete(id);
    }

    private void verifierClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Le client est obligatoire.");
        }

        if (client.getNom() == null || client.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }

        if (client.getPrenom() == null || client.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }

        if (client.getEmail() == null || client.getEmail().isBlank()
                || !client.getEmail().contains("@")) {
            throw new IllegalArgumentException("Email invalide.");
        }
    }
}
