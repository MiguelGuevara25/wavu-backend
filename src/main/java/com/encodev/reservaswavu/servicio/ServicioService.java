package com.encodev.reservaswavu.servicio;

import com.encodev.reservaswavu.servicio.dto.ServicioRequest;
import com.encodev.reservaswavu.servicio.dto.ServicioResponse;
import java.util.List;

public interface ServicioService {
    ServicioResponse crear(ServicioRequest request);
    ServicioResponse obtenerPorId(Long id);
    List<ServicioResponse> listarDeMiNegocio();
}