package com.vetstore.service;

import com.vetstore.dto.request.AppointmentRequest;
import com.vetstore.dto.response.AppointmentResponse;
import com.vetstore.entity.*;
import com.vetstore.exception.ForbiddenException;
import com.vetstore.exception.ResourceNotFoundException;
import com.vetstore.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final VetServiceRepository vetServiceRepository;
    private final DoctorRepository doctorRepository;
    private final EmailService emailService;

    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request, Long userId) {
        User customer = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("KhÃ´ng tÃ¬m tháº¥y khÃ¡ch hÃ ng"));

        Pet pet = petRepository.findById(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("KhÃ´ng tÃ¬m tháº¥y thÃº cÆ°ng"));

        VetService service = vetServiceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("KhÃ´ng tÃ¬m tháº¥y dá»‹ch vá»¥"));

        Doctor doctor = null;
        if (request.getDoctorId() != null) {
            doctor = doctorRepository.findById(request.getDoctorId()).orElse(null);
        } else {
            // Tá»± Ä‘á»™ng phÃ¢n cÃ´ng bÃ¡c sÄ© kháº£ dá»¥ng Ä‘áº§u tiÃªn náº¿u ngÆ°á»i dÃ¹ng khÃ´ng chá»n
            List<Doctor> doctors = doctorRepository.findByIsAvailableTrue();
            if (!doctors.isEmpty()) {
                doctor = doctors.get(0);
            }
        }

        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomSuffix = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        String appointmentCode = "VET-" + datePrefix + "-" + randomSuffix;

        Appointment appointment = new Appointment();
        appointment.setAppointmentCode(appointmentCode);
        appointment.setCustomer(customer);
        appointment.setPet(pet);
        appointment.setDoctor(doctor);
        appointment.setService(service);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setStatus("PENDING");
        appointment.setNotes(request.getNotes());
        appointment.setTotalAmount(service.getPrice());
        appointment.setPaymentStatus("UNPAID");

        appointment = appointmentRepository.save(appointment);

        // Gá»­i email xÃ¡c nháº­n
        try {
            emailService.sendAppointmentConfirmation(appointment);
        } catch (Exception ex) {
            log.warn("KhÃ´ng thá»ƒ gá»­i email xÃ¡c nháº­n: {}", ex.getMessage());
        }

        return mapToResponse(appointment);
    }

    public List<AppointmentResponse> getAppointmentsByUser(Long userId) {
        return appointmentRepository.findByCustomerIdOrderByAppointmentDateDescAppointmentTimeDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<AppointmentResponse> getAppointmentsByDoctorUser(Long doctorUserId) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("BÃ¡c sÄ© khÃ´ng tá»“n táº¡i"));
        return appointmentRepository.findByDoctorIdOrderByAppointmentDateDescAppointmentTimeDesc(doctor.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<AppointmentResponse> getAllAppointments() {
        return appointmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AppointmentResponse getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("KhÃ´ng tÃ¬m tháº¥y lá»‹ch háº¹n ID: " + id));
        return mapToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse updateStatus(Long id, String status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("KhÃ´ng tÃ¬m tháº¥y lá»‹ch háº¹n ID: " + id));
        appointment.setStatus(status.toUpperCase());
        return mapToResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse cancelAppointment(Long id, Long userId) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("KhÃ´ng tÃ¬m tháº¥y lá»‹ch háº¹n ID: " + id));

        if (!appointment.getCustomer().getId().equals(userId)) {
            throw new ForbiddenException("Báº¡n khÃ´ng thá»ƒ há»§y lá»‹ch háº¹n cá»§a ngÆ°á»i khÃ¡c");
        }

        appointment.setStatus("CANCELLED");
        return mapToResponse(appointmentRepository.save(appointment));
    }

    private AppointmentResponse mapToResponse(Appointment a) {
        String customerName = a.getCustomer().getProfile() != null 
                ? a.getCustomer().getProfile().getFullName() 
                : a.getCustomer().getUsername();

        String customerPhone = a.getCustomer().getProfile() != null 
                ? a.getCustomer().getProfile().getPhone() 
                : "";

        return AppointmentResponse.builder()
                .id(a.getId())
                .appointmentCode(a.getAppointmentCode())
                .customerId(a.getCustomer().getId())
                .customerName(customerName)
                .customerPhone(customerPhone)
                .petId(a.getPet().getId())
                .petName(a.getPet().getName())
                .petSpecies(a.getPet().getSpecies())
                .doctorId(a.getDoctor() != null ? a.getDoctor().getId() : null)
                .doctorName(a.getDoctor() != null ? a.getDoctor().getFullName() : "ChÆ°a chá»‰ Ä‘á»‹nh")
                .serviceId(a.getService().getId())
                .serviceName(a.getService().getName())
                .appointmentDate(a.getAppointmentDate())
                .appointmentTime(a.getAppointmentTime())
                .status(a.getStatus())
                .notes(a.getNotes())
                .totalAmount(a.getTotalAmount())
                .paymentStatus(a.getPaymentStatus())
                .createdAt(a.getCreatedAt())
                .build();
    }
}


