package com.orchestra.mx.controller;

import java.time.LocalDate;

import com.orchestra.mx.entity.Usuarios;
import com.orchestra.mx.repository.UsuariosRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Cada test se revierte al terminar, así que no deja datos en la base. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UsuariosControllerTests {

	private static final String URL = "/api/v1/usuarios";

	private static final String VALIDO = """
			{"nombre": "Ana", "edad": 30, "empresa": "Orchestra", "direccion": "Av. Reforma 100",
			 "telefono": "5512345678", "email": "ana@example.com", "fechaNacimiento": "1995-04-20"}""";

	@Autowired
	MockMvc mvc;

	@Autowired
	UsuariosRepository repository;

	@Autowired
	EntityManager entityManager;

	@Test
	void crea() throws Exception {
		long antes = repository.count();
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALIDO))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.nombre").value("Ana"))
			.andExpect(jsonPath("$.edad").value(30))
			.andExpect(jsonPath("$.empresa").value("Orchestra"))
			.andExpect(jsonPath("$.direccion").value("Av. Reforma 100"))
			.andExpect(jsonPath("$.telefono").value("5512345678"))
			.andExpect(jsonPath("$.email").value("ana@example.com"))
			.andExpect(jsonPath("$.fechaNacimiento").value("1995-04-20"))
			.andExpect(header().exists("Location"));
		assertThat(repository.count()).isEqualTo(antes + 1);
	}

	@Test
	void obtiene() throws Exception {
		mvc.perform(get(URL + "/{id}", guardar("Luis").getId()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.nombre").value("Luis"));
	}

	@Test
	void listaPorPaginas() throws Exception {
		guardar("Luis");
		Usuarios ultimo = guardar("Eva");
		mvc.perform(get(URL).param("size", "1").param("sort", "id,desc"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content.length()").value(1))
			.andExpect(jsonPath("$.content[0].id").value(ultimo.getId()))
			.andExpect(jsonPath("$.page.totalElements").value(repository.count()));
	}

	@Test
	void actualiza() throws Exception {
		Long id = guardar("Luis").getId();
		mvc.perform(put(URL + "/{id}", id).contentType(MediaType.APPLICATION_JSON).content(VALIDO))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(id))
			.andExpect(jsonPath("$.nombre").value("Ana"))
			.andExpect(jsonPath("$.email").value("ana@example.com"))
			.andExpect(jsonPath("$.fechaNacimiento").value("1990-01-01"));
		entityManager.flush();
		entityManager.clear();
		Usuarios guardado = repository.findById(id).orElseThrow();
		assertThat(guardado.getNombre()).isEqualTo("Ana");
		assertThat(guardado.getDireccion()).isEqualTo("Av. Reforma 100");
		assertThat(guardado.getTelefono()).isEqualTo("5512345678");
		assertThat(guardado.getEmail()).isEqualTo("ana@example.com");
		assertThat(guardado.getFechaNacimiento()).isEqualTo(LocalDate.of(1990, 1, 1));
	}

	@Test
	void elimina() throws Exception {
		Long id = guardar("Luis").getId();
		mvc.perform(delete(URL + "/{id}", id)).andExpect(status().isNoContent());
		entityManager.flush();
		entityManager.clear();
		assertThat(repository.findById(id)).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "GET", "PUT", "DELETE" })
	void devuelve404SiNoExiste(String metodo) throws Exception {
		var peticion = switch (metodo) {
			case "GET" -> get(URL + "/-1");
			case "PUT" -> put(URL + "/-1").contentType(MediaType.APPLICATION_JSON).content(VALIDO);
			default -> delete(URL + "/-1");
		};
		mvc.perform(peticion)
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(endsWith("-1")));
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
			{"nombre": " ", "email": "a@b.mx", "fechaNacimiento": "1995-04-20"}                | nombre
			{"edad": 20, "email": "a@b.mx", "fechaNacimiento": "1995-04-20"}                   | nombre
			{"nombre": "Ana", "edad": -1, "email": "a@b.mx", "fechaNacimiento": "1995-04-20"}  | edad
			{"nombre": "Ana", "edad": 151, "email": "a@b.mx", "fechaNacimiento": "1995-04-20"} | edad
			{"nombre": "Ana", "fechaNacimiento": "1995-04-20"}                                 | email
			{"nombre": "Ana", "email": "no-es-email", "fechaNacimiento": "1995-04-20"}         | email
			{"nombre": "Ana", "email": "a@b.mx"}                                               | fechaNacimiento
			{"nombre": "Ana", "email": "a@b.mx", "fechaNacimiento": "2999-01-01"}              | fechaNacimiento
			""")
	void rechazaDatosNoValidos(String json, String campo) throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].campo").value(campo));
	}

	@Test
	void rechazaJsonMalFormado() throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{"))
			.andExpect(status().isBadRequest());
	}

	@Test
	void rechazaOrdenDesconocido() throws Exception {
		mvc.perform(get(URL).param("sort", "noExiste")).andExpect(status().isBadRequest());
	}

	private Usuarios guardar(String nombre) {
		Usuarios usuario = new Usuarios();
		usuario.setNombre(nombre);
		usuario.setEmail("prueba@example.com");
		usuario.setFechaNacimiento(LocalDate.of(1990, 1, 1));
		return repository.saveAndFlush(usuario);
	}

}
