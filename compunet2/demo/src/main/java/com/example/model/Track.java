package com.example.model;

import java.util.HashSet;
import java.util.Set;

public class Track {
    private Integer id;
    private String title;
    private String genre;
    private Integer duration;
    private String albumTitle;

    // many-to-many
    private Set<Artist> artists = new HashSet<>();

    public Track() {}

    public Track(Integer id, String title, String genre, Integer duration, String albumTitle) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.albumTitle = albumTitle;
    }

    public Integer getId() { 
        return id; 
    }
    public void setId(Integer id) { 
        this.id = id; 
    }

    public String getTitle() { 
        return title; 
    }
    public void setTitle(String title) { 
        this.title = title; 
    }

    public String getGenre() { 
        return genre; 
    }
    public void setGenre(String genre) { 
        this.genre = genre; 
    }

    public Integer getDuration() { 
        return duration; 
    }
    public void setDuration(Integer duration) { 
        this.duration = duration; 
    }

    public String getAlbumTitle() { 
        return albumTitle; 
    }
    public void setAlbumTitle(String albumTitle) { 
        this.albumTitle = albumTitle; 
    }

    public Set<Artist> getArtists() { 
        return artists; 
    }
    public void setArtists(Set<Artist> artists) { 
        this.artists = artists; 
    }
}
