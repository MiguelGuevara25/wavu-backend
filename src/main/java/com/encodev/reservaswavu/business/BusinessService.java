package com.encodev.reservaswavu.business;

import com.encodev.reservaswavu.business.dto.BusinessRequest;
import com.encodev.reservaswavu.business.dto.BusinessResponse;

import java.util.List;

public interface BusinessService {
    BusinessResponse crear(BusinessRequest request);
    BusinessResponse obtenerPorId(Long id);
    List<BusinessResponse> listarTodos();
}
