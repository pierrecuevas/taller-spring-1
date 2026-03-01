package com.example.model;

import java.util.HashSet;
import java.util.Set;

public class Artist {
    private Integer id;
    private String name;
    private String nationality;

    // many-to-many
    private Set<Track> tracks = new HashSet<>();

    public Artist() {}

    public Artist(Integer id, String name, String nationality) {
        this.id = id;
        this.name = name;
        this.nationality = nationality;
    }

    public void addTrack(Track track) {
        if (track == null) return;
        tracks.add(track);
        track.getArtists().add(this);
    }

    public void removeTrack(Track track) {
        if (track == null) return;
        tracks.remove(track);
        track.getArtists().remove(this);
    }


    public Integer getId() {
         return id; 
    }


    public void setId(Integer id) { 
        this.id = id; 
    }

    public String getName() { 
        return name; 
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getNationality() { 
        return nationality; 
    }
    public void setNationality(String nationality) { 
        this.nationality = nationality; 
    }

    public Set<Track> getTracks() { 
        return tracks; 

    }
    public void setTracks(Set<Track> tracks) { 
        this.tracks = tracks; 
    }
}
