package com.company.hr.repository;

import com.company.hr.entity.WifiPresence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WifiPresenceRepository extends JpaRepository<WifiPresence, Long> {

    Optional<WifiPresence> findByUserIdAndPresenceDate(Long userId, LocalDate presenceDate);

    List<WifiPresence> findByUserIdAndPresenceDateBetweenOrderByPresenceDateAsc(Long userId, LocalDate from, LocalDate to);
}
