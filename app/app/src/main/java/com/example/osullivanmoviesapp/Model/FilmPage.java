package com.example.osullivanmoviesapp.Model;

import java.util.List;

public record FilmPage(int page, List<Film> results, int total_pages, int total_results) {}
