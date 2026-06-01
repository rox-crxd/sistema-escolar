package com.colegio.sistema_escolar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.colegio.sistema_escolar.entity.Curso;

public interface CursoRepository extends JpaRepository<Curso, Integer> {

	boolean existsByNombreAndGradoAndAnioEscolar(String nombre, String grado, String anioEscolar);

	List<Curso> findByGradoAndAnioEscolar(String grado, String anioEscolar);

	List<Curso> findByProfesorId(int profesorId);

}
