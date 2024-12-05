package com.coralpay.octoplus.config;


import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CustomWebMvcAutoConfig implements WebMvcConfigurer {

    @Value("${external-resource-location}")
    private String externalResourceLocation;

    @Override
    public void addResourceHandlers(@NotNull ResourceHandlerRegistry registry) {

        if(!this.externalResourceLocation.endsWith("/")){
            this.externalResourceLocation += "/";
        }

        registry.addResourceHandler("/pub/**").addResourceLocations("file:///" + this.externalResourceLocation);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("POST", "GET", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(4800);
    }
}
