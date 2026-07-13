package com.authnz;

import com.authnz.config.AuthnzProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AuthnzProperties.class)
public class AuthnzApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthnzApplication.class, args);
	}

}
