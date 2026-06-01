package com.colegio.sistema_escolar.controller;

import com.colegio.sistema_escolar.dto.*;
import com.colegio.sistema_escolar.service.NotaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notas")
@RequiredArgsConstructor
public class NotaController {

	private final NotaService notaService;

	@PostMapping
	public ResponseEntity<NotaResponse> registrar(@Valid @RequestBody NotaRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(notaService.registrar(request));
	}

	@GetMapping("/alumno/{alumnoId}")
	public ResponseEntity<List<NotaResponse>> notasDeAlumno(@PathVariable int alumnoId,
			@RequestParam String anioEscolar) {
		return ResponseEntity.ok(notaService.notasDeAlumno(alumnoId, anioEscolar));
	}

	@PutMapping("/{id}")
	public ResponseEntity<NotaResponse> actualizar(@PathVariable int id, @Valid @RequestBody NotaRequest request) {
		return ResponseEntity.ok(notaService.actualizar(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable int id) {
		notaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
