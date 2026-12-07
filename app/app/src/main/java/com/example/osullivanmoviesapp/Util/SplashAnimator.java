package com.example.osullivanmoviesapp.Util;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import com.example.osullivanmoviesapp.R;

public final class SplashAnimator {

    private SplashAnimator() {}

    public static void jouer(Activity activity) {

        if (!ValueAnimator.areAnimatorsEnabled()) {
            return;
        }

        ViewGroup container = activity.findViewById(android.R.id.content);

        View intro =
                LayoutInflater.from(activity)
                        .inflate(R.layout.layout_splash_intro, container, false);

        container.addView(intro);

        intro.requestFocus();

        View logo = intro.findViewById(R.id.splashLogo);
        View halo = intro.findViewById(R.id.splashHalo);
        View ring = intro.findViewById(R.id.splashRing);
        View title = intro.findViewById(R.id.splashTitle);
        View subtitle = intro.findViewById(R.id.splashSubtitle);

        intro.post(
                () -> {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }

                    AnimatorSet animation = new AnimatorSet();

                    animation.playTogether(
                            entreeLogo(logo, intro.getHeight()),
                            apparitionLogo(logo),
                            animerHalo(halo),
                            animerOnde(ring),
                            apparitionTexte(title, 950),
                            apparitionTexte(subtitle, 1150),
                            disparitionIntro(intro));

                    animation.addListener(
                            new AnimatorListenerAdapter() {

                                @Override
                                public void onAnimationEnd(Animator animator) {
                                    container.removeView(intro);
                                }
                            });

                    animation.start();
                });
    }

    private static ObjectAnimator entreeLogo(View logo, float hauteur) {

        ObjectAnimator animator =
                ObjectAnimator.ofPropertyValuesHolder(
                        logo,
                        PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, hauteur * 0.65f, 0f),
                        PropertyValuesHolder.ofFloat(View.SCALE_X, 0.2f, 1f),
                        PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.2f, 1f),
                        PropertyValuesHolder.ofFloat(View.ROTATION, -30f, 0f));

        animator.setDuration(900);

        animator.setInterpolator(new OvershootInterpolator(1.2f));

        return animator;
    }

    private static ObjectAnimator apparitionLogo(View logo) {

        ObjectAnimator animator = ObjectAnimator.ofFloat(logo, View.ALPHA, 0f, 1f);

        animator.setDuration(400);

        return animator;
    }

    private static AnimatorSet animerHalo(View halo) {

        ObjectAnimator scale =
                ObjectAnimator.ofPropertyValuesHolder(
                        halo,
                        PropertyValuesHolder.ofFloat(View.SCALE_X, 0.4f, 1.8f),
                        PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.4f, 1.8f));

        ObjectAnimator alpha = ObjectAnimator.ofFloat(halo, View.ALPHA, 0f, 1f, 0f);

        AnimatorSet animator = new AnimatorSet();

        animator.playTogether(scale, alpha);

        animator.setStartDelay(650);
        animator.setDuration(1250);

        return animator;
    }

    private static ObjectAnimator animerOnde(View ring) {

        ObjectAnimator animator =
                ObjectAnimator.ofPropertyValuesHolder(
                        ring,
                        PropertyValuesHolder.ofFloat(View.SCALE_X, 0.6f, 3f),
                        PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.6f, 3f),
                        PropertyValuesHolder.ofFloat(View.ALPHA, 0.9f, 0f));

        animator.setStartDelay(800);
        animator.setDuration(1000);

        animator.setInterpolator(new DecelerateInterpolator());

        return animator;
    }

    private static ObjectAnimator apparitionTexte(View view, long delay) {

        ObjectAnimator animator =
                ObjectAnimator.ofPropertyValuesHolder(
                        view,
                        PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 40f, 0f),
                        PropertyValuesHolder.ofFloat(View.ALPHA, 0f, 1f));

        animator.setStartDelay(delay);
        animator.setDuration(600);

        animator.setInterpolator(new DecelerateInterpolator());

        return animator;
    }

    private static ObjectAnimator disparitionIntro(View intro) {

        ObjectAnimator animator = ObjectAnimator.ofFloat(intro, View.ALPHA, 1f, 0f);

        animator.setStartDelay(2450);
        animator.setDuration(550);

        return animator;
    }
}
