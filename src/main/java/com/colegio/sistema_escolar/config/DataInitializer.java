package com.colegio.sistema_escolar.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.colegio.sistema_escolar.entity.Usuario;
import com.colegio.sistema_escolar.service.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

	private final AuthService authService;

	@Override
	public void run(String... args) {
		// crear el director si no existe
		authService.crearUsuarioInicial("12345678", "Luis", "García", "director123", Usuario.Rol.DIRECTOR);

		log.info("Usuario director listo - DNI: 12345678 / Pass: director123");
	}

}
