package com.colegio.sistema_escolar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CursoResponse {

	private int id;
	private String nombre;
	private String grado;
	private String anioEscolar;
	private String profesorNombre;
	private Integer profesorId;
}
