package com.colegio.sistema_escolar.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.colegio.sistema_escolar.dto.CursoRequest;
import com.colegio.sistema_escolar.dto.CursoResponse;
import com.colegio.sistema_escolar.service.CursoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
public class CursoController {

	private final CursoService cursoService;

	@PostMapping
	@PreAuthorize("hasRole('DIRECTOR')")
	public ResponseEntity<CursoResponse> crear(@Valid @RequestBody CursoRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(cursoService.crear(request));
	}

	@GetMapping
	public ResponseEntity<List<CursoResponse>> listar() {
		return ResponseEntity.ok(cursoService.listarTodos());
	}

	@GetMapping("/{id}")
	public ResponseEntity<CursoResponse> buscarPorId(@PathVariable int id) {
		return ResponseEntity.ok(cursoService.buscarPorId(id));
	}

	@GetMapping("/grado")
	public ResponseEntity<List<CursoResponse>> porGrado(@RequestParam String grado, @RequestParam String anioEscolar) {
		return ResponseEntity.ok(cursoService.listarPorGrado(grado, anioEscolar));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('DIRECTOR')")
	public ResponseEntity<CursoResponse> actualizar(@PathVariable int id, @Valid @RequestBody CursoRequest request) {
		return ResponseEntity.ok(cursoService.actualizar(id, request));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('DIRECTOR')")
	public ResponseEntity<Void> eliminar(@PathVariable int id) {
		cursoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}

}
