package com.colegio.sistema_escolar.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.colegio.sistema_escolar.entity.Asistencia;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

	boolean existsByAlumnoIdAndFecha(int alumnoId, LocalDate fecha);

	List<Asistencia> findByAlumnoIdOrderByFechaDesc(int alumnoId);

	List<Asistencia> findByFecha(LocalDate fecha);

	// Contar asistencias por estado para la libreta
	@Query("SELECT COUNT(a) FROM Asistencia a " + "WHERE a.alumno.id = :alumnoId " + "AND a.estado = :estado "
			+ "AND a.fecha BETWEEN :inicio AND :fin")
	int contarPorEstado(@Param("alumnoId") int alumnoId, @Param("estado") Asistencia.EstadoAsistencia estado,
			@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

}
