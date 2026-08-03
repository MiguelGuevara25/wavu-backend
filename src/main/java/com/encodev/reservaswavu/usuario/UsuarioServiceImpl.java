package com.encodev.reservaswavu.usuario;

import com.encodev.reservaswavu.business.Business;
import com.encodev.reservaswavu.business.BusinessRepository;
import com.encodev.reservaswavu.professional.Professional;
import com.encodev.reservaswavu.professional.ProfessionalRepository;
import com.encodev.reservaswavu.shared.exception.ResourceNotFoundException;
import com.encodev.reservaswavu.usuario.dto.CrearUsuarioRequest;
import com.encodev.reservaswavu.usuario.dto.UsuarioResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BusinessRepository businessRepository;
    private final ProfessionalRepository professionalRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;

    @Override
    public UsuarioResponse crear(CrearUsuarioRequest request) {
        Business business = null;
        if (request.businessId() != null) {
            business = businessRepository.findById(request.businessId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Negocio no encontrado con id: " + request.businessId()));
        }

        Professional professional = null;
        if (request.professionalId() != null) {
            professional = professionalRepository.findById(request.professionalId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Profesional no encontrado con id: " + request.professionalId()));
        }

        Usuario usuario = Usuario.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .rol(request.rol())
                .business(business)
                .professional(professional)
                .build();

        Usuario guardado = usuarioRepository.save(usuario);
        return usuarioMapper.toResponse(guardado);
    }
}
