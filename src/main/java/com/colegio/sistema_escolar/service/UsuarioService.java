package com.colegio.sistema_escolar.service;

import com.colegio.sistema_escolar.dto.*;
import com.colegio.sistema_escolar.entity.Usuario;
import com.colegio.sistema_escolar.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioResponse crear(UsuarioRequest request) {
		if (usuarioRepository.existsByDni(request.getDni())) {
			throw new RuntimeException("Ya existe un usuario con el DNI: " + request.getDni());
		}

		Usuario usuario = Usuario.builder().dni(request.getDni()).nombre(request.getNombre())
				.apellido(request.getApellido()).password(passwordEncoder.encode(request.getPassword()))
				.rol(request.getRol()).activo(true).build();

		return toResponse(usuarioRepository.save(usuario));
	}

	public List<UsuarioResponse> listarActivos() {
		return usuarioRepository.findAll().stream().filter(Usuario::getActivo).map(this::toResponse)
				.collect(Collectors.toList());
	}

	public UsuarioResponse buscarPorId(int id) {
		return toResponse(usuarioRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id)));
	}

	public UsuarioResponse actualizar(int id, UsuarioRequest request) {
		Usuario usuario = usuarioRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));

		usuarioRepository.findByDni(request.getDni()).ifPresent(existente -> {
			if (existente.getId() != id) {
				throw new RuntimeException("El DNI " + request.getDni() + " ya está en uso");
			}
		});

		usuario.setDni(request.getDni());
		usuario.setNombre(request.getNombre());
		usuario.setApellido(request.getApellido());
		usuario.setPassword(passwordEncoder.encode(request.getPassword()));
		usuario.setRol(request.getRol());

		return toResponse(usuarioRepository.save(usuario));
	}

	public void eliminar(int id) {
		Usuario usuario = usuarioRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
		usuario.setActivo(false);
		usuarioRepository.save(usuario);
	}

	private UsuarioResponse toResponse(Usuario u) {
		return UsuarioResponse.builder().id(u.getId()).dni(u.getDni()).nombre(u.getNombre()).apellido(u.getApellido())
				.rol(u.getRol().name()).activo(u.getActivo()).build();
	}
}
