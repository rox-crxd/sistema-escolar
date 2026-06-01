package com.colegio.sistema_escolar.service;

import com.colegio.sistema_escolar.dto.LibretaNotasResponse;
import com.colegio.sistema_escolar.dto.LibretaNotasResponse.CursoLibretaDTO;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;

@Service
@RequiredArgsConstructor
public class PdfLibretaService {

	// Colores institucionales
	private static final BaseColor COLOR_CABECERA = new BaseColor(83, 74, 183); // Morado
	private static final BaseColor COLOR_APROBADO = new BaseColor(29, 158, 117); // Verde
	private static final BaseColor COLOR_DESAPROBADO = new BaseColor(216, 90, 48); // Rojo/Naranja
	private static final BaseColor COLOR_FILA_PAR = new BaseColor(238, 237, 254); // Morado muy claro
	private static final BaseColor COLOR_TEXTO_BLANCO = BaseColor.WHITE;

	public byte[] generarPdf(LibretaNotasResponse libreta, String titulo) {
		try {
			Document doc = new Document(PageSize.A4, 40, 40, 60, 40);
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			PdfWriter.getInstance(doc, out);
			doc.open();

			agregarEncabezado(doc, libreta, titulo);
			agregarDatosAlumno(doc, libreta);
			agregarTablaNotas(doc, libreta);
			agregarResumenAsistencia(doc, libreta);
			agregarResultadoFinal(doc, libreta);

			doc.close();
			return out.toByteArray();

		} catch (Exception e) {
			throw new RuntimeException("Error al generar el PDF: " + e.getMessage());
		}
	}

	// ── ENCABEZADO
	private void agregarEncabezado(Document doc, LibretaNotasResponse libreta, String titulo) throws DocumentException {

		Font fTitulo = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, COLOR_TEXTO_BLANCO);
		Font fSub = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, COLOR_TEXTO_BLANCO);

		PdfPTable header = new PdfPTable(1);
		header.setWidthPercentage(100);

		PdfPCell cell = new PdfPCell();
		cell.setBackgroundColor(COLOR_CABECERA);
		cell.setBorder(Rectangle.NO_BORDER);
		cell.setPadding(14);

		Paragraph p = new Paragraph();
		p.add(new Phrase("INSTITUCIÓN EDUCATIVA\n", fSub));
		p.add(new Phrase(titulo + "\n", fTitulo));
		p.add(new Phrase("Año Escolar: " + libreta.getAnioEscolar(), fSub));
		p.setAlignment(Element.ALIGN_CENTER);
		cell.addElement(p);
		header.addCell(cell);

		doc.add(header);
		doc.add(Chunk.NEWLINE);
	}

	// ── DATOS DEL ALUMNO
	private void agregarDatosAlumno(Document doc, LibretaNotasResponse libreta) throws DocumentException {

		Font fLabel = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.DARK_GRAY);
		Font fValor = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);

		PdfPTable tabla = new PdfPTable(4);
		tabla.setWidthPercentage(100);
		tabla.setWidths(new float[] { 1.5f, 2.5f, 1.2f, 1.8f });
		tabla.setSpacingAfter(10);

		agregarCeldaDato(tabla, "Apellidos y Nombres:", libreta.getAlumnoNombre(), fLabel, fValor);
		agregarCeldaDato(tabla, "DNI:", libreta.getAlumnoDni(), fLabel, fValor);
		agregarCeldaDato(tabla, "Grado:", libreta.getGrado(), fLabel, fValor);
		agregarCeldaDato(tabla, "Sección:", libreta.getSeccion(), fLabel, fValor);

		doc.add(tabla);
	}

	// ── TABLA DE NOTAS
	private void agregarTablaNotas(Document doc, LibretaNotasResponse libreta) throws DocumentException {

		Font fCabecera = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COLOR_TEXTO_BLANCO);
		Font fCuerpo = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);
		Font fAprobado = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, COLOR_APROBADO);
		Font fDesapro = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, COLOR_DESAPROBADO);

		PdfPTable tabla = new PdfPTable(7);
		tabla.setWidthPercentage(100);
		tabla.setWidths(new float[] { 3f, 1.2f, 1.2f, 1.2f, 1.3f, 1.5f, 1.5f });
		tabla.setSpacingBefore(5);
		tabla.setSpacingAfter(10);

		// Cabecera
		String[] cabeceras = { "Curso", "1er Trim.", "2do Trim.", "3er Trim.", "Promedio", "Estado", "" };
		for (String cab : cabeceras) {
			PdfPCell c = new PdfPCell(new Phrase(cab, fCabecera));
			c.setBackgroundColor(COLOR_CABECERA);
			c.setHorizontalAlignment(Element.ALIGN_CENTER);
			c.setPadding(6);
			c.setBorderColor(BaseColor.WHITE);
			tabla.addCell(c);
		}

		// Filas de cursos
		int fila = 0;
		for (CursoLibretaDTO curso : libreta.getCursos()) {
			BaseColor bgFila = (fila % 2 == 0) ? BaseColor.WHITE : COLOR_FILA_PAR;

			agregarCeldaNota(tabla, curso.getCursoNombre(), fCuerpo, bgFila, Element.ALIGN_LEFT);
			agregarCeldaNota(tabla, formatNota(curso.getNotaPrimero()), fCuerpo, bgFila, Element.ALIGN_CENTER);
			agregarCeldaNota(tabla, formatNota(curso.getNotaSegundo()), fCuerpo, bgFila, Element.ALIGN_CENTER);
			agregarCeldaNota(tabla, formatNota(curso.getNotaTercero()), fCuerpo, bgFila, Element.ALIGN_CENTER);
			agregarCeldaNota(tabla, formatNota(curso.getPromedioCurso()), fCuerpo, bgFila, Element.ALIGN_CENTER);

			boolean aprobado = "APROBADO".equals(curso.getEstadoCurso());
			Font fEstado = aprobado ? fAprobado : fDesapro;
			agregarCeldaNota(tabla, curso.getEstadoCurso(), fEstado, bgFila, Element.ALIGN_CENTER);

			// Celda indicador visual
			PdfPCell indicador = new PdfPCell();
			indicador.setBackgroundColor(aprobado ? COLOR_APROBADO : COLOR_DESAPROBADO);
			indicador.setBorder(Rectangle.NO_BORDER);
			indicador.setFixedHeight(22f);
			tabla.addCell(indicador);

			fila++;
		}

		// Fila de promedio general
		PdfPCell cPromLabel = new PdfPCell(
				new Phrase("PROMEDIO GENERAL", new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, COLOR_TEXTO_BLANCO)));
		cPromLabel.setColspan(4);
		cPromLabel.setBackgroundColor(COLOR_CABECERA);
		cPromLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
		cPromLabel.setPadding(6);
		tabla.addCell(cPromLabel);

		String pg = libreta.getPromedioGeneral() != null ? String.format("%.1f", libreta.getPromedioGeneral()) : "--";
		PdfPCell cProm = new PdfPCell(
				new Phrase(pg, new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COLOR_TEXTO_BLANCO)));
		cProm.setBackgroundColor(COLOR_CABECERA);
		cProm.setHorizontalAlignment(Element.ALIGN_CENTER);
		cProm.setPadding(6);
		tabla.addCell(cProm);

		PdfPCell cEst = new PdfPCell();
		cEst.setColspan(2);
		cEst.setBackgroundColor("APROBADO".equals(libreta.getResultadoFinal()) ? COLOR_APROBADO : COLOR_DESAPROBADO);
		cEst.setBorder(Rectangle.NO_BORDER);
		tabla.addCell(cEst);

		doc.add(tabla);
	}

	// ── RESUMEN ASISTENCIA
	private void agregarResumenAsistencia(Document doc, LibretaNotasResponse libreta) throws DocumentException {

		if (libreta.getTotalPresentes() == null)
			return;

		Font fTitulo = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COLOR_CABECERA);
		Font fLabel = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.DARK_GRAY);
		Font fValor = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);

		doc.add(new Paragraph("REGISTRO DE ASISTENCIA", fTitulo));
		doc.add(Chunk.NEWLINE);

		PdfPTable tabla = new PdfPTable(6);
		tabla.setWidthPercentage(60);
		tabla.setHorizontalAlignment(Element.ALIGN_LEFT);
		tabla.setSpacingAfter(10);

		agregarCeldaDato(tabla, "Presentes:", String.valueOf(libreta.getTotalPresentes()), fLabel, fValor);
		agregarCeldaDato(tabla, "Tardanzas:", String.valueOf(libreta.getTotalTardes()), fLabel, fValor);
		agregarCeldaDato(tabla, "Faltas:", String.valueOf(libreta.getTotalFaltas()), fLabel, fValor);

		doc.add(tabla);
	}

	// ── RESULTADO FINAL
	private void agregarResultadoFinal(Document doc, LibretaNotasResponse libreta) throws DocumentException {

		boolean aprobado = "APROBADO".equals(libreta.getResultadoFinal());
		BaseColor colorResult = aprobado ? COLOR_APROBADO : COLOR_DESAPROBADO;

		Font fResult = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, COLOR_TEXTO_BLANCO);

		PdfPTable tabla = new PdfPTable(1);
		tabla.setWidthPercentage(100);
		tabla.setSpacingBefore(5);

		PdfPCell cell = new PdfPCell();
		cell.setBackgroundColor(colorResult);
		cell.setPadding(12);
		cell.setBorder(Rectangle.NO_BORDER);

		Paragraph p = new Paragraph("RESULTADO FINAL: " + libreta.getResultadoFinal() + "   |   Promedio: "
				+ String.format("%.1f", libreta.getPromedioGeneral()), fResult);
		p.setAlignment(Element.ALIGN_CENTER);
		cell.addElement(p);
		tabla.addCell(cell);

		doc.add(tabla);

		// Firma
		Font fFirma = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.GRAY);
		Paragraph firma = new Paragraph("\n\n_______________________\n" + "Firma del Director\n", fFirma);
		firma.setAlignment(Element.ALIGN_RIGHT);
		doc.add(firma);
	}

	// ── HELPERS
	private void agregarCeldaDato(PdfPTable tabla, String label, String valor, Font fLabel, Font fValor) {
		PdfPCell cLabel = new PdfPCell(new Phrase(label, fLabel));
		cLabel.setBorder(Rectangle.BOTTOM);
		cLabel.setBorderColor(new BaseColor(200, 200, 200));
		cLabel.setPadding(4);
		tabla.addCell(cLabel);

		PdfPCell cValor = new PdfPCell(new Phrase(valor != null ? valor : "--", fValor));
		cValor.setBorder(Rectangle.BOTTOM);
		cValor.setBorderColor(new BaseColor(200, 200, 200));
		cValor.setPadding(4);
		tabla.addCell(cValor);
	}

	private void agregarCeldaNota(PdfPTable tabla, String texto, Font font, BaseColor bgColor, int alignment) {
		PdfPCell cell = new PdfPCell(new Phrase(texto, font));
		cell.setBackgroundColor(bgColor);
		cell.setHorizontalAlignment(alignment);
		cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
		cell.setPadding(5);
		cell.setBorderColor(new BaseColor(220, 220, 220));
		tabla.addCell(cell);
	}

	private String formatNota(Double nota) {
		if (nota == null)
			return "--";
		return nota % 1 == 0 ? String.valueOf(nota.intValue()) : String.format("%.1f", nota);
	}
}
