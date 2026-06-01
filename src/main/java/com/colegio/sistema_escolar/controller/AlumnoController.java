package com.colegio.sistema_escolar.controller;

import com.colegio.sistema_escolar.dto.*;
import com.colegio.sistema_escolar.service.AlumnoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alumnos")
@RequiredArgsConstructor
public class AlumnoController {

	private final AlumnoService alumnoService;

	@PostMapping
	@PreAuthorize("hasAnyRole('DIRECTOR','PROFESOR')")
	public ResponseEntity<AlumnoResponse> crear(@Valid @RequestBody AlumnoRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(alumnoService.crear(request));
	}

	@GetMapping
	public ResponseEntity<List<AlumnoResponse>> listar() {
		return ResponseEntity.ok(alumnoService.listarActivos());
	}

	@GetMapping("/{id}")
	public ResponseEntity<AlumnoResponse> buscarPorId(@PathVariable int id) {
		return ResponseEntity.ok(alumnoService.buscarPorId(id));
	}

	@GetMapping("/buscar")
	public ResponseEntity<List<AlumnoResponse>> buscar(@RequestParam String texto) {
		return ResponseEntity.ok(alumnoService.buscar(texto));
	}

	@GetMapping("/grado")
	public ResponseEntity<List<AlumnoResponse>> porGrado(@RequestParam String grado, @RequestParam String anioEscolar) {
		return ResponseEntity.ok(alumnoService.listarPorGrado(grado, anioEscolar));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('DIRECTOR','PROFESOR')")
	public ResponseEntity<AlumnoResponse> actualizar(@PathVariable int id, @Valid @RequestBody AlumnoRequest request) {
		return ResponseEntity.ok(alumnoService.actualizar(id, request));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('DIRECTOR')")
	public ResponseEntity<Void> eliminar(@PathVariable int id) {
		alumnoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
