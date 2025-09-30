package com.faunatracker.fauna;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.RestController;


@RestController
@SpringBootApplication
public class FaunaApplication {
	public static void main(String[] args) {
		SpringApplication.run(FaunaApplication.class, args);
	}
}
