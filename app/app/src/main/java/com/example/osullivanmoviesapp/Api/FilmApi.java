package com.example.osullivanmoviesapp.Api;

import com.example.osullivanmoviesapp.Model.FilmDetail;
import com.example.osullivanmoviesapp.Model.FilmPage;
import com.example.osullivanmoviesapp.Model.GenreResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FilmApi {
    @GET("movie/popular?language=fr-FR")
    Call<FilmPage> getFilms(@Query("page") int page);

    @GET("movie/{id}?language=fr-FR")
    Call<FilmDetail> getFilmDetails(@Path("id") int id);

    @GET("genre/movie/list?language=fr-FR")
    Call<GenreResponse> getGenres();

    @GET("discover/movie?language=fr-FR&sort_by=popularity.desc")
    Call<FilmPage> getFilmsByGenre(@Query("with_genres") int genreId, @Query("page") int page);
}
