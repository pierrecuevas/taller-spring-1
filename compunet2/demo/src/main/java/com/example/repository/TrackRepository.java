package com.example.repository;

import com.example.model.Track;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class TrackRepository {

    private final Map<Integer, Track> data = new LinkedHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(1);

    public List<Track> findAll() {
        return new ArrayList<>(data.values());
    }

    public Track findById(int id) {
        return data.get(id);
    }

    public Track save(Track track) {
        if (track.getId() == null) {
            track.setId(seq.getAndIncrement());
        }
        data.put(track.getId(), track);
        return track;
    }

    public boolean deleteById(int id) {
        return data.remove(id) != null;
    }

    public int count() {
        return data.size();
    }

    public void destroy() {
        System.out.println("TrackRepository destroyed");
    }
}