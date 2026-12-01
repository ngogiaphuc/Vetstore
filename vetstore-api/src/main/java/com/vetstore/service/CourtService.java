package com.vetstore.service;

import com.vetstore.dto.request.CourtRequest;
import com.vetstore.dto.response.CourtResponse;
import com.vetstore.dto.response.CourtSummaryDto;
import com.vetstore.entity.Court;
import com.vetstore.entity.Sport;
import com.vetstore.entity.Venue;
import com.vetstore.exception.ForbiddenException;
import com.vetstore.exception.ResourceNotFoundException;
import com.vetstore.repository.CourtRepository;
import com.vetstore.repository.SportRepository;
import com.vetstore.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourtService {

    private final CourtRepository courtRepository;
    private final VenueRepository venueRepository;
    private final SportRepository sportRepository;

    @Transactional(readOnly = true)
    public Page<CourtResponse> searchCourts(
            String keyword, Long sportId, Long venueId,
            String status, int page, int size,
            String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return courtRepository
                .search(keyword, sportId, venueId, status, pageable)
                .map(this::toCourtResponse);
    }

    @Transactional(readOnly = true)
    public Page<CourtSummaryDto> searchCourtSummaries(
            String keyword, Long sportId, Long venueId,
            String status, int page, int size,
            String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return courtRepository
                .search(keyword, sportId, venueId, status, pageable)
                .map(this::toCourtSummaryDto);
    }

    @Transactional(readOnly = true)
    public Page<CourtResponse> searchCourtsByOwner(
            Long ownerId, String keyword, Long sportId,
            Long venueId, String status, int page, int size,
            String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return courtRepository.searchByOwner(
                        ownerId, keyword, sportId, venueId,
                        status, pageable)
                .map(this::toCourtResponse);
    }

    @Transactional(readOnly = true)
    public CourtResponse getCourtById(Long id) {

        Court court = courtRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y court cÃ³ id = " + id
                        )
                );

        return toCourtResponse(court);
    }

    @Transactional(readOnly = true)
    public CourtSummaryDto getCourtSummary(Long id) {

        Court court = courtRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y court cÃ³ id = " + id
                        )
                );

        return toCourtSummaryDto(court);
    }

    @Transactional
    public CourtResponse createCourt(
            Long ownerId, CourtRequest request) {

        Venue venue = venueRepository.findById(request.getVenueId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y venue cÃ³ id = "
                                        + request.getVenueId()
                        )
                );

        if (!venue.getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException(
                    "Báº¡n khÃ´ng cÃ³ quyá»n táº¡o court trong venue nÃ y"
            );
        }

        Sport sport = sportRepository.findById(request.getSportId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y sport cÃ³ id = "
                                        + request.getSportId()
                        )
                );

        Court court = new Court();

        court.setVenue(venue);
        court.setSport(sport);
        court.setName(request.getName());
        court.setDescription(request.getDescription());
        court.setImageUrl(request.getImageUrl());
        court.setCourtType(request.getCourtType());
        court.setCapacity(request.getCapacity());

        court = courtRepository.save(court);

        return toCourtResponse(court);
    }

    @Transactional
    public CourtResponse updateCourt(
            Long ownerId, Long courtId, CourtRequest request) {

        Court court = courtRepository.findById(courtId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y court cÃ³ id = " + courtId
                        )
                );

        if (!court.getVenue().getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException(
                    "Báº¡n khÃ´ng cÃ³ quyá»n sá»­a court nÃ y"
            );
        }

        if (!court.getVenue().getId().equals(request.getVenueId())) {

            Venue newVenue = venueRepository
                    .findById(request.getVenueId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "KhÃ´ng tÃ¬m tháº¥y venue cÃ³ id = "
                                            + request.getVenueId()
                            )
                    );

            if (!newVenue.getOwner().getId().equals(ownerId)) {
                throw new ForbiddenException(
                        "Báº¡n khÃ´ng cÃ³ quyá»n chuyá»ƒn court sang venue nÃ y"
                );
            }

            court.setVenue(newVenue);
        }

        Sport sport = sportRepository.findById(request.getSportId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "KhÃ´ng tÃ¬m tháº¥y sport cÃ³ id = "
                                        + request.getSportId()
                        )
                );

        court.setSport(sport);
        court.setName(request.getName());
        court.setDescription(request.getDescription());
        court.setImageUrl(request.getImageUrl());
        court.setCourtType(request.getCourtType());
        court.setCapacity(request.getCapacity());

        court = courtRepository.save(court);

        return toCourtResponse(court);
    }

    private CourtResponse toCourtResponse(Court court) {

        return new CourtResponse(
                court.getId(),
                court.getVenue().getId(),
                court.getVenue().getName(),
                court.getSport().getId(),
                court.getSport().getName(),
                court.getName(),
                court.getDescription(),
                court.getImageUrl(),
                court.getCourtType(),
                court.getCapacity(),
                court.getStatus(),
                court.getCreatedAt(),
                court.getUpdatedAt()
        );
    }

    private CourtSummaryDto toCourtSummaryDto(Court court) {

        return new CourtSummaryDto(
                court.getId(),
                court.getName(),
                court.getVenue().getId(),
                court.getSport().getId()
        );
    }
}

