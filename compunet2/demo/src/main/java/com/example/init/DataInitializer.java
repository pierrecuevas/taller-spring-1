package com.example.init;

import com.example.model.Artist;
import com.example.model.Track;
import com.example.repository.ArtistRepository;
import com.example.repository.TrackRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import jakarta.annotation.PostConstruct;

@Component
public class DataInitializer {

    private final ArtistRepository artistRepository;
    private final TrackRepository trackRepository;

    @Autowired
    public DataInitializer(ArtistRepository artistRepository,
                           TrackRepository trackRepository) {
        this.artistRepository = artistRepository;
        this.trackRepository = trackRepository;
    }

    @PostConstruct
    public void seedOnce() {

        if (trackRepository.count() > 0 || artistRepository.count() > 0) {
            return;
        }

        

        String[][] ARTISTS = {
                {"Bad Bunny", "Puerto Rico"},
                {"Feid", "Colombia"},
                {"Karol G", "Colombia"},
                {"J Balvin", "Colombia"},
                {"Rauw Alejandro", "Puerto Rico"},
                {"Myke Towers", "Puerto Rico"},
                {"Anuel AA", "Puerto Rico"},
                {"Ozuna", "Puerto Rico"},
                {"Mora", "Puerto Rico"},
                {"Quevedo", "España"}
        };

        List<Artist> artists = new ArrayList<>();
        for (String[] a : ARTISTS) {
            Artist artist = new Artist(null, a[0], a[1]);
            artistRepository.save(artist);
            artists.add(artist);
        }

        String[] GENRES = {"Reggaeton", "Trap Latino", "Pop Urbano", "Dembow", "R&B Urbano"};
        String[] ALBUMS = {"URBAN VOL. I", "NEON NIGHTS", "BARRIO TAPE", "LATAM HEAT", "STREET WAVES"};

        List<Track> tracks = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            String genre = GENRES[(i - 1) % GENRES.length];
            String album = ALBUMS[(i - 1) % ALBUMS.length];

            Track t = new Track(
                    null,
                    "Urbano Track " + i,
                    genre,
                    160 + (i % 60),      
                    album
            );
            trackRepository.save(t);
            tracks.add(t);
        }

     
        int idx = 0;
        for (Artist a : artists) {
            for (int j = 0; j < 5; j++) {
                a.addTrack(tracks.get(idx)); 
                idx++;
            }
        }

    }
}