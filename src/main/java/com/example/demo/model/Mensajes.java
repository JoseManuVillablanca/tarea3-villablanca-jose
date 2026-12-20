package com.example.demo.model;

public final class Mensajes {

	public static final String CODIGO_FORMATO = "Formato de código no válido";
	public static final String CODIGO_CATALOGO = "Código no encontrado en el catálogo";
	public static final String RUT_FORMATO = "Formato de RUT no válido";
	public static final String RUT_DIGITO = "Dígito verificador incorrecto";
	public static final String TIPO_INVALIDO = "Tipo de usuario no válido";
	public static final String FECHA_FORMATO = "Formato de fecha no válido";
	public static final String PRESTAMO_FUTURO = "La fecha de préstamo no puede ser posterior a la fecha actual";
	public static final String DEVOLUCION_ORDEN = "La fecha de devolución debe ser posterior a la fecha de préstamo";
	public static final String PLAZO_EXCEDIDO = "El plazo excede el máximo permitido para el tipo de usuario";
	public static final String CADENA_CAMPOS = "La cadena debe contener exactamente 5 campos";
	public static final String PRESTAMO_VALIDADO = "Préstamo validado correctamente";

	private Mensajes() {
	}
}
