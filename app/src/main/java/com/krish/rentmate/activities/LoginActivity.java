package com.krish.rentmate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseUser;
import com.krish.rentmate.R;
import com.krish.rentmate.models.User;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.utils.ValidationUtils;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;

    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        
        btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvSignup = findViewById(R.id.tvSignup);

        setupGoogleSignIn();

        btnLogin.setOnClickListener(v -> validateAndLogin());

        btnGoogleLogin.setOnClickListener(v -> launchGoogleSignIn());

        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

        tvSignup.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
            finish();
        });
    }

    private void setupGoogleSignIn() {
        try {
            int webClientIdRes = getResources().getIdentifier("default_web_client_id", "string", getPackageName());
            String webClientId = webClientIdRes != 0 ? getString(webClientIdRes) : "";

            if (!webClientId.isEmpty()) {
                GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(webClientId)
                        .requestEmail()
                        .build();

                googleSignInClient = GoogleSignIn.getClient(this, gso);
            }
        } catch (Exception ignored) {}

        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                        try {
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            if (account != null && account.getIdToken() != null) {
                                firebaseAuthWithGoogle(account.getIdToken());
                            } else {
                                Snackbar.make(btnLogin, "Google Sign-In failed: No ID Token returned.", Snackbar.LENGTH_LONG).show();
                            }
                        } catch (ApiException e) {
                            String msg = "Google Sign-In failed (Code " + e.getStatusCode() + "). ";
                            if (e.getStatusCode() == 12500 || e.getStatusCode() == 10) {
                                msg += "Requires SHA-1 fingerprint configuration in Firebase Console.";
                            } else {
                                msg += e.getLocalizedMessage();
                            }
                            Snackbar.make(btnLogin, msg, Snackbar.LENGTH_LONG).show();
                        }
                    }
                }
        );
    }

    private void launchGoogleSignIn() {
        if (googleSignInClient != null) {
            googleSignInClient.signOut().addOnCompleteListener(task -> {
                Intent signInIntent = googleSignInClient.getSignInIntent();
                googleSignInLauncher.launch(signInIntent);
            });
        } else {
            Snackbar.make(btnLogin, "Google Sign-In requires SHA-1 fingerprint configured in Firebase Console.", Snackbar.LENGTH_LONG).show();
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        setLoading(true);
        AuthRepository.getInstance().loginWithGoogle(idToken, new RepositoryCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser user) {
                setLoading(false);
                Intent intent = new Intent(LoginActivity.this, MainDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                Snackbar.make(btnLogin, "Authentication failed: " + errorMessage, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void validateAndLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilEmail.setError(null);
        tilPassword.setError(null);

        boolean isValid = true;

        if (!ValidationUtils.isNotEmpty(email)) {
            tilEmail.setError(getString(R.string.error_required));
            isValid = false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        }

        if (!ValidationUtils.isNotEmpty(password)) {
            tilPassword.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (isValid) {
            setLoading(true);
            AuthRepository.getInstance().login(email, password, new RepositoryCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    setLoading(false);
                    Intent intent = new Intent(LoginActivity.this, MainDashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onError(String errorMessage) {
                    setLoading(false);
                    Snackbar.make(btnLogin, errorMessage, Snackbar.LENGTH_LONG).show();
                }
            });
        }
    }

    private void setLoading(boolean isLoading) {
        btnLogin.setEnabled(!isLoading);
        btnLogin.setText(isLoading ? "Signing in..." : getString(R.string.log_in));
    }
}