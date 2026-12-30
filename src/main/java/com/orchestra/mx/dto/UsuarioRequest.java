package com.orchestra.mx.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
		@Schema(example = "Ana López") @NotBlank @Size(max = 255) String nombre,
		@Schema(example = "30") @Min(0) @Max(150) Integer edad,
		@Schema(example = "Orchestra") @Size(max = 255) String empresa) {

}
