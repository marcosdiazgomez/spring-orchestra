package com.orchestra.mx.dto;

import com.orchestra.mx.entity.Usuarios;

public record UsuarioResponse(Long id, String nombre, Integer edad, String empresa) {

	public static UsuarioResponse from(Usuarios usuario) {
		return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEdad(), usuario.getEmpresa());
	}

}
