package com.orchestra.mx.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
		@Schema(example = "Ana López") @NotBlank @Size(max = 255) String nombre,
		@Schema(example = "30") @Min(0) @Max(150) Integer edad,
		@Schema(example = "Orchestra") @Size(max = 255) String empresa,
		@Schema(example = "Av. Reforma 100, CDMX") @Size(max = 255) String direccion,
		@Schema(example = "5512345678") @Size(max = 255) String telefono,
		@Schema(example = "ana@example.com") @NotBlank @Email @Size(max = 255) String email,
		@Schema(example = "1995-04-20", description = "Solo se guarda al crear; al actualizar se conserva la original")
		@NotNull @Past LocalDate fechaNacimiento) {

}
