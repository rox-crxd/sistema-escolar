package com.colegio.sistema_escolar.controller;

import com.colegio.sistema_escolar.dto.LibretaNotasResponse;
import com.colegio.sistema_escolar.entity.Nota;
import com.colegio.sistema_escolar.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/libreta")
@RequiredArgsConstructor
public class LibretaController {

	private final LibretaService libretaService;
	private final PdfLibretaService pdfLibretaService;

	// -JSON: libreta completa del año
	@GetMapping("/{alumnoId}")
	public ResponseEntity<LibretaNotasResponse> libretaCompleta(@PathVariable int alumnoId,
			@RequestParam String anioEscolar) {
		return ResponseEntity.ok(libretaService.obtenerLibreta(alumnoId, anioEscolar));
	}

	// ── JSON: libreta por trimestre
	@GetMapping("/{alumnoId}/trimestre/{trimestre}")
	public ResponseEntity<LibretaNotasResponse> libretaTrimestre(@PathVariable int alumnoId,
			@PathVariable Nota.Trimestre trimestre, @RequestParam String anioEscolar) {
		return ResponseEntity.ok(libretaService.obtenerLibretaPorTrimestre(alumnoId, anioEscolar, trimestre));
	}

	// -PDF: Libreta completa
	@GetMapping("/{alumnoId}/pdf")
	public ResponseEntity<byte[]> descargarPdfCompleto(@PathVariable int alumnoId, @RequestParam String anioEscolar) {

		LibretaNotasResponse libreta = libretaService.obtenerLibreta(alumnoId, anioEscolar);

		byte[] pdf = pdfLibretaService.generarPdf(libreta, "LIBRETA DE NOTAS - AÑO COMPLETO");

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"attachment; filename=\"libreta_" + libreta.getAlumnoDni() + "_" + anioEscolar + ".pdf\"")
				.contentType(MediaType.APPLICATION_PDF).body(pdf);
	}

	// -PDF: libreta 1er trimestre
	@GetMapping("/{alumnoId}/pdf/trimestre/{trimestre}")
	public ResponseEntity<byte[]> descargarPdfTrimestre(@PathVariable int alumnoId,
			@PathVariable Nota.Trimestre trimestre, @RequestParam String anioEscolar) {
		LibretaNotasResponse libreta = libretaService.obtenerLibretaPorTrimestre(alumnoId, anioEscolar, trimestre);
		String tituloTrimestre = switch (trimestre) {
		case PRIMERO -> "1ER TRIMESTRE";
		case SEGUNDO -> "2DO TRIMESTRE";
		case TERCERO -> "3ER TRIMESTRE";
		};

		byte[] pdf = pdfLibretaService.generarPdf(libreta, "LIBRETA DE NOTAS — " + tituloTrimestre);

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"attachment; filename=\"libreta_" + libreta.getAlumnoDni() + "_"
								+ trimestre.name().toLowerCase() + "_" + anioEscolar + ".pdf\"")
				.contentType(MediaType.APPLICATION_PDF).body(pdf);
	}

}
