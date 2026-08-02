package com.encodev.reservaswavu.business;

import com.encodev.reservaswavu.business.dto.BusinessRequest;
import com.encodev.reservaswavu.business.dto.BusinessResponse;
import com.encodev.reservaswavu.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessServiceImpl implements BusinessService{
    private final BusinessRepository businessRepository;
    private final BusinessMapper businessMapper;

    @Override
    public BusinessResponse crear(BusinessRequest request) {
        Business business = businessMapper.toEntity(request);
        Business guardado = businessRepository.save(business);
        return businessMapper.toResponse(guardado);
    }

    @Override
    public BusinessResponse obtenerPorId(Long id) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Negocio no encontrado con id: " + id));
        return businessMapper.toResponse(business);
    }

    @Override
    public List<BusinessResponse> listarTodos() {
        return businessRepository.findAll().stream()
                .map(businessMapper::toResponse)
                .toList();
    }
}
