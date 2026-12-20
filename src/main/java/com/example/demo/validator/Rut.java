package com.example.demo.validator;

final class Rut {

	private static final int LARGO_CUERPO_CON_PUNTOS = 10;
	private static final int POSICION_DIGITO = 11;

	private Rut() {
	}

	/** Verifica el dígito verificador (módulo 11) de un RUT con formato XX.XXX.XXX-X. */
	static boolean tieneDigitoCorrecto(String rut) {
		String cuerpo = rut.substring(0, LARGO_CUERPO_CON_PUNTOS).replace(".", "");
		return calcularDigito(cuerpo) == rut.charAt(POSICION_DIGITO);
	}

	private static char calcularDigito(String cuerpo) {
		int suma = 0;
		int factor = 2;
		for (int i = cuerpo.length() - 1; i >= 0; i--) {
			suma += (cuerpo.charAt(i) - '0') * factor;
			factor = factor == 7 ? 2 : factor + 1;
		}
		int resto = 11 - suma % 11;
		if (resto == 11) {
			return '0';
		}
		if (resto == 10) {
			return 'K';
		}
		return (char) ('0' + resto);
	}
}
