package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidacionResponse(boolean valido, String mensaje, List<ErrorCampo> errores, String timestamp) {
}
