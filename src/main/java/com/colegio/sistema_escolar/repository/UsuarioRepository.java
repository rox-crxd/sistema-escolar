package com.colegio.sistema_escolar.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.colegio.sistema_escolar.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

	Optional<Usuario> findByDni(String dni);

	boolean existsByDni(String dni);
}
