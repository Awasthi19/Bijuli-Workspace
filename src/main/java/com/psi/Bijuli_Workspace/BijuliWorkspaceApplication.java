package com.psi.Bijuli_Workspace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableCaching
@SpringBootApplication
public class BijuliWorkspaceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BijuliWorkspaceApplication.class, args);
	}

}
