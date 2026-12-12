package com.lokio;

import org.springframework.boot.SpringApplication;

public class TestLokioBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(LokioBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
