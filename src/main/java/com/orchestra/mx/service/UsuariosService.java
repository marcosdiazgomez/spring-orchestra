package com.orchestra.mx.service;

import com.orchestra.mx.dto.UsuarioRequest;
import com.orchestra.mx.dto.UsuarioResponse;
import com.orchestra.mx.entity.Usuarios;
import com.orchestra.mx.exception.UsuarioNotFoundException;
import com.orchestra.mx.repository.UsuariosRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuariosService {

	private final UsuariosRepository repository;

	public Page<UsuarioResponse> listar(Pageable pageable) {
		return repository.findAll(pageable).map(UsuarioResponse::from);
	}

	public UsuarioResponse obtener(Long id) {
		return UsuarioResponse.from(buscar(id));
	}

	@Transactional
	public UsuarioResponse crear(UsuarioRequest request) {
		Usuarios usuario = new Usuarios();
		// Solo al crear: la columna no es actualizable
		usuario.setFechaNacimiento(request.fechaNacimiento());
		aplicar(request, usuario);
		return UsuarioResponse.from(repository.save(usuario));
	}

	@Transactional
	public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
		Usuarios usuario = buscar(id);
		aplicar(request, usuario);
		return UsuarioResponse.from(usuario);
	}

	@Transactional
	public void eliminar(Long id) {
		repository.delete(buscar(id));
	}

	private Usuarios buscar(Long id) {
		return repository.findById(id).orElseThrow(() -> new UsuarioNotFoundException(id));
	}

	private void aplicar(UsuarioRequest request, Usuarios usuario) {
		usuario.setNombre(request.nombre());
		usuario.setEdad(request.edad());
		usuario.setEmpresa(request.empresa());
		usuario.setDireccion(request.direccion());
		usuario.setTelefono(request.telefono());
		usuario.setEmail(request.email());
	}

}
