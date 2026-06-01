package com.colegio.sistema_escolar.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.colegio.sistema_escolar.entity.Alumno;

import java.util.List;
import java.util.Optional;

public interface AlumnoRepository extends JpaRepository<Alumno, Integer> {

	Optional<Alumno> findByDni(String dni);

	boolean existsByDni(String dni);

	// Buscar por nombre o apellido(búsqueda rápida)
	@Query("SELECT a FROM Alumno a WHERE " + "LOWER(a.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR "
			+ "LOWER(a.apellido) LIKE LOWER(CONCAT('%', :texto, '%')) OR " + "a.dni LIKE CONCAT('%', :texto, '%')")
	List<Alumno> buscar(@Param("texto") String texto);

	// Alumno por grado y año
	List<Alumno> findByGradoAndAnioEscolarAndActivoTrue(String grado, String anioEscolar);

	// Todos los activos
	List<Alumno> findByActivoTrue();

}
