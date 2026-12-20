package com.example.demo.validator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class CatalogoLibros {

	private final Set<String> codigos = new HashSet<>();

	public CatalogoLibros() {
		try {
			BufferedReader lector = new BufferedReader(
					new InputStreamReader(new ClassPathResource("libros.csv").getInputStream(), StandardCharsets.UTF_8));
			lector.readLine();
			String linea;
			while ((linea = lector.readLine()) != null) {
				if (!linea.isBlank()) {
					codigos.add(linea.split(",", 2)[0].trim());
				}
			}
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo leer libros.csv", e);
		}
		System.out.println("Catálogo cargado: " + codigos.size() + " libros");
	}

	public boolean contiene(String codigo) {
		return codigos.contains(codigo);
	}
}
