package org.meobook.bookstore.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Resolve uploads relative to the app working directory and expose with a trailing slash.
        Path uploadDir = Paths.get("uploads/books").toAbsolutePath().normalize();
        String location = uploadDir.toUri().toString(); // e.g. file:///.../uploads/books/
        registry.addResourceHandler("/book-images/**").addResourceLocations(location);
    }
}
