package com.colegio.sistema_escolar.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.colegio.sistema_escolar.entity.Nota;

public interface NotaRepository extends JpaRepository<Nota, Integer> {

	// Verificar si ya existe nota para ese alumno/curso/trimestre
	boolean existsByAlumnoIdAndCursoIdAndTrimestreAndAnioEscolar(int alumnoId, int cursoId, Nota.Trimestre trimestre,
			String anioEscolar);

	// Notas de un alumno en un año
	List<Nota> findByAlumnoIdAndAnioEscolar(int alumnoId, String anioEscolar);

	// Notas de un alumno por trimestre
	List<Nota> findByAlumnoIdAndTrimestreAndAnioEscolar(int alumnoId, Nota.Trimestre trimestre, String anioEscolar);

	// Para la libreta completa de un alumno
	@Query("SELECT n FROM Nota n " + "JOIN FETCH n.curso " + "WHERE n.alumno.id = :alumnoId "
			+ "AND n.anioEscolar = :anio " + "ORDER BY n.curso.nombre, n.trimestre")
	List<Nota> findLibretaCompleta(@Param("alumnoId") int alumnoId, @Param("anio") String anio);

	Optional<Nota> findByAlumnoIdAndCursoIdAndTrimestreAndAnioEscolar(int alumnoId, int cursoId,
			Nota.Trimestre trimestre, String anioEscolar);
}
