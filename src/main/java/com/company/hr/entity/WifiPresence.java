package com.company.hr.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** One row per employee per day: when the employee's phone was first and last seen on the office Wi-Fi. */
@Entity
@Table(name = "wifi_presence",
        uniqueConstraints = @UniqueConstraint(name = "uk_presence_user_date", columnNames = {"user_id", "presence_date"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WifiPresence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "presence_date", nullable = false)
    private LocalDate presenceDate;

    @Column(name = "first_seen_at", nullable = false)
    private LocalDateTime firstSeenAt;

    @Column(name = "last_seen_at", nullable = false)
    private LocalDateTime lastSeenAt;
}