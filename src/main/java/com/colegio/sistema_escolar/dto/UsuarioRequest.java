package com.colegio.sistema_escolar.dto;

import com.colegio.sistema_escolar.entity.Usuario;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UsuarioRequest {

	@NotBlank(message = "El DNI es obligatorio")
	@Size(min = 8, max = 8, message = "El DNI debe tener 8 dígitos")
	@Pattern(regexp = "\\d{8}", message = "El DNI solo debe contener números")
	private String dni;

	@NotBlank(message = "El nombre es obligatorio")
	private String nombre;

	@NotBlank(message = "El apellido es obligatorio")
	private String apellido;

	@NotBlank(message = "La contraseña es obligatoria")
	@Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
	private String password;

	@NotNull(message = "El rol es obligatorio")
	private Usuario.Rol rol;
}
