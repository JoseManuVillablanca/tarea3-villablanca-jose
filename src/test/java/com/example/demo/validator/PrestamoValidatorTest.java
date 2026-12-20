package com.example.demo.validator;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.demo.model.ErrorCampo;
import com.example.demo.model.ResultadoValidacion;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

// Fecha fija del sistema en las pruebas: 2026-12-20 (America/Santiago)
public class PrestamoValidatorTest {

	private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-20T15:00:00Z"), ZoneId.of("America/Santiago"));

	private static final String CODIGO_OK = "INF-0042";
	private static final String RUT_OK = "20.345.678-6";
	private static final String TIPO_OK = "estudiante";
	private static final String PRESTAMO_OK = "2026-11-10";
	private static final String DEVOLUCION_OK = "2026-11-17";

	private static final String MSG_CODIGO_FORMATO = "Formato de código no válido";
	private static final String MSG_CODIGO_CATALOGO = "Código no encontrado en el catálogo";
	private static final String MSG_RUT_FORMATO = "Formato de RUT no válido";
	private static final String MSG_RUT_DV = "Dígito verificador incorrecto";
	private static final String MSG_TIPO = "Tipo de usuario no válido";
	private static final String MSG_FECHA_FORMATO = "Formato de fecha no válido";
	private static final String MSG_PRESTAMO_FUTURO = "La fecha de préstamo no puede ser posterior a la fecha actual";
	private static final String MSG_DEVOLUCION_ORDEN = "La fecha de devolución debe ser posterior a la fecha de préstamo";
	private static final String MSG_PLAZO = "El plazo excede el máximo permitido para el tipo de usuario";
	private static final String MSG_CADENA = "La cadena debe contener exactamente 5 campos";

	private PrestamoValidator validador;

	@BeforeEach
	public void preparar() {
		validador = new PrestamoValidator(new CatalogoLibros(), RELOJ);
	}

	private ResultadoValidacion validar(String codigo, String rut, String tipo, String prestamo, String devolucion) {
		return validador.validar(String.join(",", codigo, rut, tipo, prestamo, devolucion));
	}

	private static void assertUnicoError(ResultadoValidacion resultado, String campo, String mensaje) {
		assertThat(resultado.valido()).isFalse();
		assertThat(resultado.errores()).containsExactly(new ErrorCampo(campo, mensaje));
	}

	private static void assertSinErrores(ResultadoValidacion resultado) {
		assertThat(resultado.valido()).isTrue();
		assertThat(resultado.errores()).isEmpty();
	}

	// ---------- Solicitud completa válida ----------

	@Test
	public void solicitudValidaNoReportaErrores() {
		assertSinErrores(validar(CODIGO_OK, RUT_OK, TIPO_OK, PRESTAMO_OK, DEVOLUCION_OK));
	}

	@ParameterizedTest
	@CsvSource({
			"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17",
			"MAT-0107,12.345.678-5,docente,2026-11-01,2026-11-15",
			"HIS-0500,16.543.210-K,funcionario,2026-12-01,2026-12-11"
	})
	public void solicitudesValidasDeLosTresTiposDeUsuario(String codigo, String rut, String tipo, String prestamo,
			String devolucion) {
		assertSinErrores(validar(codigo, rut, tipo, prestamo, devolucion));
	}

	// ---------- Regla 1: código de libro ----------

	@ParameterizedTest
	@ValueSource(strings = { "INF-0001", "INF-0042", "MAT-0107", "FIS-0230", "QUI-0015", "HIS-0500" })
	public void codigoDelCatalogoEsValido(String codigo) {
		assertSinErrores(validar(codigo, RUT_OK, TIPO_OK, PRESTAMO_OK, DEVOLUCION_OK));
	}

	@ParameterizedTest
	@ValueSource(strings = { "inf-0042", "INF-42", "INFO-0042", "INF0042", "INF-00421", "IN1-0042", "" })
	public void codigoConFormatoInvalidoReportaFormato(String codigo) {
		assertUnicoError(validar(codigo, RUT_OK, TIPO_OK, PRESTAMO_OK, DEVOLUCION_OK), "codigo_libro",
				MSG_CODIGO_FORMATO);
	}

	@Test
	public void codigoConFormatoValidoPeroFueraDelCatalogoReportaCatalogo() {
		assertUnicoError(validar("ABC-9999", RUT_OK, TIPO_OK, PRESTAMO_OK, DEVOLUCION_OK), "codigo_libro",
				MSG_CODIGO_CATALOGO);
	}

	// ---------- Regla 2: RUT del usuario ----------

	@ParameterizedTest
	@ValueSource(strings = { "20.345.678-6", "12.345.678-5", "16.543.210-K", "10.000.004-0" })
	public void rutConDigitoVerificadorCorrectoEsValido(String rut) {
		assertSinErrores(validar(CODIGO_OK, rut, TIPO_OK, PRESTAMO_OK, DEVOLUCION_OK));
	}

	@ParameterizedTest
	@ValueSource(strings = { "20345678-6", "20.345.678", "2.345.678-6", "20.345.678-66", "20.345.678-k", "20.345.67A-6",
			"20 345 678-6", "" })
	public void rutConFormatoInvalidoReportaFormato(String rut) {
		assertUnicoError(validar(CODIGO_OK, rut, TIPO_OK, PRESTAMO_OK, DEVOLUCION_OK), "rut_usuario",
				MSG_RUT_FORMATO);
	}

	@ParameterizedTest
	@ValueSource(strings = { "20.345.678-5", "16.543.210-0", "10.000.004-K", "12.345.678-K" })
	public void rutConDigitoVerificadorIncorrectoReportaDigito(String rut) {
		assertUnicoError(validar(CODIGO_OK, rut, TIPO_OK, PRESTAMO_OK, DEVOLUCION_OK), "rut_usuario", MSG_RUT_DV);
	}

	// ---------- Regla 3: tipo de usuario ----------

	@ParameterizedTest
	@ValueSource(strings = { "estudiante", "docente", "funcionario" })
	public void tipoDeUsuarioAceptadoEsValido(String tipo) {
		assertSinErrores(validar(CODIGO_OK, RUT_OK, tipo, PRESTAMO_OK, "2026-11-12"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "Estudiante", "DOCENTE", "alumno", " estudiante", "funcionario ", "" })
	public void tipoDeUsuarioNoAceptadoReportaTipo(String tipo) {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, tipo, PRESTAMO_OK, DEVOLUCION_OK), "tipo_usuario", MSG_TIPO);
	}

	// ---------- Regla 4: fecha de préstamo ----------

	@ParameterizedTest
	@ValueSource(strings = { "2026-11-10", "2026-12-19", "2024-02-29" })
	public void fechaDePrestamoExistenteYNoFuturaEsValida(String prestamo) {
		String devolucion = LocalDate.parse(prestamo).plusDays(3).toString();
		assertSinErrores(validar(CODIGO_OK, RUT_OK, TIPO_OK, prestamo, devolucion));
	}

	@Test
	public void fechaDePrestamoIgualAHoyEsValida() {
		assertSinErrores(validar(CODIGO_OK, RUT_OK, TIPO_OK, "2026-12-20", "2026-12-23"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "10-11-2026", "2026/11/10", "2026-1-10", "20261110", "2026-11-10 ", "hoy", "" })
	public void fechaDePrestamoConFormatoInvalidoReportaFormato(String prestamo) {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, TIPO_OK, prestamo, DEVOLUCION_OK), "fecha_prestamo",
				MSG_FECHA_FORMATO);
	}

	@ParameterizedTest
	@ValueSource(strings = { "2026-02-30", "2026-02-29", "2026-13-01", "2026-04-31", "2026-00-10" })
	public void fechaDePrestamoInexistenteReportaFormato(String prestamo) {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, TIPO_OK, prestamo, DEVOLUCION_OK), "fecha_prestamo",
				MSG_FECHA_FORMATO);
	}

	@ParameterizedTest
	@ValueSource(strings = { "2026-12-21", "2027-01-15" })
	public void fechaDePrestamoPosteriorAHoyReportaFuturo(String prestamo) {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, TIPO_OK, prestamo, "2027-02-01"), "fecha_prestamo",
				MSG_PRESTAMO_FUTURO);
	}

	// ---------- Regla 5: fecha de devolución ----------

	@Test
	public void fechaDeDevolucionPosteriorDentroDelPlazoEsValida() {
		assertSinErrores(validar(CODIGO_OK, RUT_OK, TIPO_OK, "2026-11-10", "2026-11-11"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "17-11-2026", "2026/11/17", "2026-11-7", "20261117", "mañana", "" })
	public void fechaDeDevolucionConFormatoInvalidoReportaFormato(String devolucion) {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, TIPO_OK, PRESTAMO_OK, devolucion), "fecha_devolucion",
				MSG_FECHA_FORMATO);
	}

	@ParameterizedTest
	@ValueSource(strings = { "2026-02-30", "2026-11-31", "2026-13-01" })
	public void fechaDeDevolucionInexistenteReportaFormato(String devolucion) {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, TIPO_OK, PRESTAMO_OK, devolucion), "fecha_devolucion",
				MSG_FECHA_FORMATO);
	}

	@Test
	public void fechaDeDevolucionIgualAlPrestamoReportaOrden() {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, TIPO_OK, "2026-11-10", "2026-11-10"), "fecha_devolucion",
				MSG_DEVOLUCION_ORDEN);
	}

	@Test
	public void fechaDeDevolucionAnteriorAlPrestamoReportaOrden() {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, TIPO_OK, "2026-11-10", "2026-11-09"), "fecha_devolucion",
				MSG_DEVOLUCION_ORDEN);
	}

	@ParameterizedTest
	@CsvSource({
			"estudiante,2026-11-10,2026-11-18",
			"funcionario,2026-12-01,2026-12-12",
			"docente,2026-11-01,2026-11-16"
	})
	public void plazoExcedidoPorUnDiaReportaPlazoSegunTipo(String tipo, String prestamo, String devolucion) {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, tipo, prestamo, devolucion), "fecha_devolucion", MSG_PLAZO);
	}

	@ParameterizedTest
	@CsvSource({
			"estudiante,2026-11-10,2026-11-17",
			"funcionario,2026-12-01,2026-12-11",
			"docente,2026-11-01,2026-11-15"
	})
	public void plazoExactoMaximoEsValidoSegunTipo(String tipo, String prestamo, String devolucion) {
		assertSinErrores(validar(CODIGO_OK, RUT_OK, tipo, prestamo, devolucion));
	}

	@Test
	public void plazoDeDocenteNoAplicaAEstudiante() {
		assertUnicoError(validar(CODIGO_OK, RUT_OK, "estudiante", "2026-11-01", "2026-11-15"), "fecha_devolucion",
				MSG_PLAZO);
	}

	// ---------- Regla 5: dependencia de otros campos ----------

	@Test
	public void conPrestamoInvalidoSoloSeValidaElFormatoDeLaDevolucion() {
		// Devolución anterior y con plazo absurdo respecto de una fecha de préstamo inválida: no se reporta nada extra
		ResultadoValidacion resultado = validar(CODIGO_OK, RUT_OK, TIPO_OK, "2026-02-30", "2026-01-01");
		assertUnicoError(resultado, "fecha_prestamo", MSG_FECHA_FORMATO);
	}

	@Test
	public void conPrestamoFuturoSoloSeValidaElFormatoDeLaDevolucion() {
		ResultadoValidacion resultado = validar(CODIGO_OK, RUT_OK, TIPO_OK, "2026-12-21", "2026-12-20");
		assertUnicoError(resultado, "fecha_prestamo", MSG_PRESTAMO_FUTURO);
	}

	@Test
	public void conTipoInvalidoSoloSeValidaElFormatoDeLaDevolucion() {
		ResultadoValidacion resultado = validar(CODIGO_OK, RUT_OK, "alumno", "2026-11-10", "2026-12-30");
		assertUnicoError(resultado, "tipo_usuario", MSG_TIPO);
	}

	@Test
	public void conPrestamoInvalidoYDevolucionConFormatoInvalidoSeReportanAmbos() {
		ResultadoValidacion resultado = validar(CODIGO_OK, RUT_OK, TIPO_OK, "10-11-2026", "17-11-2026");
		assertThat(resultado.errores()).containsExactly(
				new ErrorCampo("fecha_prestamo", MSG_FECHA_FORMATO),
				new ErrorCampo("fecha_devolucion", MSG_FECHA_FORMATO));
	}

	// ---------- Varios errores y cantidad de campos ----------

	@Test
	public void variosErroresSeReportanEnElOrdenDeLaCadena() {
		ResultadoValidacion resultado = validar(CODIGO_OK, "20.345.678-5", TIPO_OK, "2026-11-10", "2026-11-18");
		assertThat(resultado.valido()).isFalse();
		assertThat(resultado.errores()).containsExactly(
				new ErrorCampo("rut_usuario", MSG_RUT_DV),
				new ErrorCampo("fecha_devolucion", MSG_PLAZO));
	}

	@Test
	public void todosLosCamposInvalidosReportanUnErrorCadaUno() {
		ResultadoValidacion resultado = validar("ABC-9999", "20345678-6", "alumno", "10-11-2026", "17-11-2026");
		List<ErrorCampo> esperados = List.of(
				new ErrorCampo("codigo_libro", MSG_CODIGO_CATALOGO),
				new ErrorCampo("rut_usuario", MSG_RUT_FORMATO),
				new ErrorCampo("tipo_usuario", MSG_TIPO),
				new ErrorCampo("fecha_prestamo", MSG_FECHA_FORMATO),
				new ErrorCampo("fecha_devolucion", MSG_FECHA_FORMATO));
		assertThat(resultado.errores()).containsExactlyElementsOf(esperados);
	}

	@Test
	public void camposVaciosCuentanComoCincoCamposConErrorDeFormato() {
		ResultadoValidacion resultado = validador.validar(",,,,");
		assertThat(resultado.errores()).containsExactly(
				new ErrorCampo("codigo_libro", MSG_CODIGO_FORMATO),
				new ErrorCampo("rut_usuario", MSG_RUT_FORMATO),
				new ErrorCampo("tipo_usuario", MSG_TIPO),
				new ErrorCampo("fecha_prestamo", MSG_FECHA_FORMATO),
				new ErrorCampo("fecha_devolucion", MSG_FECHA_FORMATO));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"INF-0042,20.345.678-6,estudiante,2026-11-10",
			"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,extra",
			"INF-0042",
			",,,",
			",,,,,",
			""
	})
	public void cadenaSinExactamenteCincoCamposReportaCadena(String cadena) {
		assertUnicoError(validador.validar(cadena), "cadena", MSG_CADENA);
	}

	@Test
	public void cadenaNulaReportaCadena() {
		assertUnicoError(validador.validar(null), "cadena", MSG_CADENA);
	}
}
