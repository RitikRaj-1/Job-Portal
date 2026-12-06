package com.ritik.job;

import com.ritik.job.config.LocalDotenvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JobPortalResumeServiceApplication {

	public static void main(String[] args) {
		LocalDotenvLoader.load();
		SpringApplication.run(JobPortalResumeServiceApplication.class, args);
	}

}
