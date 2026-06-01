package com.colegio.sistema_escolar.service;

import com.colegio.sistema_escolar.dto.*;
import com.colegio.sistema_escolar.entity.Alumno;
import com.colegio.sistema_escolar.repository.AlumnoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlumnoService {

	private final AlumnoRepository alumnoRepository;

	// ── CREAR
	public AlumnoResponse crear(AlumnoRequest request) {
		if (alumnoRepository.existsByDni(request.getDni())) {
			throw new RuntimeException("Ya existe un alumno con el DNI: " + request.getDni());
		}

		Alumno alumno = Alumno.builder().dni(request.getDni()).nombre(request.getNombre())
				.apellido(request.getApellido()).fechaNacimiento(request.getFechaNacimiento()).grado(request.getGrado())
				.seccion(request.getSeccion()).anioEscolar(request.getAnioEscolar()).activo(true).build();

		return toResponse(alumnoRepository.save(alumno));
	}

	// ── LISTAR TODOS
	public List<AlumnoResponse> listarActivos() {
		return alumnoRepository.findByActivoTrue().stream().map(this::toResponse).collect(Collectors.toList());
	}

	// ── BUSCAR POR ID
	public AlumnoResponse buscarPorId(int id) {
		Alumno alumno = alumnoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Alumno no encontrado con id: " + id));
		return toResponse(alumno);
	}

	// ── BUSCAR POR TEXTO
	public List<AlumnoResponse> buscar(String texto) {
		return alumnoRepository.buscar(texto).stream().map(this::toResponse).collect(Collectors.toList());
	}

	// ── LISTAR POR GRADO
	public List<AlumnoResponse> listarPorGrado(String grado, String anioEscolar) {
		return alumnoRepository.findByGradoAndAnioEscolarAndActivoTrue(grado, anioEscolar).stream()
				.map(this::toResponse).collect(Collectors.toList());
	}

	// ── ACTUALIZAR
	public AlumnoResponse actualizar(int id, AlumnoRequest request) {
		Alumno alumno = alumnoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Alumno no encontrado con id: " + id));

		// Validar que el nuevo DNI no lo use otro alumno
		alumnoRepository.findByDni(request.getDni()).ifPresent(existente -> {
			if (existente.getId() != id) {
				throw new RuntimeException("El DNI " + request.getDni() + " ya está en uso");
			}
		});

		alumno.setDni(request.getDni());
		alumno.setNombre(request.getNombre());
		alumno.setApellido(request.getApellido());
		alumno.setFechaNacimiento(request.getFechaNacimiento());
		alumno.setGrado(request.getGrado());
		alumno.setSeccion(request.getSeccion());
		alumno.setAnioEscolar(request.getAnioEscolar());

		return toResponse(alumnoRepository.save(alumno));
	}

	// ── ELIMINAR LÓGICO
	public void eliminar(int id) {
		Alumno alumno = alumnoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Alumno no encontrado con id: " + id));
		alumno.setActivo(false);
		alumnoRepository.save(alumno);
	}

	// ── MAPPER
	private AlumnoResponse toResponse(Alumno a) {
		return AlumnoResponse.builder().id(a.getId()).dni(a.getDni()).nombre(a.getNombre()).apellido(a.getApellido())
				.fechaNacimiento(a.getFechaNacimiento()).grado(a.getGrado()).seccion(a.getSeccion())
				.anioEscolar(a.getAnioEscolar()).activo(a.getActivo()).build();
	}
}