package com.example.osullivanmoviesapp.View;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.osullivanmoviesapp.Adapter.FilmAdapter;
import com.example.osullivanmoviesapp.Api.FilmApi;
import com.example.osullivanmoviesapp.Api.RetrofitClient;
import com.example.osullivanmoviesapp.Model.Film;
import com.example.osullivanmoviesapp.Model.FilmPage;
import com.example.osullivanmoviesapp.Model.Genre;
import com.example.osullivanmoviesapp.Model.GenreResponse;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Util.ProfileHeader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FilmsActivity extends AppCompatActivity {

    private FilmApi filmApi;

    private RecyclerView recyclerView;

    private FilmAdapter filmAdapter;

    private Spinner categoriesSpinner;

    private ArrayAdapter<Genre> genreAdapter;

    private ProgressBar progressFilms;

    private TextView tvEmptyState;

    private TextView tvPageIndicator;

    private ImageButton btnPreviousPage;

    private ImageButton btnNextPage;

    private final List<Genre> genres = new ArrayList<>();

    private int pages = 1;

    private int totalPages = 1;

    private int selectedGenreId = 0;

    private Call<FilmPage> currentCall;

    private Call<GenreResponse> genresCall;

    private boolean loading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_films);
        ProfileHeader.bind(this);
        filmApi = RetrofitClient.getFilmApi();
        initialiserComposants();
        initialiserRecyclerView();
        initialiserSpinner();
        initialiserEvenements();
        getGenres();
        getFilms();
    }

    private void initialiserComposants() {
        recyclerView = findViewById(R.id.recyclerFilms);
        categoriesSpinner = findViewById(R.id.categoriesSpinner);
        progressFilms = findViewById(R.id.progressFilms);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        tvPageIndicator = findViewById(R.id.tvPageIndicator);
        btnPreviousPage = findViewById(R.id.btnPreviousPage);
        btnNextPage = findViewById(R.id.btnNextPage);
    }

    private void initialiserRecyclerView() {
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        filmAdapter = new FilmAdapter(this::ouvrirFilm);
        recyclerView.setAdapter(filmAdapter);
    }

    private void initialiserSpinner() {
        genres.add(new Genre(0, "Toutes les catégories"));
        genreAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, genres);

        genreAdapter.setDropDownViewResource(R.layout.item_spinner);
        categoriesSpinner.setAdapter(genreAdapter);
    }

    private void initialiserEvenements() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnNextPage.setOnClickListener(
                v -> {
                    if (!loading && pages < totalPages) {
                        pages++;
                        getFilms();
                    }
                });
        btnPreviousPage.setOnClickListener(
                v -> {
                    if (!loading && pages > 1) {
                        pages--;
                        getFilms();
                    }
                });

        categoriesSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent, View view, int position, long id) {
                        Genre genre = (Genre) parent.getItemAtPosition(position);
                        if (genre.id() == selectedGenreId) {
                            return;
                        }
                        selectedGenreId = genre.id();
                        pages = 1;
                        totalPages = 1;
                        getFilms();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });
        tvEmptyState.setOnClickListener(v -> getFilms());
    }

    private void getGenres() {
        genresCall = filmApi.getGenres();
        genresCall.enqueue(
                new Callback<GenreResponse>() {
                    @Override
                    public void onResponse(
                            Call<GenreResponse> call, Response<GenreResponse> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().genres() != null) {
                            genres.clear();
                            genres.add(new Genre(0, "Toutes les catégories"));
                            genres.addAll(response.body().genres());
                            genreAdapter.notifyDataSetChanged();
                        } else {
                            Log.e("FilmsActivity", "Erreur genres : " + response.code());
                            Toast.makeText(
                                            FilmsActivity.this,
                                            "Impossible de charger les catégories",
                                            Toast.LENGTH_SHORT)
                                    .show();
                        }
                    }

                    @Override
                    public void onFailure(Call<GenreResponse> call, Throwable t) {
                        if (call.isCanceled() || isFinishing() || isDestroyed()) {
                            return;
                        }
                        Log.e("FilmsActivity", "Erreur genres", t);
                        Toast.makeText(
                                        FilmsActivity.this,
                                        "Impossible de charger les catégories",
                                        Toast.LENGTH_SHORT)
                                .show();
                    }
                });
    }

    private void getFilms() {
        if (currentCall != null) {
            currentCall.cancel();
        }
        afficherChargement(true);
        filmAdapter.setFilms(Collections.emptyList());
        if (selectedGenreId == 0) {
            currentCall = filmApi.getFilms(pages);
        } else {
            currentCall = filmApi.getFilmsByGenre(selectedGenreId, pages);
        }
        currentCall.enqueue(
                new Callback<FilmPage>() {
                    @Override
                    public void onResponse(Call<FilmPage> call, Response<FilmPage> response) {
                        if (call != currentCall
                                || call.isCanceled()
                                || isFinishing()
                                || isDestroyed()) {
                            return;
                        }
                        if (response.isSuccessful() && response.body() != null) {
                            FilmPage filmPage = response.body();
                            totalPages = Math.min(500, filmPage.total_pages());
                            List<Film> films = filmPage.results();
                            if (films == null) {
                                films = Collections.emptyList();
                            }
                            filmAdapter.setFilms(films);
                            recyclerView.scrollToPosition(0);
                            tvEmptyState.setText(R.string.films_empty);
                            tvEmptyState.setVisibility(films.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            afficherErreur("Erreur HTTP : " + response.code());
                        }
                        afficherChargement(false);
                    }

                    @Override
                    public void onFailure(Call<FilmPage> call, Throwable t) {
                        if (call != currentCall
                                || call.isCanceled()
                                || isFinishing()
                                || isDestroyed()) {
                            return;
                        }
                        Log.e("FilmsActivity", "Erreur réseau", t);
                        afficherErreur("Impossible de charger les films");
                        afficherChargement(false);
                    }
                });
    }

    private void afficherChargement(boolean loading) {
        this.loading = loading;
        progressFilms.setVisibility(loading ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(loading ? View.INVISIBLE : View.VISIBLE);
        if (loading) {
            tvEmptyState.setVisibility(View.GONE);
        }
        actualiserPagination();
    }

    private void actualiserPagination() {
        tvPageIndicator.setText("Page " + pages);
        btnPreviousPage.setEnabled(!loading && pages > 1);
        btnNextPage.setEnabled(!loading && pages < totalPages);
        btnPreviousPage.setAlpha(btnPreviousPage.isEnabled() ? 1f : 0.4f);
        btnNextPage.setAlpha(btnNextPage.isEnabled() ? 1f : 0.4f);
    }

    private void afficherErreur(String message) {
        totalPages = pages;
        tvEmptyState.setText(message + "\nTouchez pour réessayer.");

        tvEmptyState.setVisibility(View.VISIBLE);
    }

    private void ouvrirFilm(Film film) {

        Intent intent = new Intent(FilmsActivity.this, FilmDetailActivity.class);
        intent.putExtra("filmId", film.id());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        if (currentCall != null) {
            currentCall.cancel();
        }

        if (genresCall != null) {
            genresCall.cancel();
        }
        super.onDestroy();
    }
}
