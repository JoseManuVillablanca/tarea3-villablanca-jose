package com.example.demo.model;

import java.util.List;

public record ResultadoValidacion(List<ErrorCampo> errores) {

	public static ResultadoValidacion cadenaInvalida() {
		return new ResultadoValidacion(List.of(new ErrorCampo(Campos.CADENA, Mensajes.CADENA_CAMPOS)));
	}

	public boolean valido() {
		return errores.isEmpty();
	}

	public boolean tieneErrorEn(String campo) {
		return errores.stream().anyMatch(e -> campo.equals(e.campo()));
	}
}
