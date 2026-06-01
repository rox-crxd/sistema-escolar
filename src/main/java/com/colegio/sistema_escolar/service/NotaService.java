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
public class NotaService {

	private final NotaRepository notaRepository;
	private final AlumnoRepository alumnoRepository;
	private final CursoRepository cursoRepository;

	public NotaResponse registrar(NotaRequest request) {
		// Validar duplicado
		if (notaRepository.existsByAlumnoIdAndCursoIdAndTrimestreAndAnioEscolar(request.getAlumnoId(),
				request.getCursoId(), request.getTrimestre(), request.getAnioEscolar())) {
			throw new RuntimeException("Ya existe una nota registrada para ese alumno, " + "curso y trimestre");
		}

		Alumno alumno = alumnoRepository.findById(request.getAlumnoId())
				.orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

		Curso curso = cursoRepository.findById(request.getCursoId())
				.orElseThrow(() -> new RuntimeException("Curso no encontrado"));

		Nota nota = Nota.builder().alumno(alumno).curso(curso).nota(request.getNota()).trimestre(request.getTrimestre())
				.anioEscolar(request.getAnioEscolar()).build();

		return toResponse(notaRepository.save(nota));
	}

	public List<NotaResponse> notasDeAlumno(int alumnoId, String anioEscolar) {
		return notaRepository.findByAlumnoIdAndAnioEscolar(alumnoId, anioEscolar).stream().map(this::toResponse)
				.collect(Collectors.toList());
	}

	public NotaResponse actualizar(int id, NotaRequest request) {
		Nota nota = notaRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Nota no encontrada con id: " + id));

		// Verificar que no haya otra nota con los mismos datos
		notaRepository.findByAlumnoIdAndCursoIdAndTrimestreAndAnioEscolar(request.getAlumnoId(), request.getCursoId(),
				request.getTrimestre(), request.getAnioEscolar()).ifPresent(existente -> {
					if (existente.getId() != id) {
						throw new RuntimeException("Ya existe una nota para ese trimestre");
					}
				});

		nota.setNota(request.getNota());
		nota.setTrimestre(request.getTrimestre());

		return toResponse(notaRepository.save(nota));
	}

	public void eliminar(int id) {
		if (!notaRepository.existsById(id)) {
			throw new RuntimeException("Nota no encontrada con id: " + id);
		}
		notaRepository.deleteById(id);
	}

	private NotaResponse toResponse(Nota n) {
		return NotaResponse.builder().id(n.getId()).alumnoId(n.getAlumno().getId())
				.alumnoNombre(n.getAlumno().getNombre() + " " + n.getAlumno().getApellido())
				.cursoId(n.getCurso().getId()).cursoNombre(n.getCurso().getNombre()).nota(n.getNota())
				.trimestre(n.getTrimestre()).anioEscolar(n.getAnioEscolar()).build();
	}
}
