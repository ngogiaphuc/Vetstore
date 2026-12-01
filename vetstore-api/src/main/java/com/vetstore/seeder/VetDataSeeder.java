package com.vetstore.seeder;

import com.vetstore.constant.Roles;
import com.vetstore.entity.*;
import com.vetstore.enums.UserStatus;
import com.vetstore.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class VetDataSeeder {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final VetServiceRepository vetServiceRepository;
    private final DoctorRepository doctorRepository;
    private final PetRepository petRepository;
    private final AppointmentRepository appointmentRepository;

    public void seed() {
        seedUsersAndRoles();
        seedVetServices();
        seedDoctors();
        seedSamplePets();
        log.info("Dá»¯ liá»‡u máº«u ThÃº Y (VetCare) Ä‘Ã£ Ä‘Æ°á»£c náº¡p thÃ nh cÃ´ng.");
    }

    private void seedUsersAndRoles() {
        // Táº¡o tÃ i khoáº£n BÃ¡c sÄ© thÃº y máº·c Ä‘á»‹nh: vet / vet123
        if (!userRepository.existsByUsername("vet")) {
            User vetUser = new User();
            vetUser.setUsername("vet");
            vetUser.setEmail("vet@vetcare.vn");
            vetUser.setPasswordHash(passwordEncoder.encode("vet123"));
            vetUser.setStatus(UserStatus.ACTIVE);

            UserProfile profile = new UserProfile();
            profile.setFullName("BS. Nguyá»…n HoÃ ng Long");
            profile.setPhone("0912345678");
            profile.setUser(vetUser);
            vetUser.setProfile(profile);
            userRepository.save(vetUser);

            Role vetRole = roleRepository.findByName(Roles.VET)
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setName(Roles.VET);
                        return roleRepository.save(r);
                    });

            UserRole ur = new UserRole();
            ur.setId(new UserRoleId(vetUser.getId(), vetRole.getId()));
            ur.setUser(vetUser);
            ur.setRole(vetRole);
            userRoleRepository.save(ur);
        }

        // Táº¡o tÃ i khoáº£n KhÃ¡ch hÃ ng máº«u: customer / customer123
        if (!userRepository.existsByUsername("customer")) {
            User custUser = new User();
            custUser.setUsername("customer");
            custUser.setEmail("khachhang@gmail.com");
            custUser.setPasswordHash(passwordEncoder.encode("customer123"));
            custUser.setStatus(UserStatus.ACTIVE);

            UserProfile profile = new UserProfile();
            profile.setFullName("Tráº§n Thá»‹ Mai");
            profile.setPhone("0987654321");
            profile.setUser(custUser);
            custUser.setProfile(profile);
            userRepository.save(custUser);

            Role userRole = roleRepository.findByName(Roles.USER)
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setName(Roles.USER);
                        return roleRepository.save(r);
                    });

            UserRole ur = new UserRole();
            ur.setId(new UserRoleId(custUser.getId(), userRole.getId()));
            ur.setUser(custUser);
            ur.setRole(userRole);
            userRoleRepository.save(ur);
        }
    }

    private void seedVetServices() {
        if (vetServiceRepository.count() > 0) return;

        List<VetService> services = List.of(
            createService("KhÃ¡m tá»•ng quÃ¡t & Cháº©n Ä‘oÃ¡n lÃ¢m sÃ ng", "Kiá»ƒm tra toÃ n diá»‡n tai, máº¯t, mÅ©i há»ng, nghe tim phá»•i, Ä‘o thÃ¢n nhiá»‡t vÃ  tÆ° váº¥n sá»©c khá»e thÃº cÆ°ng.", BigDecimal.valueOf(150000), 30, "EXAMINATION", "https://images.unsplash.com/photo-1628009368231-7bb7cfcb0def?w=500"),
            createService("TiÃªm phÃ²ng Váº¯c xin 7 bá»‡nh cho ChÃ³", "PhÃ²ng ngá»«a Care, Parvovirus, ViÃªm gan truyá»n nhiá»…m, Ho cÅ©i chÃ³, CÃºm, PhÃ³ cÃºm vÃ  Leptospira.", BigDecimal.valueOf(250000), 20, "VACCINATION", "https://images.unsplash.com/photo-1576201836106-db1758fd1c97?w=500"),
            createService("TiÃªm phÃ²ng Váº¯c xin 4 bá»‡nh cho MÃ¨o", "PhÃ²ng ngá»«a giáº£m báº¡ch cáº§u, viÃªm mÅ©i khÃ­ quáº£n, Calicivirus vÃ  Chlamydia.", BigDecimal.valueOf(220000), 20, "VACCINATION", "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=500"),
            createService("SiÃªu Ã¢m á»• bá»¥ng & Cháº©n Ä‘oÃ¡n hÃ¬nh áº£nh", "SiÃªu Ã¢m mÃ u kiá»ƒm tra thai ká»³, phÃ¡t hiá»‡n dá»‹ váº­t Ä‘Æ°á»ng ruá»™t, sá»i bÃ ng quang, gan tháº­n.", BigDecimal.valueOf(300000), 35, "EXAMINATION", "https://images.unsplash.com/photo-1583337130417-3346a1be7dee?w=500"),
            createService("Pháº«u thuáº­t Triá»‡t sáº£n MÃ¨o cÃ¡i / ChÃ³ cÃ¡i", "Pháº«u thuáº­t cÃ´ng nghá»‡ ná»™i soi vÃ  gÃ¢y mÃª khÃ­ dung an toÃ n, khÃ´ng Ä‘au, mau lÃ nh váº¿t má»•.", BigDecimal.valueOf(800000), 60, "SURGERY", "https://images.unsplash.com/photo-1548767797-d8c844163c4c?w=500"),
            createService("Combo Spa Táº¯m dÆ°á»¡ng & Cáº¯t tá»‰a lÃ´ng chuyÃªn nghiá»‡p", "Táº¯m massage dÆ°á»£c liá»‡u tháº£o má»™c, váº¯t tuyáº¿n hÃ´i, vá»‡ sinh tai, cáº¯t mÃ i mÃ³ng, sáº¥y phá»“ng vÃ  táº¡o kiá»ƒu dÃ¡ng Ä‘áº¹p.", BigDecimal.valueOf(350000), 60, "SPA_GROOMING", "https://images.unsplash.com/photo-1516734212186-a967f81ad0d7?w=500"),
            createService("Láº¥y cao rÄƒng & Vá»‡ sinh khoang miá»‡ng báº±ng sÃ³ng siÃªu Ã¢m", "LÃ m sáº¡ch máº£ng bÃ¡m vÃ´i rÄƒng, trá»‹ hÃ´i miá»‡ng, báº£o vá»‡ nÆ°á»›u vÃ  ngÄƒn ngá»«a rá»¥ng rÄƒng sá»›m.", BigDecimal.valueOf(400000), 45, "DENTAL", "https://images.unsplash.com/photo-1537151625747-768eb6cf92b2?w=500")
        );

        vetServiceRepository.saveAll(services);
    }

    private VetService createService(String name, String desc, BigDecimal price, int duration, String category, String img) {
        VetService s = new VetService();
        s.setName(name);
        s.setDescription(desc);
        s.setPrice(price);
        s.setDurationMinutes(duration);
        s.setCategory(category);
        s.setImageUrl(img);
        s.setStatus("ACTIVE");
        return s;
    }

    private void seedDoctors() {
        if (doctorRepository.count() > 0) return;

        User vetUser = userRepository.findByUsername("vet").orElse(null);

        Doctor doc1 = new Doctor();
        doc1.setUser(vetUser);
        doc1.setFullName("BS. Nguyá»…n HoÃ ng Long");
        doc1.setSpecialization("Ngoáº¡i khoa & Pháº«u thuáº­t mÃ´ má»m");
        doc1.setLicenseNumber("VET-HCM-2018-0912");
        doc1.setExperienceYears(8);
        doc1.setBio("Tá»‘t nghiá»‡p Äáº¡i há»c NÃ´ng LÃ¢m TP.HCM, chá»©ng chá»‰ tu nghiá»‡p pháº«u thuáº­t thÃº y táº¡i ThÃ¡i Lan. ÄÃ£ thá»±c hiá»‡n hÆ¡n 3.000 ca pháº«u thuáº­t thÃ nh cÃ´ng.");
        doc1.setPhone("0912345678");
        doc1.setEmail("bslong@vetcare.vn");
        doc1.setAvatarUrl("https://images.unsplash.com/photo-1622253692010-333f2da6031d?w=300");
        doc1.setIsAvailable(true);
        doc1.setRating(4.9);
        doctorRepository.save(doc1);

        Doctor doc2 = new Doctor();
        doc2.setFullName("ThS.BS. LÃª Quá»³nh Anh");
        doc2.setSpecialization("Ná»™i khoa & Da liá»…u thÃº cÆ°ng");
        doc2.setLicenseNumber("VET-HCM-2020-0455");
        doc2.setExperienceYears(6);
        doc2.setBio("Tháº¡c sÄ© ThÃº y, chuyÃªn gia Ä‘iá»u trá»‹ cÃ¡c bá»‡nh náº¥m da, gháº» Demodex máº¡n tÃ­nh vÃ  dá»‹ á»©ng miá»…n dá»‹ch trÃªn chÃ³ mÃ¨o.");
        doc2.setPhone("0934567890");
        doc2.setEmail("bsquynhanh@vetcare.vn");
        doc2.setAvatarUrl("https://images.unsplash.com/photo-1594824813629-455b9e075c32?w=300");
        doc2.setIsAvailable(true);
        doc2.setRating(5.0);
        doctorRepository.save(doc2);
    }

    private void seedSamplePets() {
        if (petRepository.count() > 0) return;

        User customer = userRepository.findByUsername("customer").orElse(null);
        if (customer == null) return;

        Pet pet1 = new Pet();
        pet1.setName("Báº¯p");
        pet1.setSpecies("ChÃ³");
        pet1.setBreed("Corgi Pembroke");
        pet1.setAge(2);
        pet1.setWeight(11.5);
        pet1.setGender("Äá»±c");
        pet1.setNotes("Dá»‹ á»©ng vá»›i háº£i sáº£n. ÄÃ£ tiÃªm phÃ²ng dáº¡i nÄƒm 2025.");
        pet1.setImageUrl("https://images.unsplash.com/photo-1612536057832-2ff7ead58194?w=500");
        pet1.setOwner(customer);
        petRepository.save(pet1);

        Pet pet2 = new Pet();
        pet2.setName("Miu Miu");
        pet2.setSpecies("MÃ¨o");
        pet2.setBreed("MÃ¨o Anh lÃ´ng ngáº¯n (British Shorthair)");
        pet2.setAge(1);
        pet2.setWeight(4.2);
        pet2.setGender("CÃ¡i");
        pet2.setNotes("BÃ© ráº¥t ngoan, tÃ­nh nhÃ¡t ngÆ°á»i láº¡.");
        pet2.setImageUrl("https://images.unsplash.com/photo-1574158622682-e40e69881006?w=500");
        pet2.setOwner(customer);
        petRepository.save(pet2);
    }
}


