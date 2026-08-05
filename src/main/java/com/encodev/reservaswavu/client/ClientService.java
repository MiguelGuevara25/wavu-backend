package com.encodev.reservaswavu.client;

import com.encodev.reservaswavu.client.dto.ClientRequest;
import com.encodev.reservaswavu.client.dto.ClientResponse;
import java.util.List;

public interface ClientService {
    ClientResponse crear(ClientRequest request);
    List<ClientResponse> listarDeMiNegocio();
}
