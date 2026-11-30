package com.company.hr.service;

import com.company.hr.dto.Dtos.PresenceBatchResponse;
import com.company.hr.dto.Dtos.PresenceEntry;
import com.company.hr.dto.Dtos.PresenceResponse;
import com.company.hr.entity.User;
import com.company.hr.entity.WifiPresence;
import com.company.hr.exception.ResourceNotFoundException;
import com.company.hr.repository.UserRepository;
import com.company.hr.repository.WifiPresenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PresenceService {

    private final WifiPresenceRepository repository;
    private final UserRepository userRepository;

    /**
     * Merges Wi-Fi sightings into one row per employee per day (earliest first-seen, latest last-seen),
     * so the same data can be sent more than once and in any order.
     * Devices that don't belong to an active employee (visitors, unknown IDs) are counted and skipped.
     */
    @Transactional
    public PresenceBatchResponse recordBatch(List<PresenceEntry> entries) {
        int updated = 0;
        int unknown = 0;
        for (PresenceEntry e : entries) {
            User user = userRepository.findByMachineId(e.machineId().trim()).orElse(null);
            if (user == null || !Boolean.TRUE.equals(user.getIsActive())) {
                unknown++;
                continue;
            }
            LocalDateTime first = e.firstSeenAt();
            LocalDateTime last = (e.lastSeenAt() != null && !e.lastSeenAt().isBefore(first)) ? e.lastSeenAt() : first;
            merge(user, first, last);
            updated++;
        }
        return new PresenceBatchResponse(updated, unknown);
    }

    @Transactional(readOnly = true)
    public List<PresenceResponse> find(Long userId, LocalDate from, LocalDate to) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found: " + userId);
        }
        return repository.findByUserIdAndPresenceDateBetweenOrderByPresenceDateAsc(userId, from, to)
                .stream().map(PresenceResponse::from).toList();
    }

    private void merge(User user, LocalDateTime first, LocalDateTime last) {
        LocalDate date = first.toLocalDate();
        WifiPresence presence = repository.findByUserIdAndPresenceDate(user.getId(), date).orElse(null);
        if (presence == null) {
            repository.save(WifiPresence.builder()
                    .user(user).presenceDate(date).firstSeenAt(first).lastSeenAt(last).build());
            return;
        }
        if (first.isBefore(presence.getFirstSeenAt())) presence.setFirstSeenAt(first);
        if (last.isAfter(presence.getLastSeenAt())) presence.setLastSeenAt(last);
    }
}