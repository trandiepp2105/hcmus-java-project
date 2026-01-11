package com.hotello.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI hotelloOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl("http://localhost:8080");
        devServer.setDescription("Development server");
        
        Server prodServer = new Server();
        prodServer.setUrl("https://api.hotello.com");
        prodServer.setDescription("Production server");
        
        Contact contact = new Contact();
        contact.setEmail("support@hotello.com");
        contact.setName("Hotello Support");
        contact.setUrl("https://www.hotello.com");
        
        License license = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");
        
        Info info = new Info()
                .title("Hotello API")
                .version("1.0.0")
                .contact(contact)
                .description("API documentation for Hotello backend services")
                .termsOfService("https://www.hotello.com/terms")
                .license(license);
        
        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer));
    }
}
