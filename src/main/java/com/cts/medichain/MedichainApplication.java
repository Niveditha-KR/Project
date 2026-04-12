package com.cts.medichain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class MedichainApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedichainApplication.class, args);
	}

}
