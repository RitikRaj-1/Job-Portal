package com.ritik.job;

import com.ritik.job.config.LocalDotenvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.ritik.job.client")
@EnableAsync
public class JobPortalApplicationServiceApplication {

	public static void main(String[] args) {
		LocalDotenvLoader.load();
		SpringApplication.run(JobPortalApplicationServiceApplication.class, args);
	}

}
