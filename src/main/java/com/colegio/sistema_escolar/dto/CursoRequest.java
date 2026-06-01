package com.colegio.sistema_escolar.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CursoRequest {

	@NotBlank(message = "El nombre del curso es obligatorio")
	private String nombre;

	@NotBlank(message = "El grado es obligatorio")
	private String grado;

	@NotBlank(message = "El año escolar es obligatorio")
	private String anioEscolar;

	private Integer profesorId; // Opcional al crear

}
