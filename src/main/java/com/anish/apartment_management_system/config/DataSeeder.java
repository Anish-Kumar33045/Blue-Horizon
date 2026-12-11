package com.anish.apartment_management_system.config;

import com.anish.apartment_management_system.entity.Notice;
import com.anish.apartment_management_system.entity.User;
import com.anish.apartment_management_system.entity.enums.AuthProvider;
import com.anish.apartment_management_system.entity.enums.NoticeVisibility;
import com.anish.apartment_management_system.entity.enums.Role;
import com.anish.apartment_management_system.repository.NoticeRepository;
import com.anish.apartment_management_system.repository.UserRepository;
import com.anish.apartment_management_system.service.ApartmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final boolean seedEnabled;
    private final ApartmentService apartmentService;
    private final UserRepository userRepository;
    private final NoticeRepository noticeRepository;
    private final PasswordEncoder passwordEncoder;

    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(
            @Value("${app.seed.enabled:true}") boolean seedEnabled,
            @Value("${app.seed.admin-email}") String adminEmail,
            @Value("${app.seed.admin-password}") String adminPassword,
            ApartmentService apartmentService,
            UserRepository userRepository,
            NoticeRepository noticeRepository,
            PasswordEncoder passwordEncoder) {

        this.seedEnabled = seedEnabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.apartmentService = apartmentService;
        this.userRepository = userRepository;
        this.noticeRepository = noticeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (!seedEnabled) {
            log.info("Database seeding is disabled.");
            return;
        }

        /*
         * Creates the basic apartment structure:
         * Blocks, floors, flats, parking slots, etc.
         */
        apartmentService.ensureStructureSeeded();

        /*
         * Create initial ADMIN only.
         *
         * Staff and Residents will be created by the Admin
         * through the application.
         */
        User admin = userRepository.findByEmailIgnoreCase(adminEmail)
                .orElseGet(() -> createAdmin());

        /*
         * Create initial notices only if none exist.
         */
        if (noticeRepository.count() == 0) {
            createInitialNotices(admin);
        }

        log.info(
                "Blue Horizon production seed complete. Flats: {}",
                "Apartment structure initialized"
        );
    }

    private User createAdmin() {

        User admin = new User();

        admin.setEmail(adminEmail.trim().toLowerCase());
        admin.setFullName("Blue Horizon Administrator");
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));

        admin.setRole(Role.ADMIN);
        admin.setAuthProvider(AuthProvider.LOCAL);
        admin.setEmailVerified(true);
        admin.setActive(true);

        User savedAdmin = userRepository.save(admin);

        log.info("Initial administrator account created: {}", adminEmail);

        return savedAdmin;
    }

    private void createInitialNotices(User admin) {

        Notice welcome = new Notice();

        welcome.setTitle("Welcome to Blue Horizon");
        welcome.setContent(
                "Please keep common areas clean and follow visitor entry protocols."
        );
        welcome.setVisibility(NoticeVisibility.BOTH);
        welcome.setCreatedBy(admin);

        noticeRepository.save(welcome);


        Notice waterMaintenance = new Notice();

        waterMaintenance.setTitle("Water Maintenance");
        waterMaintenance.setContent(
                "Water supply maintenance announcements will be posted here."
        );
        waterMaintenance.setVisibility(NoticeVisibility.RESIDENT);
        waterMaintenance.setCreatedBy(admin);

        noticeRepository.save(waterMaintenance);


        Notice staffBriefing = new Notice();

        staffBriefing.setTitle("Staff Information");
        staffBriefing.setContent(
                "Important staff announcements will be posted here."
        );
        staffBriefing.setVisibility(NoticeVisibility.STAFF);
        staffBriefing.setCreatedBy(admin);

        noticeRepository.save(staffBriefing);
    }
}