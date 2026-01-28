package com.example.SpringBatchSample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.example.SpringBatch"})
public class SpringBatchSampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBatchSampleApplication.class, args);
		System.out.println("this is a test");
	}

}
