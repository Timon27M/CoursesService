package com.example.CoursesService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CoursesServiceApplication {

	static void main(String[] args) {
		SpringApplication.run(CoursesServiceApplication.class, args);
	}

}
