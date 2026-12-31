package com.orchestra.mx.dto;

import java.time.LocalDate;

import com.orchestra.mx.entity.Usuarios;

public record UsuarioResponse(Long id, String nombre, Integer edad, String empresa, String direccion,
		String telefono, String email, LocalDate fechaNacimiento) {

	public static UsuarioResponse from(Usuarios usuario) {
		return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEdad(), usuario.getEmpresa(),
				usuario.getDireccion(), usuario.getTelefono(), usuario.getEmail(), usuario.getFechaNacimiento());
	}

}
