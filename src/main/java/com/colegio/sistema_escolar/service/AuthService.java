package com.colegio.sistema_escolar.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.colegio.sistema_escolar.config.JwtUtil;
import com.colegio.sistema_escolar.dto.LoginRequest;
import com.colegio.sistema_escolar.dto.LoginResponse;
import com.colegio.sistema_escolar.entity.Usuario;
import com.colegio.sistema_escolar.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final UsuarioRepository usuarioRepository;
	private final JwtUtil jwtUtil;
	private final PasswordEncoder passwordEncoder;

	public LoginResponse login(LoginRequest request) {
		// 1. Autenticar con Spring Security
		authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getDni(), request.getPassword()));

		// 2. Buscar el usuario en BD
		Usuario usuario = usuarioRepository.findByDni(request.getDni())
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

		// 3. Generar token JWT
		String token = jwtUtil.generarToken(usuario.getDni(), usuario.getRol().name());

		// 4. Retornar respuesta con token y datos
		return new LoginResponse(token, usuario.getDni(), usuario.getNombre(), usuario.getApellido(),
				usuario.getRol().name());
	}

	// Para crear el primer usuario director desde código
	public void crearUsuarioInicial(String dni, String nombre, String apellido, String password, Usuario.Rol rol) {
		if (!usuarioRepository.existsByDni(dni)) {
			Usuario u = Usuario.builder().dni(dni).nombre(nombre).apellido(apellido)
					.password(passwordEncoder.encode(password)).rol(rol).activo(true).build();
			usuarioRepository.save(u);
		}
	}
}
