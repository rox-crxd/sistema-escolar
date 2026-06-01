package com.colegio.sistema_escolar.config;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.colegio.sistema_escolar.repository.UsuarioRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

	private final UsuarioRepository usuarioRepository;

	@Override
	public UserDetails loadUserByUsername(String dni) throws UsernameNotFoundException {
		com.colegio.sistema_escolar.entity.Usuario usuario = usuarioRepository.findByDni(dni)
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con DNI: " + dni));

		if (!usuario.getActivo()) {
			throw new UsernameNotFoundException("Usuario inactivo");
		}

		return new org.springframework.security.core.userdetails.User(usuario.getDni(), usuario.getPassword(),
				List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name())));
	}
}
