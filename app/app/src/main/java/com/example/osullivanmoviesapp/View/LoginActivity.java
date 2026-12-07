package com.example.osullivanmoviesapp.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import com.example.osullivanmoviesapp.Database.UtilisateurRepository;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Service.AuthService;
import com.example.osullivanmoviesapp.Util.AuthenticationException;
import com.example.osullivanmoviesapp.Util.InterstitialAdManager;
import com.example.osullivanmoviesapp.Util.SessionManager;
import com.example.osullivanmoviesapp.Util.SplashAnimator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {
    private AuthService authService;
    private UtilisateurRepository utilisateurRepository;

    private Button btnLogin;
    private Button btnRegister;
    private EditText usernameEditText;
    private EditText passwordEditText;
    private TextView loginErrorTextView;
    private LinearLayout loginErrorContainer;

    private SessionManager sessionManager;
    private InterstitialAdManager adManager;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);

        utilisateurRepository = new UtilisateurRepository(this);
        authService = new AuthService(utilisateurRepository);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        usernameEditText = findViewById(R.id.editUsername);
        passwordEditText = findViewById(R.id.editPassword);
        loginErrorContainer = findViewById(R.id.loginErrorContainer);
        loginErrorTextView = findViewById(R.id.loginErrorTextView);
        adManager = new InterstitialAdManager(this);

        adManager.initialiser();

        if (savedInstanceState == null && isTaskRoot()) {
            SplashAnimator.jouer(this);
        }

        String lastUsername = sessionManager.getLastUsername();

        usernameEditText.setText(lastUsername);

        if (!lastUsername.isEmpty()) {
            passwordEditText.requestFocus();
        }
        btnRegister.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                        startActivity(intent);
                    }
                });
        btnLogin.setOnClickListener(
                view -> {
                    hideError();
                    String password = passwordEditText.getText().toString();
                    String username = usernameEditText.getText().toString();
                    boolean isValid = true;
                    if (password.trim().isEmpty()) {
                        passwordEditText.setError("Mot de passe vide");
                        isValid = false;
                    }
                    if (username.trim().isEmpty()) {
                        usernameEditText.setError("Nom d'utilisateur vide");
                        isValid = false;
                    }
                    if (!isValid) return;
                    btnLogin.setEnabled(false);
                    btnRegister.setEnabled(false);
                    executorService.execute(
                            () -> {
                                try {
                                    String result = authService.connecter(username, password);
                                    runOnUiThread(
                                            () -> {
                                                if (isFinishing() || isDestroyed()) return;
                                                sessionManager.saveUsername(result);
                                                sessionManager.saveLastUsername(username);

                                                adManager.afficherPublicite(this::ouvrirMenu);
                                            });
                                } catch (AuthenticationException e) {

                                    runOnUiThread(
                                            () -> {
                                                if (isFinishing() || isDestroyed()) return;

                                                showError(e.getMessage());

                                                btnLogin.setEnabled(true);
                                                btnRegister.setEnabled(true);
                                            });

                                } catch (Exception e) {
                                    runOnUiThread(
                                            () -> {
                                                if (isFinishing() || isDestroyed()) return;
                                                showError("Une erreur est survenue.");
                                                btnLogin.setEnabled(true);
                                                btnRegister.setEnabled(true);
                                            });
                                }
                            });
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        SessionManager session = new SessionManager(this);

        String lastUsername = session.getLastUsername();

        if (!lastUsername.isEmpty()) {
            usernameEditText.setText(lastUsername);
            passwordEditText.requestFocus();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }

    private void ouvrirMenu() {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);

        startActivity(intent);

        finish();
    }

    private void showError(String message) {
        loginErrorTextView.setText(message);
        loginErrorContainer.animate().cancel();
        loginErrorContainer.setAlpha(0f);
        loginErrorContainer.setVisibility(View.VISIBLE);
        loginErrorContainer.animate().alpha(1f).setDuration(250).start();
    }

    private void hideError() {
        loginErrorContainer.animate().cancel();
        loginErrorContainer.setVisibility(View.GONE);
    }
}
