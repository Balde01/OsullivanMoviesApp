package com.example.osullivanmoviesapp.Model;

public record Genre(int id, String name) {

    @Override
    public String toString() {
        return name;
    }
}
