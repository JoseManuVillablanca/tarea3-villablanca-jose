package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidacionResponse(boolean valido, String mensaje, List<ErrorCampo> errores, String timestamp) {

	public static ValidacionResponse exitosa(String timestamp) {
		return new ValidacionResponse(true, Mensajes.PRESTAMO_VALIDADO, null, timestamp);
	}

	public static ValidacionResponse fallida(List<ErrorCampo> errores, String timestamp) {
		return new ValidacionResponse(false, null, errores, timestamp);
	}
}
