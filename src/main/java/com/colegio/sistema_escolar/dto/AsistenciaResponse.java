package com.colegio.sistema_escolar.dto;

import com.colegio.sistema_escolar.entity.Asistencia;
import lombok.*;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AsistenciaResponse {

	private int id;
	private int alumnoId;
	private String alumnoNombre;
	private LocalDate fecha;
	private Asistencia.EstadoAsistencia estado;
}
