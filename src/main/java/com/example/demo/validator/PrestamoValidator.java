package com.example.demo.validator;

import com.example.demo.model.ErrorCampo;
import com.example.demo.model.ResultadoValidacion;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class PrestamoValidator {

	public static final String[] TIPOS_VALIDOS = { "estudiante", "docente", "funcionario" };

	private static final Pattern CODIGO = Pattern.compile("[A-Z]{3}-\\d{4}");
	private static final Pattern RUT = Pattern.compile("\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]");
	private static final Pattern FECHA = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("uuuu-MM-dd")
			.withResolverStyle(ResolverStyle.STRICT);

	private final CatalogoLibros catalogo;
	private final Clock clock;

	public PrestamoValidator(CatalogoLibros catalogo, Clock clock) {
		this.catalogo = catalogo;
		this.clock = clock;
	}

	public ResultadoValidacion validar(String cadena) {
		if (cadena == null) {
			return new ResultadoValidacion(List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos")));
		}
		String[] campos = cadena.split(",", -1);
		if (campos.length != 5) {
			return new ResultadoValidacion(List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos")));
		}

		LocalDate hoy = LocalDate.now(clock);
		String fechaActual = hoy.toString();

		LocalDate prestamo = parsearFecha(campos[3]);
		LocalDate devolucion = parsearFecha(campos[4]);
		boolean tipoValido = esTipoValido(campos[2]);
		String errorPrestamo = validarPrestamo(prestamo, hoy);

		List<ErrorCampo> errores = new ArrayList<>();
		agregar(errores, "codigo_libro", validarCodigo(campos[0]));
		agregar(errores, "rut_usuario", validarRut(campos[1]));
		agregar(errores, "tipo_usuario", tipoValido ? null : "Tipo de usuario no válido");
		agregar(errores, "fecha_prestamo", errorPrestamo);
		agregar(errores, "fecha_devolucion", validarDevolucion(devolucion, prestamo, campos[2], errorPrestamo == null && tipoValido));
		return new ResultadoValidacion(errores);
	}

	private void agregar(List<ErrorCampo> errores, String campo, String mensaje) {
		if (mensaje != null) {
			errores.add(new ErrorCampo(campo, mensaje));
		}
	}

	private String validarCodigo(String codigo) {
		if (!CODIGO.matcher(codigo).matches()) {
			return "Formato de código no válido";
		}
		if (!catalogo.contiene(codigo)) {
			return "Código no encontrado en el catálogo";
		}
		return null;
	}

	private String validarRut(String rut) {
		// if (rut.length() != 12) {
		//     return "Formato de RUT no válido";
		// }
		if (!RUT.matcher(rut).matches()) {
			return "Formato de RUT no válido";
		}
		if (calcularDigito(rut.substring(0, 10).replace(".", "")) != rut.charAt(11)) {
			return "Dígito verificador incorrecto";
		}
		return null;
	}

	private char calcularDigito(String cuerpo) {
		int suma = 0;
		int factor = 2;
		for (int i = cuerpo.length() - 1; i >= 0; i--) {
			suma += (cuerpo.charAt(i) - '0') * factor;
			factor = factor == 7 ? 2 : factor + 1;
		}
		int resto = 11 - suma % 11;
		if (resto == 11) {
			return '0';
		}
		if (resto == 10) {
			return 'K';
		}
		return (char) ('0' + resto);
	}

	private boolean esTipoValido(String tipo) {
		tipo.trim();
		return Arrays.asList(TIPOS_VALIDOS).contains(tipo);
	}

	private LocalDate parsearFecha(String texto) {
		if (!FECHA.matcher(texto).matches()) {
			return null;
		}
		try {
			return LocalDate.parse(texto, FORMATO_FECHA);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	private String validarPrestamo(LocalDate prestamo, LocalDate hoy) {
		if (prestamo == null) {
			return "Formato de fecha no válido";
		}
		if (prestamo.isAfter(hoy)) {
			return "La fecha de préstamo no puede ser posterior a la fecha actual";
		}
		return null;
	}

	private String validarDevolucion(LocalDate devolucion, LocalDate prestamo, String tipo, boolean validarContraPrestamo) {
		if (devolucion == null) {
			return "Formato de fecha no válido";
		}
		if (!validarContraPrestamo) {
			return null;
		}
		long dias = ChronoUnit.DAYS.between(prestamo, devolucion);
		if (dias <= 0) {
			return "La fecha de devolución debe ser posterior a la fecha de préstamo";
		}
		if (dias > plazoMaximo(tipo)) {
			return "El plazo excede el máximo permitido para el tipo de usuario";
		}
		return null;
	}

	private int plazoMaximo(String tipo) {
		return switch (tipo) {
			case "estudiante" -> 7;
			case "funcionario" -> 10;
			default -> 14;
		};
	}
}
