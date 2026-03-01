package com.example.repository;

import com.example.model.Artist;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class ArtistRepository {

    private final Map<Integer, Artist> data = new LinkedHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(1);

    public List<Artist> findAll() {
        return new ArrayList<>(data.values());
    }

    public Artist findById(int id) {
        return data.get(id);
    }

    public Artist findByName(String name) {
        if (name == null) return null;
        String target = name.trim().toLowerCase();
        for (Artist a : data.values()) {
            if (a.getName() != null && a.getName().trim().toLowerCase().equals(target)) {
                return a;
            }
        }
        return null;
    }

    public Artist save(Artist artist) {
        if (artist.getId() == null) {
            artist.setId(seq.getAndIncrement());
        }
        data.put(artist.getId(), artist);
        return artist;
    }

    public boolean deleteById(int id) {
        return data.remove(id) != null;
    }

    public int count() {
        return data.size();
    }

    // (Opcional) si quieres mantener destroy-method como en tu CRUD viejo
    public void destroy() {
        System.out.println("ArtistRepository destroyed");
    }
}