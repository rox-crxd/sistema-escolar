package com.colegio.sistema_escolar.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LibretaNotasResponse {

	// datos del alumno
	private int alumnoId;
	private String alumnoNombre;
	private String alumnoDni;
	private String grado;
	private String seccion;
	private String anioEscolar;

	// resumen de asistencia
	private Integer totalPresentes;
	private int totalTardes;
	private int totalFaltas;

	// notas por curso
	private List<CursoLibretaDTO> cursos;

	// resultado final
	private Double promedioGeneral;
	private String resultadoFinal; // "APROBADO" o "DESAPROBADO"

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	@Builder
	public static class CursoLibretaDTO {
		private String cursoNombre;
		private Double notaPrimero;
		private Double notaSegundo;
		private Double notaTercero;
		private Double promedioCurso;
		private String estadoCurso; // "APROBADO" o "DESAPROBADO"
	}
}
