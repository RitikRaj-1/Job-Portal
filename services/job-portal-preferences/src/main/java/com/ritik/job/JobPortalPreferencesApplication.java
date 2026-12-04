package com.ritik.job;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.ritik.job.client")
public class JobPortalPreferencesApplication {

	public static void main(String[] args) {
		SpringApplication.run(JobPortalPreferencesApplication.class, args);
	}

}
