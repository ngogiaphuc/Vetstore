package com.vetstore.service;

import com.vetstore.dto.request.CourtPriceRequest;
import com.vetstore.dto.response.CourtPriceResponse;
import com.vetstore.entity.Court;
import com.vetstore.entity.CourtPrice;
import com.vetstore.entity.TimeSlot;
import com.vetstore.exception.ConflictException;
import com.vetstore.exception.ForbiddenException;
import com.vetstore.exception.ResourceNotFoundException;
import com.vetstore.repository.CourtPriceRepository;
import com.vetstore.repository.CourtRepository;
import com.vetstore.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourtPriceService {

    private final CourtPriceRepository priceRepository;
    private final CourtRepository courtRepository;
    private final TimeSlotRepository timeSlotRepository;

    @Transactional(readOnly = true)
    public List<CourtPriceResponse> getPrices(Long courtId) {

        if (!courtRepository.existsById(courtId)) {
            throw new ResourceNotFoundException(
                    "KhÃ´ng tÃ¬m tháº¥y court cÃ³ id = " + courtId
            );
        }

        return priceRepository
                .findByCourtIdOrderByDayOfWeekAscTimeSlotStartTimeAsc(courtId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<CourtPriceResponse> updatePrices(
            Long ownerId, Long courtId,
            List<CourtPriceRequest> requests) {

        Court court = courtRepository.findById(courtId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y court cÃ³ id = " + courtId
                        )
                );

        if (!court.getVenue().getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException(
                    "Báº¡n khÃ´ng cÃ³ quyá»n cáº­p nháº­t giÃ¡ cá»§a court nÃ y"
            );
        }

        priceRepository.deleteByCourtId(courtId);
        priceRepository.flush();

        List<CourtPrice> prices = requests.stream()
                .map(req -> {

                    TimeSlot timeSlot = timeSlotRepository
                            .findById(req.getTimeSlotId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "KhÃ´ng tÃ¬m tháº¥y time slot cÃ³ id = "
                                                    + req.getTimeSlotId()
                                    )
                            );

                    CourtPrice price = new CourtPrice();
                    price.setCourt(court);
                    price.setTimeSlot(timeSlot);
                    price.setDayOfWeek(req.getDayOfWeek());
                    price.setPrice(req.getPrice());
                    price.setEffectiveFrom(req.getEffectiveFrom());
                    price.setEffectiveTo(req.getEffectiveTo());

                    return price;
                })
                .toList();

        return priceRepository.saveAll(prices)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CourtPriceResponse toResponse(CourtPrice p) {

        return new CourtPriceResponse(
                p.getId(),
                p.getCourt().getId(),
                p.getTimeSlot().getId(),
                p.getTimeSlot().getStartTime(),
                p.getTimeSlot().getEndTime(),
                p.getDayOfWeek(),
                p.getPrice(),
                p.getEffectiveFrom(),
                p.getEffectiveTo(),
                p.getStatus(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}

