package com.investment.trinity.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dto.ClientRequestDto;
import com.dto.ClientResponseDTO;
import com.exception.ResourceNotFoundException;
import com.investment.trinity.dao.ClientRepository;
import com.investment.trinity.dao.UserRepository;
import com.investment.trinity.model.Client;
import com.investment.trinity.model.UserEntity;
import com.exception.DuplicateResourceException;
import com.mapper.ClientMapper;

@Service
@Transactional
public class ClientService {

    private static final Logger log = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;

    public ClientService(ClientRepository clientRepository,
                         UserRepository userRepository) {
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
    }

    /*
     --------------------------------------------------
     GET CLIENTS BY USER ID (UPDATED ⭐)
     USER -> MANY CLIENTS
     --------------------------------------------------
    */
    @Transactional(readOnly = true)
    public List<ClientResponseDTO> getClientsByUserId(Long userId) {

        List<Client> clients = clientRepository.findByUser_UserId(userId);

        if (clients.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No clients found for user id: " + userId);
        }

        return clients.stream()
                .map(ClientMapper::toDTO)
                .collect(Collectors.toList());
    }

    /*
     --------------------------------------------------
     CREATE CLIENT
     --------------------------------------------------
    */
    public ClientResponseDTO createClient(ClientRequestDto dto) {

        String panId = normalizePan(dto.getPanId());

        if (clientRepository.existsByPanId(panId)) {
            throw new DuplicateResourceException(
                    "Client already exists with PAN: " + panId);
        }

        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + dto.getUserId()));

        Client client = ClientMapper.toEntity(dto);
        client.setPanId(panId);
        client.setUser(user);

        Client saved = clientRepository.save(client);

        log.info("Client created with PAN {}", panId);

        return ClientMapper.toDTO(saved);
    }

    /*
     --------------------------------------------------
     GET CLIENT BY ID
     --------------------------------------------------
    */
    @Transactional(readOnly = true)
    public ClientResponseDTO getClientById(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client not found with id: " + clientId));

        return ClientMapper.toDTO(client);
    }

    /*
     --------------------------------------------------
     GET ALL CLIENTS
     --------------------------------------------------
    */
    @Transactional(readOnly = true)
    public List<ClientResponseDTO> getAllClients() {

        return clientRepository.findAll()
                .stream()
                .map(ClientMapper::toDTO)
                .collect(Collectors.toList());
    }

    /*
     --------------------------------------------------
     UPDATE CLIENT
     --------------------------------------------------
    */
    public ClientResponseDTO updateClient(Long clientId, ClientRequestDto dto) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client not found with id: " + clientId));

        String newPan = normalizePan(dto.getPanId());

        if (!client.getPanId().equals(newPan)
                && clientRepository.existsByPanId(newPan)) {
            throw new DuplicateResourceException(
                    "Another client exists with PAN: " + newPan);
        }

        ClientMapper.updateEntity(client, dto);
        client.setPanId(newPan);

        Client updated = clientRepository.save(client);

        log.info("Client updated with id {}", clientId);

        return ClientMapper.toDTO(updated);
    }

    /*
     --------------------------------------------------
     DELETE CLIENT (SOFT DELETE)
     --------------------------------------------------
    */
    public void deleteClient(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client not found with id: " + clientId));

        client.setStatus(false);
        clientRepository.save(client);

        log.info("Client soft deleted with id {}", clientId);
    }

    /*
     --------------------------------------------------
     GET CLIENT BY PAN
     --------------------------------------------------
    */
    @Transactional(readOnly = true)
    public ClientResponseDTO getClientByPan(String panId) {

        Client client = clientRepository.findByPanId(normalizePan(panId))
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client not found with PAN: " + panId));

        return ClientMapper.toDTO(client);
    }

    /*
     --------------------------------------------------
     HELPER METHOD
     --------------------------------------------------
    */
    private String normalizePan(String pan) {
        return pan.trim().toUpperCase();
    }
}