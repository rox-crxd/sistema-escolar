package com.colegio.sistema_escolar.service;

import com.colegio.sistema_escolar.dto.LibretaNotasResponse;
import com.colegio.sistema_escolar.dto.LibretaNotasResponse.CursoLibretaDTO;
import com.colegio.sistema_escolar.entity.*;
import com.colegio.sistema_escolar.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LibretaService {

	private final AlumnoRepository alumnoRepository;
	private final NotaRepository notaRepository;
	private final AsistenciaRepository asistenciaRepository;

	private static final double NOTA_MINIMA_APROBACION = 11.0;

	// ── LIBRETA COMPLETA
	public LibretaNotasResponse obtenerLibreta(int alumnoId, String anioEscolar) {

		// 1. Obtener alumno
		Alumno alumno = alumnoRepository.findById(alumnoId)
				.orElseThrow(() -> new RuntimeException("Alumno no encontrado con id: " + alumnoId));

		// 2. Obtener todas las notas del año agrupadas por curso
		List<Nota> todasLasNotas = notaRepository.findLibretaCompleta(alumnoId, anioEscolar);
		// 3. Agrupar notas por nombre de curso
		Map<String, List<Nota>> notasPorCurso = todasLasNotas.stream()
				.collect(Collectors.groupingBy(n -> n.getCurso().getNombre()));

		// 4. Construir DTOs por curso
		List<CursoLibretaDTO> cursosDTO = new ArrayList<>();

		for (Map.Entry<String, List<Nota>> entry : notasPorCurso.entrySet()) {

			String nombreCurso = entry.getKey();
			List<Nota> notas = entry.getValue();

			Double n1 = obtenerNota(notas, Nota.Trimestre.PRIMERO);
			Double n2 = obtenerNota(notas, Nota.Trimestre.SEGUNDO);
			Double n3 = obtenerNota(notas, Nota.Trimestre.TERCERO);

			Double promedio = calcularPromedio(n1, n2, n3);
			String estado = promedio != null && promedio >= NOTA_MINIMA_APROBACION ? "APROBADO" : "DESAPROBADO";

			cursosDTO.add(CursoLibretaDTO.builder().cursoNombre(nombreCurso).notaPrimero(n1).notaSegundo(n2)
					.notaTercero(n3).promedioCurso(promedio).estadoCurso(estado).build());
		}

		// Ordenar cursos por nombre
		cursosDTO.sort(Comparator.comparing(CursoLibretaDTO::getCursoNombre));

		// 5. Promedio general (promedio de promedios)
		Double promedioGeneral = cursosDTO.stream().map(CursoLibretaDTO::getPromedioCurso).filter(Objects::nonNull)
				.mapToDouble(Double::doubleValue).average().orElse(0.0);

		promedioGeneral = Math.round(promedioGeneral * 10.0) / 10.0;

		String resultadoFinal = promedioGeneral >= NOTA_MINIMA_APROBACION ? "APROBADO" : "DESAPROBADO";

		// 6. Contar asistencias del año completo
		LocalDate inicio = LocalDate.of(Integer.parseInt(anioEscolar), 1, 1);
		LocalDate fin = LocalDate.of(Integer.parseInt(anioEscolar), 12, 31);

		Integer presentes = asistenciaRepository.contarPorEstado(alumnoId, Asistencia.EstadoAsistencia.PRESENTE, inicio,
				fin);
		Integer tardes = asistenciaRepository.contarPorEstado(alumnoId, Asistencia.EstadoAsistencia.TARDE, inicio, fin);
		Integer faltas = asistenciaRepository.contarPorEstado(alumnoId, Asistencia.EstadoAsistencia.FALTA, inicio, fin);

		// 7. Construir respuesta final
		return LibretaNotasResponse.builder().alumnoId(alumnoId)
				.alumnoNombre(alumno.getNombre() + " " + alumno.getApellido()).alumnoDni(alumno.getDni())
				.grado(alumno.getGrado()).seccion(alumno.getSeccion()).anioEscolar(anioEscolar)
				.totalPresentes(presentes).totalTardes(tardes).totalFaltas(faltas).cursos(cursosDTO)
				.promedioGeneral(promedioGeneral).resultadoFinal(resultadoFinal).build();
	}

	// ── LIBRETA POR TRIMESTRE
	public LibretaNotasResponse obtenerLibretaPorTrimestre(int alumnoId, String anioEscolar, Nota.Trimestre trimestre) {

		Alumno alumno = alumnoRepository.findById(alumnoId)
				.orElseThrow(() -> new RuntimeException("Alumno no encontrado con id: " + alumnoId));

		List<Nota> notas = notaRepository.findByAlumnoIdAndTrimestreAndAnioEscolar(alumnoId, trimestre, anioEscolar);

		List<CursoLibretaDTO> cursosDTO = notas.stream()
				.map(n -> CursoLibretaDTO.builder().cursoNombre(n.getCurso().getNombre())
						.notaPrimero(trimestre == Nota.Trimestre.PRIMERO ? n.getNota() : null)
						.notaSegundo(trimestre == Nota.Trimestre.SEGUNDO ? n.getNota() : null)
						.notaTercero(trimestre == Nota.Trimestre.TERCERO ? n.getNota() : null)
						.promedioCurso(n.getNota())
						.estadoCurso(n.getNota() >= NOTA_MINIMA_APROBACION ? "APROBADO" : "DESAPROBADO").build())
				.sorted(Comparator.comparing(CursoLibretaDTO::getCursoNombre)).collect(Collectors.toList());

		Double promedio = notas.stream().mapToDouble(Nota::getNota).average().orElse(0.0);
		promedio = Math.round(promedio * 10.0) / 10.0;

		return LibretaNotasResponse.builder().alumnoId(alumnoId)
				.alumnoNombre(alumno.getNombre() + " " + alumno.getApellido()).alumnoDni(alumno.getDni())
				.grado(alumno.getGrado()).seccion(alumno.getSeccion()).anioEscolar(anioEscolar).cursos(cursosDTO)
				.promedioGeneral(promedio)
				.resultadoFinal(promedio >= NOTA_MINIMA_APROBACION ? "APROBADO" : "DESAPROBADO").build();
	}

	// ── HELPERS
	private Double obtenerNota(List<Nota> notas, Nota.Trimestre trimestre) {
		return notas.stream().filter(n -> n.getTrimestre() == trimestre).map(Nota::getNota).findFirst().orElse(null);
	}

	private Double calcularPromedio(Double n1, Double n2, Double n3) {
		List<Double> disponibles = new ArrayList<>();
		if (n1 != null)
			disponibles.add(n1);
		if (n2 != null)
			disponibles.add(n2);
		if (n3 != null)
			disponibles.add(n3);
		if (disponibles.isEmpty())
			return null;
		double prom = disponibles.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
		return Math.round(prom * 10.0) / 10.0;
	}

}
