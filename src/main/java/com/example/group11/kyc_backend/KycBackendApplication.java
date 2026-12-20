package com.example.group11.kyc_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class KycBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(KycBackendApplication.class, args);
	}

}
