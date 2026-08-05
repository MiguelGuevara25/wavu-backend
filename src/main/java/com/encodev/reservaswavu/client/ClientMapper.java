package com.encodev.reservaswavu.client;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.client.dto.ClientRequest;
import com.encodev.reservaswavu.client.dto.ClientResponse;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequest request, Business business) {
        return Client.builder()
                .nombre(request.nombre())
                .telefono(request.telefono())
                .business(business)
                .build();
    }

    public ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getNombre(),
                client.getTelefono(),
                client.getBusiness().getId(),
                client.getFechaCreacion()
        );
    }
}
