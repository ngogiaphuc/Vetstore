package com.vetstore.service;

import com.vetstore.dto.request.SportRequest;
import com.vetstore.dto.response.SportResponse;
import com.vetstore.entity.Sport;
import com.vetstore.enums.SportStatus;
import com.vetstore.exception.ConflictException;
import com.vetstore.exception.ResourceNotFoundException;
import com.vetstore.repository.SportRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SportService {

        private final SportRepository sportRepository;
        private final AzureBlobStorageService azureBlobStorageService;

        // =========================
        // GET ALL
        // =========================
        @Transactional(readOnly = true)
        public Page<SportResponse> getAllSports(
                        String keyword,
                        int page,
                        int size) {

                Pageable pageable = PageRequest.of(
                                page,
                                size,
                                Sort.by("id").ascending());

                Page<Sport> sports;

                if (keyword == null || keyword.isBlank()) {

                        sports = sportRepository.findAll(pageable);

                } else {

                        sports = sportRepository
                                        .findByNameContainingIgnoreCase(
                                                        keyword,
                                                        pageable);
                }

                return sports.map(this::toResponse);
        }

        // =========================
        // GET BY ID
        // =========================
        @Transactional(readOnly = true)
        public SportResponse getSportById(Long id) {

                Sport sport = findSportById(id);

                return toResponse(sport);
        }

        // =========================
        // CREATE
        // =========================
        @Transactional
        public SportResponse createSport(
                        SportRequest request) {

                String name = request
                                .getName()
                                .trim();

                // Kiá»ƒm tra trÃ¹ng tÃªn
                if (sportRepository
                                .existsByNameIgnoreCase(name)) {

                        throw new ConflictException(
                                        "MÃ´n thá»ƒ thao Ä‘Ã£ tá»“n táº¡i");
                }

                Sport sport = new Sport();

                sport.setName(name);
                sport.setDescription(
                                request.getDescription());
                sport.setIconUrl(
                                request.getIconUrl());

                // Sport má»›i máº·c Ä‘á»‹nh ACTIVE
                sport.setStatus(
                                SportStatus.ACTIVE);

                /*
                 * createdAt khÃ´ng cáº§n set á»Ÿ Ä‘Ã¢y.
                 * 
                 * @PrePersist trong Sport Entity
                 * sáº½ tá»± táº¡o.
                 */

                sportRepository.save(sport);

                return toResponse(sport);
        }

        // =========================
        // UPDATE
        // =========================
        @Transactional
        public SportResponse updateSport(
                        Long id,
                        SportRequest request) {

                Sport sport = findSportById(id);

                String newName = request
                                .getName()
                                .trim();

                Sport existingSport = sportRepository
                                .findByNameIgnoreCase(newName)
                                .orElse(null);

                if (existingSport != null
                                && !existingSport
                                                .getId()
                                                .equals(id)) {

                        throw new ConflictException(
                                        "TÃªn mÃ´n thá»ƒ thao Ä‘Ã£ tá»“n táº¡i");
                }

                sport.setName(newName);

                sport.setDescription(
                                request.getDescription());

                sport.setIconUrl(
                                request.getIconUrl());

                Sport updatedSport = sportRepository.saveAndFlush(sport);

                return toResponse(updatedSport);
        }

        // =========================
        // DELETE
        // =========================
        @Transactional
        public void deleteSport(Long id) {

                Sport sport = findSportById(id);

                sportRepository.delete(sport);
        }

        // =========================
        // FIND ENTITY
        // =========================
        private Sport findSportById(
                        Long id) {

                return sportRepository
                                .findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "KhÃ´ng tÃ¬m tháº¥y mÃ´n thá»ƒ thao cÃ³ id = "
                                                                + id));
        }

        // =========================
        // ENTITY -> RESPONSE DTO
        // =========================
        private SportResponse toResponse(
                        Sport sport) {

                return new SportResponse(
                                sport.getId(),
                                sport.getName(),
                                sport.getDescription(),
                                sport.getIconUrl(),
                                sport.getStatus(),
                                sport.getCreatedAt(),
                                sport.getUpdatedAt());
        }

        @Transactional
        public SportResponse updateIcon(
                Long id,
                MultipartFile file) {

        Sport sport =
                findSportById(id);

        String iconUrl =
                azureBlobStorageService
                        .uploadImage(
                                file,
                                "sports"
                        );

        sport.setIconUrl(iconUrl);

        Sport updatedSport =
                sportRepository
                        .saveAndFlush(sport);

        return toResponse(updatedSport);
        }
}
