package com.example.demo.controller;

import com.example.demo.model.Campos;
import com.example.demo.model.Mensajes;
import com.example.demo.model.ResultadoValidacion;
import com.example.demo.model.SolicitudRequest;
import com.example.demo.model.ValidacionResponse;
import com.example.demo.validator.PrestamoValidator;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

	private final PrestamoValidator validator;
	private final Clock clock;

	public PrestamoController(PrestamoValidator validator, Clock clock) {
		this.validator = validator;
		this.clock = clock;
	}

	@PostMapping("/validar")
	public ResponseEntity<ValidacionResponse> validar(@RequestBody(required = false) SolicitudRequest solicitud) {
		String cadena = solicitud == null ? null : solicitud.cadena();
		ResultadoValidacion resultado = validator.validar(cadena);
		String timestamp = Instant.now(clock).truncatedTo(ChronoUnit.SECONDS).toString();

		if (resultado.valido()) {
			return ResponseEntity.ok(new ValidacionResponse(true, Mensajes.PRESTAMO_VALIDADO, null, timestamp));
		}
		ValidacionResponse respuesta = new ValidacionResponse(false, null, resultado.errores(), timestamp);
		boolean errorDeCadena = resultado.errores().stream().anyMatch(e -> Campos.CADENA.equals(e.campo()));
		if (errorDeCadena) {
			return ResponseEntity.badRequest().body(respuesta);
		}
		return ResponseEntity.ok(respuesta);
	}
}
