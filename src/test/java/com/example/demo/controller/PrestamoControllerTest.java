package com.example.demo.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.validator.CatalogoLibros;
import com.example.demo.validator.PrestamoValidator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

// Reloj fijo: 2026-12-20T13:20:45.678Z (10:20 en America/Santiago); el timestamp se responde truncado a segundos
public class PrestamoControllerTest {

	private static final String URL = "/api/prestamos/validar";

	private MockMvc mockMvc;

	@BeforeEach
	public void preparar() {
		Clock reloj = Clock.fixed(Instant.parse("2026-12-20T13:20:45.678Z"), ZoneId.of("America/Santiago"));
		PrestamoValidator validator = new PrestamoValidator(new CatalogoLibros(), reloj);
		mockMvc = MockMvcBuilders.standaloneSetup(new PrestamoController(validator, reloj)).build();
	}

	private ResultActions enviar(String cuerpo) throws Exception {
		return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
	}

	private ResultActions enviarCadena(String cadena) throws Exception {
		return enviar("{\"cadena\":\"" + cadena + "\"}");
	}

	@Test
	public void solicitudValidaResponde200ConMensajeYTimestamp() throws Exception {
		enviarCadena("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valido").value(true))
				.andExpect(jsonPath("$.mensaje").value("Préstamo validado correctamente"))
				.andExpect(jsonPath("$.timestamp").value("2026-12-20T13:20:45Z"))
				.andExpect(jsonPath("$.errores").doesNotExist());
	}

	@Test
	public void solicitudConErroresResponde200ConListaDeErrores() throws Exception {
		enviarCadena("INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-18")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valido").value(false))
				.andExpect(jsonPath("$.mensaje").doesNotExist())
				.andExpect(jsonPath("$.timestamp").value("2026-12-20T13:20:45Z"))
				.andExpect(jsonPath("$.errores.length()").value(2))
				.andExpect(jsonPath("$.errores[0].campo").value("rut_usuario"))
				.andExpect(jsonPath("$.errores[0].mensaje").value("Dígito verificador incorrecto"))
				.andExpect(jsonPath("$.errores[1].campo").value("fecha_devolucion"))
				.andExpect(jsonPath("$.errores[1].mensaje")
						.value("El plazo excede el máximo permitido para el tipo de usuario"));
	}

	@Test
	public void cadenaConCuatroCamposResponde400ConErrorDeCadena() throws Exception {
		enviarCadena("INF-0042,20.345.678-6,estudiante,2026-11-10")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.valido").value(false))
				.andExpect(jsonPath("$.errores.length()").value(1))
				.andExpect(jsonPath("$.errores[0].campo").value("cadena"))
				.andExpect(jsonPath("$.errores[0].mensaje").value("La cadena debe contener exactamente 5 campos"));
	}

	@Test
	public void cadenaConSeisCamposResponde400ConErrorDeCadena() throws Exception {
		enviarCadena("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,extra")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores[0].campo").value("cadena"));
	}

	@Test
	public void cuerpoSinCampoCadenaResponde400ConErrorDeCadena() throws Exception {
		enviar("{}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.valido").value(false))
				.andExpect(jsonPath("$.errores[0].campo").value("cadena"))
				.andExpect(jsonPath("$.errores[0].mensaje").value("La cadena debe contener exactamente 5 campos"));
	}
}
