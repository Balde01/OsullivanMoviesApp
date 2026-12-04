package com.example.osullivanmoviesapp.Model;

import com.google.gson.annotations.SerializedName;

public record Film(int id,
                   @SerializedName("title") String titre,
                   @SerializedName("overview") String synopsis,
                   @SerializedName("poster_path") String affiche,
                   @SerializedName("vote_average")float note) {
}
