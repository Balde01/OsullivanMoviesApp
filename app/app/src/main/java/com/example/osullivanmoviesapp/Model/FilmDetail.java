package com.example.osullivanmoviesapp.Model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public record FilmDetail(
        int id,
        @SerializedName("title") String titre,
        @SerializedName("overview") String synopsis,
        @SerializedName("poster_path") String affiche,
        @SerializedName("vote_average") float note,
        @SerializedName("release_date") String dateSortie,
        @SerializedName("runtime") int duree,
        List<Genre> genres) {}
