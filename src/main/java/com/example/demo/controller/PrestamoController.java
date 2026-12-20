package com.example.demo.controller;

import com.example.demo.model.SolicitudRequest;
import com.example.demo.model.ValidacionResponse;
import com.example.demo.validator.PrestamoValidator;
import java.time.Clock;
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
	public ResponseEntity<ValidacionResponse> validar(@RequestBody SolicitudRequest solicitud) {
		throw new UnsupportedOperationException("Pendiente de implementar");
	}
}
