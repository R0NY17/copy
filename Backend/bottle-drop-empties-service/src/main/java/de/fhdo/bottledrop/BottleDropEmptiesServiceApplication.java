package de.fhdo.bottledrop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class BottleDropEmptiesServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BottleDropEmptiesServiceApplication.class, args);
	}

}
