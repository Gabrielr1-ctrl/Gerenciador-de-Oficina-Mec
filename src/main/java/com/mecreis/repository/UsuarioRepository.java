package com.mecreis.repository;
import com.mecreis.model.*;
import com.mecreis.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
public interface UsuarioRepository extends JpaRepository<Usuario,Long> { Optional<Usuario> findByEmailIgnoreCase(String email);
Page<Usuario> findByPerfil(Perfil perfil, Pageable pageable);
boolean existsByEmailIgnoreCase(String email); }
