package com.colegio.sistema_escolar.dto;

import com.colegio.sistema_escolar.entity.Nota;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotaResponse {

	private int id;
	private int alumnoId;
	private String alumnoNombre;
	private int cursoId;
	private String cursoNombre;
	private Double nota;
	private Nota.Trimestre trimestre;
	private String anioEscolar;
}