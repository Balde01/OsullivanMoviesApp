package com.example.osullivanmoviesapp.Api;

import com.example.osullivanmoviesapp.BuildConfig;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    private static final String BASE_URL = "https://api.themoviedb.org/3/";

    private static final String API_KEY = BuildConfig.TMDB_TOKEN;

    private static final OkHttpClient client =
            new OkHttpClient.Builder()
                    .addInterceptor(
                            chain -> {
                                Request original = chain.request();

                                HttpUrl url =
                                        original.url()
                                                .newBuilder()
                                                .addQueryParameter("api_key", API_KEY)
                                                .build();

                                Request request = original.newBuilder().url(url).build();

                                return chain.proceed(request);
                            })
                    .build();

    private static final Retrofit retrofit =
            new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

    private static final FilmApi filmApi = retrofit.create(FilmApi.class);

    private RetrofitClient() {}

    public static FilmApi getFilmApi() {

        return filmApi;
    }
}
