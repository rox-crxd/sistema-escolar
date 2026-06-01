package com.colegio.sistema_escolar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AlumnoRequest {

	@NotBlank(message = "El DNI es obligatorio")
	@Size(min = 8, max = 8, message = "El DNI debe tener 8 dígitos")
	@Pattern(regexp = "\\d{8}", message = "El DNI solo debe contener números")
	private String dni;

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 100)
	private String nombre;

	@NotBlank(message = "El apellido es obligatorio")
	@Size(max = 100)
	private String apellido;

	@NotNull(message = "La fecha de nacimiento es obligatoria")
	private java.time.LocalDate fechaNacimiento;

	@NotBlank(message = "El grado es obligatorio")
	private String grado;

	@NotBlank(message = "La sección es obligatoria")
	private String seccion;

	@NotBlank(message = "El año escolar es obligatorio")
	private String anioEscolar;
}
