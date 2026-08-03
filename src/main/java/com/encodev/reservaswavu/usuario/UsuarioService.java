package com.encodev.reservaswavu.usuario;

import com.encodev.reservaswavu.usuario.dto.CrearUsuarioRequest;
import com.encodev.reservaswavu.usuario.dto.UsuarioResponse;

public interface UsuarioService {
    UsuarioResponse crear(CrearUsuarioRequest request);
}
