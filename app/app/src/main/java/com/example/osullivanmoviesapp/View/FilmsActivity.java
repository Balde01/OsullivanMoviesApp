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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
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
import com.google.android.material.button.MaterialButtonToggleGroup;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FilmsActivity extends AppCompatActivity {

    private static final int MAX_FILMS = 20;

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

    private MaterialButtonToggleGroup displayModeGroup;

    private boolean carouselMode = true;

    private final PagerSnapHelper snapHelper = new PagerSnapHelper();

    private final List<Genre> genres = new ArrayList<>();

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

        displayModeGroup = findViewById(R.id.displayModeGroup);
    }

    private void initialiserRecyclerView() {

        filmAdapter = new FilmAdapter(this::ouvrirFilm);

        recyclerView.setAdapter(filmAdapter);

        actualiserModeAffichage();
    }

    private void initialiserSpinner() {

        genres.add(new Genre(0, "Toutes les catégories"));

        genreAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, genres);

        genreAdapter.setDropDownViewResource(R.layout.item_spinner);

        categoriesSpinner.setAdapter(genreAdapter);
    }

    private void initialiserEvenements() {

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnNextPage.setOnClickListener(v -> naviguerFilm(1));

        btnPreviousPage.setOnClickListener(v -> naviguerFilm(-1));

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

                        getFilms();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });

        tvEmptyState.setOnClickListener(v -> getFilms());

        displayModeGroup.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) {
                        return;
                    }

                    boolean nouveauMode = checkedId == R.id.btnModeCarousel;

                    if (carouselMode != nouveauMode) {

                        carouselMode = nouveauMode;

                        actualiserModeAffichage();
                    }
                });

        recyclerView.addOnScrollListener(
                new RecyclerView.OnScrollListener() {

                    @Override
                    public void onScrollStateChanged(RecyclerView recyclerView, int newState) {

                        if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                            actualiserPagination();
                        }
                    }

                    @Override
                    public void onScrolled(RecyclerView recyclerView, int dx, int dy) {

                        actualiserPagination();
                    }
                });
    }

    private void getGenres() {

        genresCall = filmApi.getGenres();

        genresCall.enqueue(
                new Callback<GenreResponse>() {

                    @Override
                    public void onResponse(
                            Call<GenreResponse> call, Response<GenreResponse> response) {

                        if (call.isCanceled() || isFinishing() || isDestroyed()) {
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

        recyclerView.stopScroll();

        filmAdapter.setFilms(Collections.emptyList());

        afficherChargement(true);

        if (selectedGenreId == 0) {

            currentCall = filmApi.getFilms(1);

        } else {

            currentCall = filmApi.getFilmsByGenre(selectedGenreId, 1);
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

                            List<Film> films = response.body().results();

                            if (films == null) {
                                films = Collections.emptyList();
                            }

                            List<Film> filmsLimites =
                                    new ArrayList<>(
                                            films.subList(0, Math.min(MAX_FILMS, films.size())));

                            filmAdapter.setFilms(filmsLimites);

                            recyclerView.scrollToPosition(0);

                            tvEmptyState.setText(R.string.films_empty);

                            tvEmptyState.setVisibility(
                                    filmsLimites.isEmpty() ? View.VISIBLE : View.GONE);

                        } else {

                            afficherErreur("Erreur HTTP : " + response.code());
                        }

                        afficherChargement(false);

                        recyclerView.post(FilmsActivity.this::actualiserPagination);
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

    private int getPositionActuelle() {

        RecyclerView.LayoutManager manager = recyclerView.getLayoutManager();

        if (manager instanceof LinearLayoutManager) {

            LinearLayoutManager layoutManager = (LinearLayoutManager) manager;

            if (layoutManager.getOrientation() == LinearLayoutManager.HORIZONTAL) {

                View filmVisible = snapHelper.findSnapView(manager);

                if (filmVisible != null) {

                    return Math.max(0, manager.getPosition(filmVisible));
                }
            }

            return Math.max(0, layoutManager.findFirstVisibleItemPosition());
        }

        return 0;
    }

    private void naviguerFilm(int direction) {

        if (loading || !carouselMode) {
            return;
        }

        int position = getPositionActuelle();

        int nouvellePosition = position + direction;

        if (nouvellePosition >= 0 && nouvellePosition < filmAdapter.getItemCount()) {

            recyclerView.smoothScrollToPosition(nouvellePosition);
        }
    }

    private void actualiserPagination() {

        int nombreFilms = filmAdapter.getItemCount();

        int position = nombreFilms == 0 ? 0 : Math.min(getPositionActuelle(), nombreFilms - 1);

        int visibilite = carouselMode ? View.VISIBLE : View.GONE;

        btnPreviousPage.setVisibility(visibilite);

        btnNextPage.setVisibility(visibilite);

        tvPageIndicator.setVisibility(visibilite);

        tvPageIndicator.setText(nombreFilms == 0 ? "0 / 0" : (position + 1) + " / " + nombreFilms);

        btnPreviousPage.setEnabled(!loading && carouselMode && position > 0);

        btnNextPage.setEnabled(!loading && carouselMode && position < nombreFilms - 1);

        btnPreviousPage.setAlpha(btnPreviousPage.isEnabled() ? 1f : 0.4f);

        btnNextPage.setAlpha(btnNextPage.isEnabled() ? 1f : 0.4f);
    }

    private void actualiserModeAffichage() {

        int position = getPositionActuelle();

        recyclerView.stopScroll();

        snapHelper.attachToRecyclerView(null);

        if (carouselMode) {

            recyclerView.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

            filmAdapter.setCarouselMode(true);

            snapHelper.attachToRecyclerView(recyclerView);

            recyclerView.setVerticalScrollBarEnabled(false);

        } else {

            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

            filmAdapter.setCarouselMode(false);

            recyclerView.setVerticalScrollBarEnabled(true);
        }

        displayModeGroup.check(carouselMode ? R.id.btnModeCarousel : R.id.btnModeGrid);

        if (filmAdapter.getItemCount() > 0) {

            recyclerView.scrollToPosition(Math.min(position, filmAdapter.getItemCount() - 1));
        }

        actualiserPagination();

        recyclerView.post(this::actualiserPagination);
    }

    private void afficherErreur(String message) {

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

        recyclerView.stopScroll();

        snapHelper.attachToRecyclerView(null);

        super.onDestroy();
    }
}
