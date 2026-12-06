package com.example.osullivanmoviesapp.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.osullivanmoviesapp.Model.Film;
import com.example.osullivanmoviesapp.R;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FilmAdapter extends RecyclerView.Adapter<FilmAdapter.FilmViewHolder> {

    private final List<Film> films = new ArrayList<>();

    private final OnFilmClickListener listener;

    private int selectedFilmId = -1;

    public interface OnFilmClickListener {

        void onFilmClick(Film film);
    }

    public FilmAdapter(OnFilmClickListener listener) {

        this.listener = listener;
    }

    public void setFilms(List<Film> films) {

        this.films.clear();

        this.films.addAll(films);

        selectedFilmId = films.isEmpty() ? -1 : films.get(0).id();

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FilmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view =
                LayoutInflater.from(parent.getContext()).inflate(R.layout.item_film, parent, false);

        return new FilmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FilmViewHolder holder, int position) {

        Film film = films.get(position);

        holder.tvFilmTitle.setText(film.titre());

        holder.tvFilmRating.setText(String.format(Locale.getDefault(), "★ %.1f / 10", film.note()));

        String imageUrl =
                film.affiche() == null ? null : "https://image.tmdb.org/t/p/w500" + film.affiche();

        Glide.with(holder.itemView)
                .load(imageUrl)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(holder.imgFilm);

        boolean isSelected = selectedFilmId == film.id();

        holder.btnFilmDetails.setVisibility(isSelected ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(
                v -> {
                    if (selectedFilmId == film.id()) {

                        selectedFilmId = -1;

                    } else {

                        selectedFilmId = film.id();
                    }

                    notifyDataSetChanged();
                });

        holder.btnFilmDetails.setOnClickListener(
                v -> {
                    listener.onFilmClick(film);
                });
    }

    @Override
    public int getItemCount() {

        return films.size();
    }

    public static class FilmViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imgFilm;

        private final TextView tvFilmTitle;

        private final TextView tvFilmRating;

        private final Button btnFilmDetails;

        public FilmViewHolder(@NonNull View itemView) {

            super(itemView);

            imgFilm = itemView.findViewById(R.id.imgFilm);

            tvFilmTitle = itemView.findViewById(R.id.tvFilmTitle);

            tvFilmRating = itemView.findViewById(R.id.tvFilmRating);

            btnFilmDetails = itemView.findViewById(R.id.btnFilmDetails);
        }
    }
}
