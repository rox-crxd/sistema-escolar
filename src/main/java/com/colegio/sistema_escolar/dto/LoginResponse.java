package com.colegio.sistema_escolar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

	private String token;
	private String dni;
	private String nombre;
	private String apellido;
	private String rol;
}
