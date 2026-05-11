package com.libreria.auth.service;

import com.libreria.auth.dto.UsuarioDTO;
import com.libreria.auth.model.Usuario;
import com.libreria.auth.model.Rol;
import com.libreria.auth.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public Usuario registrarUsuario(UsuarioDTO usuarioDTO) {
        try {
            logger.info("Recibido registro de usuario: {}", usuarioDTO);

            if (usuarioDTO == null) {
                throw new RuntimeException("UsuarioDTO es nulo");
            }

            Usuario usuario = new Usuario();
            usuario.setUsername(usuarioDTO.getUsername());
            usuario.setPassword(usuarioDTO.getPassword());
            usuario.setEmail(usuarioDTO.getEmail());
            usuario.setRol(usuarioDTO.getRol() != null ? usuarioDTO.getRol() : Rol.USER);

            logger.info("Guardando usuario: {}", usuario.getUsername());
            Usuario saved = usuarioRepository.save(usuario);
            logger.info("Usuario guardado con ID: {}", saved.getId());

            return saved;
        } catch (Exception e) {
            logger.error("Error al registrar usuario: ", e);
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Override
    public Usuario obtenerUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
    }

    @Override
    public Usuario actualizarUsuario(Long id, UsuarioDTO usuarioDTO) {
        Usuario usuario = obtenerUsuario(id);
        usuario.setUsername(usuarioDTO.getUsername());
        usuario.setPassword(usuarioDTO.getPassword());
        usuario.setEmail(usuarioDTO.getEmail());
        usuario.setRol(usuarioDTO.getRol());
        return usuarioRepository.save(usuario);
    }

    @Override
    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }
}