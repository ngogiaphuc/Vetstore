package com.vetstore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_records")
@Getter
@Setter
@NoArgsConstructor
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(columnDefinition = "TEXT")
    private String symptoms; // Triá»‡u chá»©ng lÃ¢m sÃ ng

    @Column(nullable = false, length = 255)
    private String diagnosis; // Cháº©n Ä‘oÃ¡n bá»‡nh

    @Column(columnDefinition = "TEXT")
    private String treatment; // HÆ°á»›ng Ä‘iá»u trá»‹

    @Column(columnDefinition = "TEXT")
    private String prescription; // ÄÆ¡n thuá»‘c vÃ  hÆ°á»›ng dáº«n sá»­ dá»¥ng

    @Column(columnDefinition = "TEXT")
    private String doctorNotes; // Lá»i dáº·n chÄƒm sÃ³c táº¡i nhÃ 

    @Column(name = "re_examination_date")
    private LocalDate reExaminationDate; // NgÃ y tÃ¡i khÃ¡m

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}


