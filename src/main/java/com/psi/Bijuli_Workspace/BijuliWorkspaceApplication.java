package com.psi.Bijuli_Workspace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BijuliWorkspaceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BijuliWorkspaceApplication.class, args);
	}

}