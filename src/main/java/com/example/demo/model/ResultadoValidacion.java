package com.example.demo.model;

import java.util.List;

public record ResultadoValidacion(List<ErrorCampo> errores) {

	public boolean valido() {
		return errores.isEmpty();
	}
}
