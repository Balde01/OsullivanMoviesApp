package com.example.osullivanmoviesapp.Util;

import android.app.Activity;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;
import com.example.osullivanmoviesapp.R;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class InterstitialAdManager {

    private static final String TAG = "InterstitialAdManager";

    private final Activity activity;

    private InterstitialAd interstitialAd;

    private boolean loading = false;
    private boolean showing = false;

    public InterstitialAdManager(Activity activity) {
        this.activity = activity;
    }

    public void initialiser() {

        MobileAds.initialize(
                activity.getApplicationContext(),
                status -> activity.runOnUiThread(this::chargerPublicite));
    }

    public void chargerPublicite() {

        if (loading || interstitialAd != null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        loading = true;

        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(
                activity,
                activity.getString(R.string.admob_interstitial_id),
                adRequest,
                new InterstitialAdLoadCallback() {

                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {

                        loading = false;

                        if (activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }

                        interstitialAd = ad;

                        Log.d(TAG, "Publicité chargée");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {

                        interstitialAd = null;
                        loading = false;

                        Log.e(TAG, error.getMessage());
                    }
                });
    }

    public void afficherPublicite(Runnable onComplete) {

        if (showing || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        boolean resumed =
                activity instanceof LifecycleOwner
                        && ((LifecycleOwner) activity)
                                .getLifecycle()
                                .getCurrentState()
                                .isAtLeast(Lifecycle.State.RESUMED);

        if (interstitialAd == null || !resumed) {

            onComplete.run();

            return;
        }

        InterstitialAd ad = interstitialAd;
        interstitialAd = null;
        showing = true;

        ad.setFullScreenContentCallback(
                new FullScreenContentCallback() {

                    @Override
                    public void onAdDismissedFullScreenContent() {

                        showing = false;

                        onComplete.run();
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(@NonNull AdError error) {

                        showing = false;

                        Log.e(TAG, error.getMessage());

                        onComplete.run();
                    }

                    @Override
                    public void onAdShowedFullScreenContent() {

                        Log.d(TAG, "Publicité affichée");
                    }
                });

        ad.show(activity);
    }
}
