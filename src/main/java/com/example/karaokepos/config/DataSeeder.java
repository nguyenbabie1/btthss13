package com.example.karaokepos.config;

import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final CustomerRepository customerRepository;
    private final ServiceCategoryRepository categoryRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            Role adminRole = role("ADMIN", "System Admin");
            Role managerRole = role("MANAGER", "Branch Manager");
            Role cashierRole = role("CASHIER", "Receptionist/Cashier");
            Role staffRole = role("STAFF", "Room Staff");
            Role customerRole = role("CUSTOMER", "Customer");

            Branch branch = branchRepository.findAll().stream().findFirst()
                    .orElseGet(() -> branchRepository.save(Branch.builder().name("Demo Branch").address("Ho Chi Minh City").phone("0280000000").status(ActiveStatus.ACTIVE).build()));
            RoomType roomType = roomTypeRepository.findAll().stream().findFirst()
                    .orElseGet(() -> roomTypeRepository.save(RoomType.builder().name("VIP").capacity(10).hourlyRate(new BigDecimal("200000")).description("VIP room").status(ActiveStatus.ACTIVE).build()));
            if (roomRepository.findByBranchId(branch.getId()).isEmpty()) {
                roomRepository.save(Room.builder().branch(branch).roomType(roomType).roomCode("VIP-101").name("VIP 101").status(RoomStatus.AVAILABLE).build());
            }
            ServiceCategory category = categoryRepository.findAll().stream().findFirst()
                    .orElseGet(() -> categoryRepository.save(ServiceCategory.builder().name("Drink").description("Drink category").status(ActiveStatus.ACTIVE).build()));
            if (serviceItemRepository.findByBranchId(branch.getId()).isEmpty()) {
                serviceItemRepository.save(ServiceItem.builder().branch(branch).category(category).name("Beer").price(new BigDecimal("30000")).unit("can").status(ActiveStatus.ACTIVE).build());
            }
            user("admin@demo.com", "Admin", adminRole, branch);
            user("manager@demo.com", "Manager", managerRole, branch);
            user("cashier@demo.com", "Cashier", cashierRole, branch);
            user("staff@demo.com", "Staff", staffRole, branch);
            User customer = user("customer@demo.com", "Customer", customerRole, branch);
            if (customerRepository.findByUserId(customer.getId()).isEmpty()) {
                customerRepository.save(Customer.builder().user(customer).fullName(customer.getFullName()).email(customer.getEmail()).phone("0900000001").build());
            }
        };
    }

    private Role role(String code, String name) {
        return roleRepository.findByCode(code).orElseGet(() -> roleRepository.save(Role.builder().code(code).name(name).build()));
    }

    private User user(String email, String fullName, Role role, Branch branch) {
        return userRepository.findByEmail(email).orElseGet(() -> userRepository.save(User.builder()
                .email(email).fullName(fullName).phone(null).passwordHash(passwordEncoder.encode("123456"))
                .role(role).branch(branch).status(UserStatus.ACTIVE).build()));
    }
}
