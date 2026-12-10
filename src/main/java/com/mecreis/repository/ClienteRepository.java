package com.mecreis.repository;
import com.mecreis.model.*;
import com.mecreis.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
public interface ClienteRepository extends JpaRepository<Cliente,Long> { Page<Cliente> findByNomeContainingIgnoreCase(String nome, Pageable pageable); }
