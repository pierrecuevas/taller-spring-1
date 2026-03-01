package com.example.service;

import com.example.model.Artist;
import com.example.model.Track;
import com.example.repository.ArtistRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Service
public class ArtistService {

    private final ArtistRepository artistRepo;

    @Autowired
    public ArtistService(ArtistRepository artistRepo) {
        this.artistRepo = artistRepo;
    }

    
    public List<Artist> getAllArtists() {
        return artistRepo.findAll();
    }

 
    public Artist createArtist(String name, String nationality) {
        Artist a = new Artist(null, name, nationality);
        return artistRepo.save(a);
    }

   
    public Artist getArtistWithTracksByName(String name) {
        return artistRepo.findByName(name);
    }

   
    public boolean deleteArtistById(int id) {
        Artist a = artistRepo.findById(id);
        if (a == null) return false;

        for (Track t : a.getTracks()) {
            t.getArtists().remove(a);
        }
        a.getTracks().clear();

        return artistRepo.deleteById(id);
    }

    
    public Artist findById(int id) {
        return artistRepo.findById(id);
    }
}