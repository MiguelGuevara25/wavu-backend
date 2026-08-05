package com.encodev.reservaswavu.client;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.business.BusinessRepository;
import com.encodev.reservaswavu.client.dto.ClientRequest;
import com.encodev.reservaswavu.client.dto.ClientResponse;
import com.encodev.reservaswavu.shared.exception.ResourceNotFoundException;
import com.encodev.reservaswavu.shared.security.UsuarioActualProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final BusinessRepository businessRepository;
    private final ClientMapper clientMapper;
    private final UsuarioActualProvider usuarioActualProvider;

    @Override
    public ClientResponse crear(ClientRequest request) {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Negocio no encontrado con id: " + businessId));

        boolean yaExiste = clientRepository
                .findByBusinessIdAndTelefono(businessId, request.telefono())
                .isPresent();
        if (yaExiste) {
            throw new IllegalArgumentException("Ya existe un cliente con ese teléfono en este negocio");
        }

        Client client = clientMapper.toEntity(request, business);
        Client guardado = clientRepository.save(client);
        return clientMapper.toResponse(guardado);
    }

    @Override
    public List<ClientResponse> listarDeMiNegocio() {
        Long businessId = usuarioActualProvider.obtenerBusinessIdActual();
        return clientRepository.findByBusinessId(businessId).stream()
                .map(clientMapper::toResponse)
                .toList();
    }
}
