package com.colegio.sistema_escolar.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlumnoResponse {

	private int id;
	private String dni;
	private String nombre;
	private String apellido;
	private LocalDate fechaNacimiento;
	private String grado;
	private String seccion;
	private String anioEscolar;
	private Boolean activo;
}
