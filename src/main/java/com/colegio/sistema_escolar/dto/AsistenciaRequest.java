package com.colegio.sistema_escolar.dto;

import com.colegio.sistema_escolar.entity.Asistencia;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AsistenciaRequest {

	@NotNull(message = "El alumno es obligatorio")
	private int alumnoId;

	@NotNull(message = "La fecha es obligatoria")
	private LocalDate fecha;

	@NotNull(message = "El estado es obligatorio")
	private Asistencia.EstadoAsistencia estado;
}
