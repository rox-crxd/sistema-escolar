package com.colegio.sistema_escolar.entity;

import org.hibernate.annotations.ManyToAny;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notas", uniqueConstraints = @UniqueConstraint(columnNames = { "alumno_id", "curso_id", "trimestre",
		"anio_escolar" }))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Nota {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	@ManyToOne
	@JoinColumn(name = "alumno_id", nullable = false)
	private Alumno alumno;

	@ManyToOne
	@JoinColumn(name = "curso_id", nullable = false)
	private Curso curso;

	@Min(0)
	@Max(20)
	@Column(nullable = false)
	private Double nota;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Trimestre trimestre;

	@Column(nullable = false)
	private String anioEscolar;

	public enum Trimestre {
		PRIMERO, SEGUNDO, TERCERO
	}
}
