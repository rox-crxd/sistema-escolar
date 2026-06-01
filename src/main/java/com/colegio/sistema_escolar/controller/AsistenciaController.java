package com.colegio.sistema_escolar.controller;

import com.colegio.sistema_escolar.dto.*;
import com.colegio.sistema_escolar.service.AsistenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/asistencias")
@RequiredArgsConstructor
public class AsistenciaController {

	private final AsistenciaService asistenciaService;

	@PostMapping
	public ResponseEntity<AsistenciaResponse> registrar(@Valid @RequestBody AsistenciaRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(asistenciaService.registrar(request));
	}

	@GetMapping("/alumno/{alumnoId}")
	public ResponseEntity<List<AsistenciaResponse>> porAlumno(@PathVariable int alumnoId) {
		return ResponseEntity.ok(asistenciaService.listarPorAlumno(alumnoId));
	}

	@GetMapping("/fecha")
	public ResponseEntity<List<AsistenciaResponse>> porFecha(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
		return ResponseEntity.ok(asistenciaService.listarPorFecha(fecha));
	}

	@PutMapping("/{id}")
	public ResponseEntity<AsistenciaResponse> actualizar(@PathVariable int id,
			@Valid @RequestBody AsistenciaRequest request) {
		return ResponseEntity.ok(asistenciaService.actualizar(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable int id) {
		asistenciaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
