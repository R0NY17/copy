package de.fhdo.bottledrop.useraccess;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class UserAccessServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserAccessServiceApplication.class, args);
	}

}
