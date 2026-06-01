package com.colegio.sistema_escolar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioResponse {

	private int id;
	private String dni;
	private String nombre;
	private String apellido;
	private String rol;
	private Boolean activo;
}
