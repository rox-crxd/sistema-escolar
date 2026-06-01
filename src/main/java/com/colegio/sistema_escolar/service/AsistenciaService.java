package com.colegio.sistema_escolar.service;

import com.colegio.sistema_escolar.dto.*;
import com.colegio.sistema_escolar.entity.*;
import com.colegio.sistema_escolar.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AsistenciaService {

	private final AsistenciaRepository asistenciaRepository;
	private final AlumnoRepository alumnoRepository;

	public AsistenciaResponse registrar(AsistenciaRequest request) {
		if (asistenciaRepository.existsByAlumnoIdAndFecha(request.getAlumnoId(), request.getFecha())) {
			throw new RuntimeException("Ya se registró asistencia para ese alumno en esa fecha");
		}

		Alumno alumno = alumnoRepository.findById(request.getAlumnoId())
				.orElseThrow(() -> new RuntimeException("Alumno no encontrado"));

		Asistencia asistencia = Asistencia.builder().alumno(alumno).fecha(request.getFecha())
				.estado(request.getEstado()).build();

		return toResponse(asistenciaRepository.save(asistencia));
	}

	public List<AsistenciaResponse> listarPorAlumno(int alumnoId) {
		return asistenciaRepository.findByAlumnoIdOrderByFechaDesc(alumnoId).stream().map(this::toResponse)
				.collect(Collectors.toList());
	}

	public List<AsistenciaResponse> listarPorFecha(LocalDate fecha) {
		return asistenciaRepository.findByFecha(fecha).stream().map(this::toResponse).collect(Collectors.toList());
	}

	public AsistenciaResponse actualizar(int id, AsistenciaRequest request) {
		Asistencia asistencia = asistenciaRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Asistencia no encontrada con id: " + id));

		asistencia.setEstado(request.getEstado());
		asistencia.setFecha(request.getFecha());

		return toResponse(asistenciaRepository.save(asistencia));
	}

	public void eliminar(int id) {
		if (!asistenciaRepository.existsById(id)) {
			throw new RuntimeException("Asistencia no encontrada con id: " + id);
		}
		asistenciaRepository.deleteById(id);
	}

	private AsistenciaResponse toResponse(Asistencia a) {
		return AsistenciaResponse.builder().id(a.getId()).alumnoId(a.getAlumno().getId())
				.alumnoNombre(a.getAlumno().getNombre() + " " + a.getAlumno().getApellido()).fecha(a.getFecha())
				.estado(a.getEstado()).build();
	}
}
