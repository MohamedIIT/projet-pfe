package com.example.exccompare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import com.example.exccompare.model.User;
import com.example.exccompare.model.Role;
import com.example.exccompare.repository.UserRepository;
import com.example.exccompare.model.GlobalConfig;
import com.example.exccompare.repository.GlobalConfigRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@SuppressWarnings("null")
public class ExccompareApplication {

	public static void main(String[] args) {
		SpringApplication.run(ExccompareApplication.class, args);
	}

	@Bean
	public CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder,
			GlobalConfigRepository configRepository) {
		return args -> {
			if (userRepository.findByEmail("admin@example.com").isEmpty()) {
				User admin = User.builder()
						.firstname("Admin")
						.lastname("System")
						.email("admin@example.com")
						.password(passwordEncoder.encode("admin"))
						.role(Role.ADMIN)
						.build();
				userRepository.save(admin);
			}
			if (userRepository.findByEmail("po@example.com").isEmpty()) {
				User po = User.builder()
						.firstname("Product")
						.lastname("Owner")
						.email("po@example.com")
						.password(passwordEncoder.encode("po"))
						.role(Role.PRODUCT_OWNER)
						.build();
				userRepository.save(po);
			}
			if (userRepository.findByEmail("test@example.com").isEmpty()) {
				User testeur = User.builder()
						.firstname("Testeur")
						.lastname("QC")
						.email("test@example.com")
						.password(passwordEncoder.encode("test"))
						.role(Role.TESTEUR)
						.build();
				userRepository.save(testeur);
			}

			if (configRepository.count() == 0) {
				GlobalConfig config = new GlobalConfig();
				config.setYamlFilePath("/Users/mac/Desktop/projet hiba /backend/default-config.yaml");
				config.setUploadedBy("SYSTEM");
				configRepository.save(config);
			}
		};
	}
}
