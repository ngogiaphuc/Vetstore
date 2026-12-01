package com.vetstore.service;

import com.vetstore.dto.request.CourtScheduleRequest;
import com.vetstore.dto.response.CourtScheduleResponse;
import com.vetstore.entity.Court;
import com.vetstore.entity.CourtSchedule;
import com.vetstore.exception.ConflictException;
import com.vetstore.exception.ForbiddenException;
import com.vetstore.exception.ResourceNotFoundException;
import com.vetstore.repository.CourtRepository;
import com.vetstore.repository.CourtScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CourtScheduleService {

    private final CourtScheduleRepository scheduleRepository;
    private final CourtRepository courtRepository;

    @Transactional(readOnly = true)
    public List<CourtScheduleResponse> getSchedules(Long courtId) {

        if (!courtRepository.existsById(courtId)) {
            throw new ResourceNotFoundException(
                    "KhÃ´ng tÃ¬m tháº¥y court cÃ³ id = " + courtId
            );
        }

        return scheduleRepository
                .findByCourtIdOrderByDayOfWeek(courtId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<CourtScheduleResponse> updateSchedules(
            Long ownerId, Long courtId,
            List<CourtScheduleRequest> requests) {

        Court court = courtRepository.findById(courtId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y court cÃ³ id = " + courtId
                        )
                );

        if (!court.getVenue().getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException(
                    "Báº¡n khÃ´ng cÃ³ quyá»n cáº­p nháº­t schedule cá»§a court nÃ y"
            );
        }

        Set<Integer> seenDays = new HashSet<>();

        for (CourtScheduleRequest req : requests) {

            if (!req.getOpenTime().isBefore(req.getCloseTime())) {
                throw new ConflictException(
                        "openTime pháº£i nhá» hÆ¡n closeTime (dayOfWeek = "
                                + req.getDayOfWeek() + ")"
                );
            }

            if (!seenDays.add(req.getDayOfWeek())) {
                throw new ConflictException(
                        "dayOfWeek bá»‹ trÃ¹ng: " + req.getDayOfWeek()
                );
            }
        }

        scheduleRepository.deleteByCourtId(courtId);
        scheduleRepository.flush();

        List<CourtSchedule> schedules = requests.stream()
                .map(req -> {
                    CourtSchedule schedule = new CourtSchedule();
                    schedule.setCourt(court);
                    schedule.setDayOfWeek(req.getDayOfWeek());
                    schedule.setOpenTime(req.getOpenTime());
                    schedule.setCloseTime(req.getCloseTime());
                    schedule.setIsActive(
                            req.getIsActive() != null
                                    ? req.getIsActive() : true);
                    return schedule;
                })
                .toList();

        return scheduleRepository.saveAll(schedules)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CourtScheduleResponse toResponse(CourtSchedule s) {

        return new CourtScheduleResponse(
                s.getId(),
                s.getCourt().getId(),
                s.getDayOfWeek(),
                s.getOpenTime(),
                s.getCloseTime(),
                s.getIsActive(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}

