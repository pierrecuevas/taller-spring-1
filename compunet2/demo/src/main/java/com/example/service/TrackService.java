package com.example.service;

import com.example.model.Artist;
import com.example.model.Track;
import com.example.repository.TrackRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Service
public class TrackService {

    private final TrackRepository trackRepo;

    @Autowired
    public TrackService(TrackRepository trackRepo) {
        this.trackRepo = trackRepo;
    }

    public List<Track> getAllTracks() {
        return trackRepo.findAll();
    }

    public Track createTrack(String title, String genre, int duration, String albumTitle, List<Artist> artists) {
        Track t = new Track(null, title, genre, duration, albumTitle);
        trackRepo.save(t);

        if (artists != null) {
            for (Artist a : artists) {
                if (a != null) a.addTrack(t);
            }
        }

        return t;
    }

    public boolean deleteTrackById(int id) {
        Track t = trackRepo.findById(id);
        if (t == null) return false;

        for (Artist a : t.getArtists()) {
            a.getTracks().remove(t);
        }
        t.getArtists().clear();

        return trackRepo.deleteById(id);
    }

    public Track findById(int id) {
        return trackRepo.findById(id);
    }
}