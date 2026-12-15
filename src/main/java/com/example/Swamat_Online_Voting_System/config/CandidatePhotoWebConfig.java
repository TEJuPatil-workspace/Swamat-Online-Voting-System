
package com.example.Swamat_Online_Voting_System.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CandidatePhotoWebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        Path uploadDirectory = Paths
                .get("uploads", "candidates")
                .toAbsolutePath()
                .normalize();

        registry.addResourceHandler("/uploads/candidates/**")
                .addResourceLocations(uploadDirectory.toUri().toString());
    }
}
