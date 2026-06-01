package com.colegio.sistema_escolar.controller;

import com.colegio.sistema_escolar.dto.*;
import com.colegio.sistema_escolar.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DIRECTOR')")
public class UsuarioController {

	private final UsuarioService usuarioService;

	@PostMapping
	public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
	}

	@GetMapping
	public ResponseEntity<List<UsuarioResponse>> listar() {
		return ResponseEntity.ok(usuarioService.listarActivos());
	}

	@GetMapping("/{id}")
	public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable int id) {
		return ResponseEntity.ok(usuarioService.buscarPorId(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<UsuarioResponse> actualizar(@PathVariable int id,
			@Valid @RequestBody UsuarioRequest request) {
		return ResponseEntity.ok(usuarioService.actualizar(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable int id) {
		usuarioService.eliminar(id);
		return ResponseEntity.noContent().build();
	}

}
