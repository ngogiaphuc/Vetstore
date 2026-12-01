package com.vetstore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "pets")
@Getter
@Setter
@NoArgsConstructor
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String species; // ChÃ³, MÃ¨o, Chim, Thá», KhÃ¡c

    @Column(length = 100)
    private String breed; // Giá»‘ng loÃ i (vÃ­ dá»¥: Corgi, Poodle, MÃ¨o Ta, MÃ¨o Ba TÆ°...)

    private Integer age; // Tuá»•i (hoáº·c thÃ¡ng)

    private Double weight; // CÃ¢n náº·ng (kg)

    @Column(length = 20)
    private String gender; // Äá»±c, CÃ¡i

    @Column(columnDefinition = "TEXT")
    private String notes; // Tiá»n sá»­ bá»‡nh, dá»‹ á»©ng

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}


