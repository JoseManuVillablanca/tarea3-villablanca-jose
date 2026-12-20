package com.example.demo.model;

import java.util.Arrays;
import java.util.Optional;

public enum TipoUsuario {

	ESTUDIANTE("estudiante", 7),
	DOCENTE("docente", 14),
	FUNCIONARIO("funcionario", 10);

	private final String nombre;
	private final int plazoMaximoDias;

	TipoUsuario(String nombre, int plazoMaximoDias) {
		this.nombre = nombre;
		this.plazoMaximoDias = plazoMaximoDias;
	}

	public String nombre() {
		return nombre;
	}

	public int plazoMaximoDias() {
		return plazoMaximoDias;
	}

	public static Optional<TipoUsuario> desde(String texto) {
		return Arrays.stream(values()).filter(t -> t.nombre.equals(texto)).findFirst();
	}
}
