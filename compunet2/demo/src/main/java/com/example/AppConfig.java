package com.example;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.init.DataInitializer;
import com.example.repository.ArtistRepository;
import com.example.repository.TrackRepository;
import com.example.service.ArtistService;
import com.example.service.TrackService;

@Configuration
public class AppConfig {

    // Repos
    @Bean
    public ArtistRepository artistRepository() {
        return new ArtistRepository();
    }

    @Bean
    public TrackRepository trackRepository() {
        return new TrackRepository();
    }

    // Services
    @Bean
    public ArtistService artistService() {
        return new ArtistService(artistRepository());
    }

    @Bean
    public TrackService trackService() {
        return new TrackService(trackRepository());
    }

    @Bean(initMethod = "seedOnce")
    public DataInitializer dataInitializer() {
        return new DataInitializer(artistRepository(), trackRepository());
    }
}