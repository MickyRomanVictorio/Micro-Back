package com.galaxy.sgfc.service;

import com.galaxy.sgfc.domain.usuarios.Usuario;
import com.galaxy.sgfc.repository.UsuarioRepository;
import com.galaxy.sgfc.web.AuthController.LoginRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContext;
import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;

    public Usuario login(LoginRequest loginRequest, HttpServletRequest request) {
        // 1. Autenticar (esta es la lógica que estaba en el controlador)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // 2. Crear un contexto de seguridad vacío
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        // 3. Poner nuestra autenticación en ese contexto
        context.setAuthentication(authentication);

        // 4. Actualizar el SecurityContextHolder
        SecurityContextHolder.setContext(context);

        // 5. ¡LA LÍNEA CLAVE! Obtener/Crear la sesión HTTP
        HttpSession session = request.getSession(true);

        // 6. ¡LA LÍNEA MÁGICA! Guardar manualmente el contexto en la sesión
        session.setAttribute(SPRING_SECURITY_CONTEXT_KEY, context);

        // 7. Devolver el usuario
        return usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado post-autenticación"));
    }
}