package com.intelligence;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class MeetingIntelligenceSvcApplication {

	public static void main(String[] args) {
		SpringApplication.run(MeetingIntelligenceSvcApplication.class, args);
	}

}
