package com.example.demo.validator;

import com.example.demo.model.ResultadoValidacion;
import java.time.Clock;
import org.springframework.stereotype.Service;

@Service
public class PrestamoValidator {

	private final CatalogoLibros catalogo;
	private final Clock clock;

	public PrestamoValidator(CatalogoLibros catalogo, Clock clock) {
		this.catalogo = catalogo;
		this.clock = clock;
	}

	public ResultadoValidacion validar(String cadena) {
		throw new UnsupportedOperationException("Pendiente de implementar");
	}
}
