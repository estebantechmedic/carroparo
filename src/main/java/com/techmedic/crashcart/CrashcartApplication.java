package com.techmedic.crashcart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CrashcartApplication {

	public static void main(String[] args) {
		SpringApplication.run(CrashcartApplication.class, args);
	}

}
