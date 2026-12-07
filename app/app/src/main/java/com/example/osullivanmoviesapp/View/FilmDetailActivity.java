package com.example.osullivanmoviesapp.View;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.osullivanmoviesapp.Api.FilmApi;
import com.example.osullivanmoviesapp.Api.RetrofitClient;
import com.example.osullivanmoviesapp.Model.FilmDetail;
import com.example.osullivanmoviesapp.Model.Genre;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Util.ProfileHeader;
import java.util.Locale;
import java.util.stream.Collectors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FilmDetailActivity extends AppCompatActivity {

    private FilmApi filmApi;

    private ImageView imgFilmDetail;

    private TextView tvDetailTitle;

    private TextView tvDetailRating;

    private TextView tvDetailGenres;

    private TextView tvDetailInfo;

    private TextView tvDetailSynopsis;

    private Call<FilmDetail> detailCall;

    private RatingBar ratingFilmDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_film_detail);
        ProfileHeader.bind(this);

        initialiserComposants();

        filmApi = RetrofitClient.getFilmApi();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        int filmId = getIntent().getIntExtra("filmId", -1);

        if (filmId <= 0) {

            finish();

            return;
        }

        tvDetailTitle.setText("Chargement...");

        getFilmDetails(filmId);
    }

    private void initialiserComposants() {

        imgFilmDetail = findViewById(R.id.imgFilmDetail);

        tvDetailTitle = findViewById(R.id.tvDetailTitle);

        tvDetailRating = findViewById(R.id.tvDetailRating);

        tvDetailGenres = findViewById(R.id.tvDetailGenres);

        tvDetailInfo = findViewById(R.id.tvDetailInfo);

        tvDetailSynopsis = findViewById(R.id.tvDetailSynopsis);

        ratingFilmDetail = findViewById(R.id.ratingFilmDetail);
    }

    private void getFilmDetails(int filmId) {

        detailCall = filmApi.getFilmDetails(filmId);

        detailCall.enqueue(
                new Callback<FilmDetail>() {

                    @Override
                    public void onResponse(Call<FilmDetail> call, Response<FilmDetail> response) {

                        if (call.isCanceled() || isFinishing() || isDestroyed()) {

                            return;
                        }

                        if (response.isSuccessful() && response.body() != null) {

                            afficherFilm(response.body());

                        } else {

                            afficherErreur("Erreur : " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<FilmDetail> call, Throwable t) {

                        if (call.isCanceled() || isFinishing() || isDestroyed()) {

                            return;
                        }

                        afficherErreur("Erreur réseau");
                    }
                });
    }

    private void afficherFilm(FilmDetail film) {

        tvDetailTitle.setText(film.titre());

        ratingFilmDetail.setRating(film.note());

        tvDetailRating.setText(String.format(Locale.getDefault(), "%.1f / 10", film.note()));

        String synopsis = film.synopsis();

        tvDetailSynopsis.setText(
                synopsis == null || synopsis.isBlank() ? "Aucun synopsis disponible." : synopsis);

        if (film.genres() != null) {

            String genres =
                    film.genres().stream().map(Genre::name).collect(Collectors.joining(" • "));

            tvDetailGenres.setText(genres);
        }

        String annee = "Date inconnue";

        if (film.dateSortie() != null && film.dateSortie().length() >= 4) {

            annee = film.dateSortie().substring(0, 4);
        }

        int heures = film.duree() / 60;

        int minutes = film.duree() % 60;

        String duree = film.duree() > 0 ? heures + " h " + minutes + " min" : "Durée inconnue";

        tvDetailInfo.setText(annee + " • " + duree);

        String imageUrl =
                film.affiche() == null ? null : "https://image.tmdb.org/t/p/w500" + film.affiche();

        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(imgFilmDetail);
    }

    private void afficherErreur(String message) {

        tvDetailTitle.setText("Film indisponible");

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {

        if (detailCall != null) {

            detailCall.cancel();
        }

        super.onDestroy();
    }
}
