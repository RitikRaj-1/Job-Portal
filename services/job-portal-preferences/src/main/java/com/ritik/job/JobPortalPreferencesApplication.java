package com.ritik.job;

import com.ritik.job.config.LocalDotenvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.ritik.job.client")
public class JobPortalPreferencesApplication {

	public static void main(String[] args) {
		LocalDotenvLoader.load();
		SpringApplication.run(JobPortalPreferencesApplication.class, args);
	}

}
