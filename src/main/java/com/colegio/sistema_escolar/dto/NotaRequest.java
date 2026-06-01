package com.colegio.sistema_escolar.dto;

import com.colegio.sistema_escolar.entity.Nota;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class NotaRequest {

	@NotNull(message = "El alumno es obligatorio")
	private int alumnoId;

	@NotNull(message = "El curso es obligatorio")
	private int cursoId;

	@NotNull(message = "La nota es obligatoria")
	@Min(value = 0, message = "La nota mínima es 0")
	@Max(value = 20, message = "La nota máxima es 20")
	private Double nota;

	@NotNull(message = "El trimestre es obligatorio")
	private Nota.Trimestre trimestre;

	@NotBlank(message = "El año escolar es obligatorio")
	private String anioEscolar;
}
