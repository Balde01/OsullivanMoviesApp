package com.example.osullivanmoviesapp.View;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.osullivanmoviesapp.Database.UtilisateurRepository;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Service.AuthService;
import com.example.osullivanmoviesapp.Util.AuthenticationException;
import com.example.osullivanmoviesapp.Util.DefaultCredentialPolicy;
import com.example.osullivanmoviesapp.Util.SessionManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private UtilisateurRepository utilisateurRepository;

    private AuthService authService;

    private Button btnBack;

    private Button btnRegister;

    private EditText usernameEditText;

    private EditText passwordEditText;

    private EditText confirmPasswordEditText;

    private TextView usernameValidation;

    private TextView confirmPasswordValidation;

    private TextView ruleLength;

    private TextView ruleLetter;

    private TextView ruleDigit;

    private TextView ruleSpecial;

    private View registerErrorContainer;

    private TextView registerErrorTextView;

    private boolean registrationInProgress = false;

    private final DefaultCredentialPolicy credentialPolicy = new DefaultCredentialPolicy();

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        utilisateurRepository = new UtilisateurRepository(this);

        authService = new AuthService(utilisateurRepository);

        initViews();

        initListeners();

        validateForm();
    }

    private void initViews() {

        btnBack = findViewById(R.id.btnBack);

        btnRegister = findViewById(R.id.btnRegister);

        usernameEditText = findViewById(R.id.editUsername);

        passwordEditText = findViewById(R.id.editPassword);

        confirmPasswordEditText = findViewById(R.id.editConfirmPassword);

        usernameValidation = findViewById(R.id.usernameValidation);

        confirmPasswordValidation = findViewById(R.id.confirmPasswordValidation);

        ruleLength = findViewById(R.id.ruleLength);

        ruleLetter = findViewById(R.id.ruleLetter);

        ruleDigit = findViewById(R.id.ruleDigit);

        ruleSpecial = findViewById(R.id.ruleSpecial);

        registerErrorContainer = findViewById(R.id.registerErrorContainer);

        registerErrorTextView = findViewById(R.id.registerErrorTextView);
    }

    private void initListeners() {

        TextWatcher textWatcher =
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {

                        hideError();

                        validateForm();
                    }
                };

        usernameEditText.addTextChangedListener(textWatcher);

        passwordEditText.addTextChangedListener(textWatcher);

        confirmPasswordEditText.addTextChangedListener(textWatcher);

        btnBack.setOnClickListener(view -> finish());

        btnRegister.setOnClickListener(view -> register());
    }

    private boolean validateForm() {

        String username = usernameEditText.getText().toString();

        String password = passwordEditText.getText().toString();

        String confirmPassword = confirmPasswordEditText.getText().toString();

        boolean usernameValid = credentialPolicy.isUserNameAllowed(username);

        boolean passwordValid = credentialPolicy.isPasswordStrong(password);

        boolean passwordsMatch = !password.isEmpty() && password.equals(confirmPassword);

        // Validation du nom d'utilisateur

        if (username.isEmpty()) {

            usernameValidation.setVisibility(View.GONE);

        } else {

            usernameValidation.setVisibility(View.VISIBLE);

            usernameValidation.setText(
                    usernameValid
                            ? R.string.register_username_valid
                            : R.string.register_username_invalid);

            usernameValidation.setTextColor(
                    ContextCompat.getColor(
                            this,
                            usernameValid ? R.color.validation_success : R.color.validation_error));
        }

        // Validation des règles du mot de passe

        updateRule(ruleLength, DefaultCredentialPolicy.hasMinimumLength(password));

        updateRule(ruleLetter, DefaultCredentialPolicy.hasLetter(password));

        updateRule(ruleDigit, DefaultCredentialPolicy.hasDigit(password));

        updateRule(ruleSpecial, DefaultCredentialPolicy.hasSpecialCharacter(password));

        // Confirmation du mot de passe

        if (confirmPassword.isEmpty()) {

            confirmPasswordValidation.setVisibility(View.GONE);

        } else {

            confirmPasswordValidation.setVisibility(View.VISIBLE);

            confirmPasswordValidation.setText(
                    passwordsMatch ? R.string.password_match : R.string.password_mismatch);

            confirmPasswordValidation.setTextColor(
                    ContextCompat.getColor(
                            this,
                            passwordsMatch
                                    ? R.color.validation_success
                                    : R.color.validation_error));
        }

        boolean isValid = usernameValid && passwordValid && passwordsMatch;

        btnRegister.setEnabled(isValid && !registrationInProgress);

        return isValid;
    }

    private void updateRule(TextView textView, boolean valid) {

        int color = valid ? R.color.validation_success : R.color.validation_pending;

        int icon = valid ? R.drawable.ic_validation_success : R.drawable.ic_validation_pending;

        textView.setTextColor(ContextCompat.getColor(this, color));

        textView.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0);
    }

    private void register() {

        hideError();

        if (registrationInProgress || !validateForm()) return;

        String username = usernameEditText.getText().toString();

        String password = passwordEditText.getText().toString();

        setRegistrationInProgress(true);

        executorService.execute(
                () -> {
                    try {

                        long result = authService.inscrire(username, password);
                        SessionManager session = new SessionManager(this);
                        session.logout();
                        session.saveLastUsername(username);

                        runOnUiThread(
                                () -> {
                                    if (isFinishing() || isDestroyed()) return;

                                    finish();
                                });

                    } catch (AuthenticationException e) {

                        runOnUiThread(
                                () -> {
                                    if (isFinishing() || isDestroyed()) return;

                                    showError(e.getMessage());

                                    setRegistrationInProgress(false);
                                });

                    } catch (Exception e) {

                        Log.e("RegisterActivity", "Erreur lors de l'inscription", e);

                        runOnUiThread(
                                () -> {
                                    if (isFinishing() || isDestroyed()) return;

                                    showError(getString(R.string.register_error_technical));

                                    setRegistrationInProgress(false);
                                });
                    }
                });
    }

    private void setRegistrationInProgress(boolean inProgress) {

        registrationInProgress = inProgress;

        usernameEditText.setEnabled(!inProgress);

        passwordEditText.setEnabled(!inProgress);

        confirmPasswordEditText.setEnabled(!inProgress);

        btnBack.setEnabled(!inProgress);

        validateForm();
    }

    private void showError(String message) {

        registerErrorTextView.setText(message);

        registerErrorContainer.animate().cancel();

        registerErrorContainer.setAlpha(0f);

        registerErrorContainer.setVisibility(View.VISIBLE);

        registerErrorContainer.animate().alpha(1f).setDuration(250).start();
    }

    private void hideError() {

        registerErrorContainer.animate().cancel();

        registerErrorContainer.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        executorService.shutdown();
    }
}
