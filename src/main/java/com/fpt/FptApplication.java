package com.fpt;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FptApplication {

	public static void main(String[] args) {
		SpringApplication.run(FptApplication.class, args);
	}

	@Bean
    public ModelMapper modelMapper() {
		ModelMapper modelMapper = new ModelMapper();
		// CRITICAL: This ensures that if a field is not passed in the DTO (is null), 
        // it won't overwrite the default values already set in your Entity.
        modelMapper.getConfiguration().setSkipNullEnabled(true);
        return modelMapper;
	}
}
