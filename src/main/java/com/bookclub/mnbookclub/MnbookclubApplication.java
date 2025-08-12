package com.bookclub.mnbookclub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.bookclub")
@EntityScan(basePackages = "com.bookclub.model")
@EnableJpaRepositories(basePackages = "com.bookclub.repository")
@ComponentScan(basePackages = "com.bookclub")
public class MnbookclubApplication {

	public static void main(String[] args) {
		System.out.println("Starting the book club app");
		SpringApplication.run(MnbookclubApplication.class, args);
	}

}
