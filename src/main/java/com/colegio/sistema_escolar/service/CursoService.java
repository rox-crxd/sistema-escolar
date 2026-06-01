package com.colegio.sistema_escolar.service;

import com.colegio.sistema_escolar.dto.*;
import com.colegio.sistema_escolar.entity.*;
import com.colegio.sistema_escolar.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CursoService {

	private final CursoRepository cursoRepository;
	private final UsuarioRepository usuarioRepository;

	public CursoResponse crear(CursoRequest request) {
		if (cursoRepository.existsByNombreAndGradoAndAnioEscolar(request.getNombre(), request.getGrado(),
				request.getAnioEscolar())) {
			throw new RuntimeException("Ya existe el curso '" + request.getNombre() + "' para ese grado y año");
		}
		Curso curso = Curso.builder().nombre(request.getNombre()).grado(request.getGrado())
				.anioEscolar(request.getAnioEscolar()).profesor(obtenerProfesor(request.getProfesorId())).build();

		return toResponse(cursoRepository.save(curso));

	}

	public List<CursoResponse> listarTodos() {
		return cursoRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
	}

	public CursoResponse buscarPorId(int id) {
		return toResponse(cursoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Curso no encontrado con id: " + id)));
	}

	public List<CursoResponse> listarPorGrado(String grado, String anioEscolar) {
		return cursoRepository.findByGradoAndAnioEscolar(grado, anioEscolar).stream().map(this::toResponse)
				.collect(Collectors.toList());
	}

	public CursoResponse actualizar(int id, CursoRequest request) {
		Curso curso = cursoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Curso no encontrado con id: " + id));

		curso.setNombre(request.getNombre());
		curso.setGrado(request.getGrado());
		curso.setAnioEscolar(request.getAnioEscolar());
		curso.setProfesor(obtenerProfesor(request.getProfesorId()));

		return toResponse(cursoRepository.save(curso));
	}

	public void eliminar(int id) {
		if (!cursoRepository.existsById(id)) {
			throw new RuntimeException("Curso no encontrado con id: " + id);
		}
		cursoRepository.deleteById(id);
	}

	private Usuario obtenerProfesor(Integer profesorId) {
		if (profesorId == null)
			return null;
		return usuarioRepository.findById(profesorId)
				.orElseThrow(() -> new RuntimeException("Profesor no encontrado con id: " + profesorId));
	}

	private CursoResponse toResponse(Curso c) {
		String nombreProfesor = c.getProfesor() != null
				? c.getProfesor().getNombre() + " " + c.getProfesor().getApellido()
				: "Sin asignar";
		Integer profesorId = c.getProfesor() != null ? c.getProfesor().getId() : null;

		return CursoResponse.builder().id(c.getId()).nombre(c.getNombre()).grado(c.getGrado())
				.anioEscolar(c.getAnioEscolar()).profesorNombre(nombreProfesor).profesorId(profesorId).build();
	}
}
